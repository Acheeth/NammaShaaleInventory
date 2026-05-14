package com.mindmatrix.nammashaale

import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.mindmatrix.nammashaale.database.AssetDatabase
import com.mindmatrix.nammashaale.databinding.ActivityReportsBinding
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class ReportsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReportsBinding
    private lateinit var database: AssetDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding =
            ActivityReportsBinding.inflate(layoutInflater)

        setContentView(binding.root)

        database =
            AssetDatabase.getDatabase(this)

        loadAnalytics()

        binding.btnExportPdf.setOnClickListener {
            exportPdf()
        }

        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {

        binding.bottomNavigation.selectedItemId =
            R.id.nav_reports

        binding.bottomNavigation.setOnItemSelectedListener {

            when (it.itemId) {

                R.id.nav_dashboard -> {
                    startActivity(
                        Intent(this, MainActivity::class.java)
                    )
                    finish()
                    true
                }

                R.id.nav_assets -> {
                    startActivity(
                        Intent(this, ViewAssetsActivity::class.java)
                    )
                    finish()
                    true
                }

                R.id.nav_reports -> true

                else -> false
            }
        }
    }

    private fun loadAnalytics() {

        lifecycleScope.launch {

            val total =
                database.assetDao().getTotalAssets()

            val repair =
                database.assetDao().getRepairAssets()

            val working =
                database.assetDao().getWorkingAssets()

            runOnUiThread {

                binding.tvTotalAssets.text =
                    total.toString()

                binding.tvRepairAssets.text =
                    repair.toString()

                setupPieChart(
                    working,
                    repair
                )
            }
        }
    }

    private fun setupPieChart(
        workingAssets: Int,
        repairAssets: Int
    ) {

        val entries =
            arrayListOf(
                PieEntry(
                    workingAssets.toFloat(),
                    "Working"
                ),
                PieEntry(
                    repairAssets.toFloat(),
                    "Repair"
                )
            )

        val dataSet =
            PieDataSet(
                entries,
                "Asset Condition"
            )

        dataSet.colors =
            listOf(
                Color.parseColor("#2E7D32"),
                Color.parseColor("#C62828")
            )

        dataSet.valueTextSize = 16f

        binding.pieChart.data =
            PieData(dataSet)

        binding.pieChart.description.isEnabled =
            false

        binding.pieChart.centerText =
            "Asset Status"

        binding.pieChart.animateY(1000)
        binding.pieChart.invalidate()
    }

    private fun exportPdf() {

        val pdf =
            PdfDocument()

        val paint =
            Paint()

        val pageInfo =
            PdfDocument.PageInfo.Builder(
                1200,
                2010,
                1
            ).create()

        val page =
            pdf.startPage(pageInfo)

        val canvas =
            page.canvas

        paint.textSize = 42f
        paint.isFakeBoldText = true

        canvas.drawText(
            "NammaShaale Inventory Report",
            150f,
            120f,
            paint
        )

        paint.textSize = 28f
        paint.isFakeBoldText = false

        canvas.drawText(
            "Generated Successfully",
            150f,
            200f,
            paint
        )

        canvas.drawText(
            "Total Assets: ${binding.tvTotalAssets.text}",
            150f,
            340f,
            paint
        )

        canvas.drawText(
            "Repair Assets: ${binding.tvRepairAssets.text}",
            150f,
            420f,
            paint
        )

        pdf.finishPage(page)

        val file =
            File(
                getExternalFilesDir(null),
                "NammaShaale_Report.pdf"
            )

        try {

            pdf.writeTo(
                FileOutputStream(file)
            )

            NotificationUtils.success(
                binding.root,
                "PDF exported successfully"
            )

        } catch (e: Exception) {

            NotificationUtils.error(
                binding.root,
                "PDF export failed"
            )
        }

        pdf.close()
    }
}