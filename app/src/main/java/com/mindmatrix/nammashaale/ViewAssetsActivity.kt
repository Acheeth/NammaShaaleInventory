package com.mindmatrix.nammashaale

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.mindmatrix.nammashaale.adapter.AssetAdapter
import com.mindmatrix.nammashaale.database.AssetDatabase
import com.mindmatrix.nammashaale.databinding.ActivityViewAssetsBinding
import kotlinx.coroutines.launch

class ViewAssetsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityViewAssetsBinding
    private lateinit var database: AssetDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityViewAssetsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = AssetDatabase.getDatabase(this)

        setupRecyclerView()
        setupBottomNavigation()
        loadAssets()
    }

    private fun setupRecyclerView() {

        binding.recyclerAssets.layoutManager =
            LinearLayoutManager(this)

        binding.recyclerAssets.layoutAnimation =
            AnimationUtils.loadLayoutAnimation(
                this,
                R.anim.layout_fall_down
            )
    }

    private fun loadAssets() {

        lifecycleScope.launch {

            val assetList =
                database.assetDao().getAllAssets()

            runOnUiThread {

                binding.recyclerAssets.adapter =
                    AssetAdapter(assetList)

                binding.recyclerAssets.scheduleLayoutAnimation()
            }
        }
    }

    private fun setupBottomNavigation() {

        binding.bottomNavigation.selectedItemId =
            R.id.nav_assets

        binding.bottomNavigation.setOnItemSelectedListener {

            when (it.itemId) {

                R.id.nav_dashboard -> {

                    startActivity(
                        Intent(
                            this,
                            MainActivity::class.java
                        )
                    )

                    overridePendingTransition(
                        R.anim.slide_in_left,
                        R.anim.slide_out_right
                    )

                    finish()
                    true
                }

                R.id.nav_assets -> true

                R.id.nav_reports -> {

                    startActivity(
                        Intent(
                            this,
                            ReportsActivity::class.java
                        )
                    )

                    overridePendingTransition(
                        R.anim.slide_in_right,
                        R.anim.slide_out_left
                    )

                    finish()
                    true
                }

                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadAssets()
    }

    override fun finish() {
        super.finish()

        overridePendingTransition(
            R.anim.slide_in_left,
            R.anim.slide_out_right
        )
    }
}