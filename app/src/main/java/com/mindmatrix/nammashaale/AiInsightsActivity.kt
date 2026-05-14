package com.mindmatrix.nammashaale

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.mindmatrix.nammashaale.database.AssetDatabase
import com.mindmatrix.nammashaale.databinding.ActivityAiInsightsBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

class AiInsightsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAiInsightsBinding
    private lateinit var database: AssetDatabase

    private val apiKey =
        ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAiInsightsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = AssetDatabase.getDatabase(this)

        binding.btnGenerateInsights.setOnClickListener {
            generateInsights()
        }
    }

    private fun generateInsights() {

        lifecycleScope.launch {

            binding.loadingLayout.visibility = View.VISIBLE
            binding.tvInsights.visibility = View.GONE
            binding.btnGenerateInsights.isEnabled = false

            kotlinx.coroutines.delay(2000)

            val totalAssets =
                database.assetDao().getTotalAssets()

            val repairAssets =
                database.assetDao().getRepairAssets()

            val workingAssets =
                database.assetDao().getWorkingAssets()

            val insights = buildString {

                append("AI Inventory Analysis\n\n")

                append("Total Assets: $totalAssets\n")
                append("Working Assets: $workingAssets\n")
                append("Repair Assets: $repairAssets\n\n")

                if (repairAssets == 0) {
                    append("Excellent inventory health.\n")
                    append("No repair issues detected.\n")
                }

                else if (repairAssets < totalAssets * 0.2) {
                    append("Inventory health is stable.\n")
                    append("Minor maintenance required.\n")
                }

                else if (repairAssets < totalAssets * 0.5) {
                    append("Moderate maintenance risk detected.\n")
                    append("Repair scheduling recommended.\n")
                }

                else {
                    append("Critical maintenance alert.\n")
                    append("Large number of damaged assets.\n")
                    append("Immediate intervention required.\n")
                }

                append("\nRecommendations:\n")
                append("• Perform monthly inspections\n")
                append("• Replace obsolete equipment\n")
                append("• Track frequent repair assets\n")
                append("• Improve maintenance budgeting\n")
            }

            binding.loadingLayout.visibility = View.GONE
            binding.tvInsights.visibility = View.VISIBLE
            binding.tvInsights.text = insights
            binding.btnGenerateInsights.isEnabled = true
        }
    }

    private suspend fun callGeminiApi(
        prompt: String
    ): String = withContext(Dispatchers.IO) {

        val client = OkHttpClient()

        val json = JSONObject()

        val part = JSONObject()
        part.put("text", prompt)

        val partsArray = org.json.JSONArray()
        partsArray.put(part)

        val content = JSONObject()
        content.put("parts", partsArray)

        val contentsArray = org.json.JSONArray()
        contentsArray.put(content)

        json.put("contents", contentsArray)

        val body = json.toString().toRequestBody(
            "application/json".toMediaType()
        )

        val request = Request.Builder()
            .url(
                "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=$apiKey"
            )
            .post(body)
            .build()

        val response =
            client.newCall(request).execute()

        val responseBody =
            response.body?.string() ?: "Empty response"

        val responseJson =
            JSONObject(responseBody)

        if (responseJson.has("error")) {

            val errorMessage =
                responseJson.getJSONObject("error")
                    .getString("message")

            return@withContext "API Error:\n$errorMessage"
        }

        if (!responseJson.has("candidates")) {

            return@withContext "No AI response received.\nFull response:\n$responseBody"
        }

        val candidates =
            responseJson.getJSONArray("candidates")

        if (candidates.length() == 0) {

            return@withContext "AI returned empty result."
        }

        candidates
            .getJSONObject(0)
            .getJSONObject("content")
            .getJSONArray("parts")
            .getJSONObject(0)
            .getString("text")
    }

    override fun finish() {
        super.finish()

        overridePendingTransition(
            R.anim.slide_in_left,
            R.anim.slide_out_right
        )
    }
}