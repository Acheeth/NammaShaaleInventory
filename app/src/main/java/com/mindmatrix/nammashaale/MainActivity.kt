package com.mindmatrix.nammashaale

import android.Manifest
import android.animation.ValueAnimator
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.mindmatrix.nammashaale.database.AssetDatabase
import com.mindmatrix.nammashaale.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var database: AssetDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding =
            ActivityMainBinding.inflate(layoutInflater)

        setContentView(binding.root)

        database =
            AssetDatabase.getDatabase(this)

        requestNotificationPermission()
        setupDarkMode()
        setupAnimations()
        setupClickListeners()
        setupBottomNavigation()
        loadDashboardStats()
    }

    private fun requestNotificationPermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {

                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(
                        Manifest.permission.POST_NOTIFICATIONS
                    ),
                    500
                )
            }
        }
    }

    private fun setupDarkMode() {

        val prefs =
            getSharedPreferences(
                "themePrefs",
                MODE_PRIVATE
            )

        val isDarkMode =
            prefs.getBoolean(
                "darkMode",
                false
            )

        binding.switchDarkMode.isChecked =
            isDarkMode

        AppCompatDelegate.setDefaultNightMode(
            if (isDarkMode)
                AppCompatDelegate.MODE_NIGHT_YES
            else
                AppCompatDelegate.MODE_NIGHT_NO
        )

        binding.switchDarkMode.setOnCheckedChangeListener { _, checked ->

            prefs.edit()
                .putBoolean(
                    "darkMode",
                    checked
                )
                .apply()

            AppCompatDelegate.setDefaultNightMode(
                if (checked)
                    AppCompatDelegate.MODE_NIGHT_YES
                else
                    AppCompatDelegate.MODE_NIGHT_NO
            )

            recreate()
        }
    }

    private fun setupAnimations() {

        val entryAnimation =
            AnimationUtils.loadAnimation(
                this,
                R.anim.slide_up_fade
            )

        binding.cardAddAsset.startAnimation(entryAnimation)
        binding.cardViewAssets.startAnimation(entryAnimation)
        binding.cardReports.startAnimation(entryAnimation)
        binding.cardScanQr.startAnimation(entryAnimation)
        binding.cardAiInsights.startAnimation(entryAnimation)

        applyPressAnimation(binding.cardAddAsset)
        applyPressAnimation(binding.cardViewAssets)
        applyPressAnimation(binding.cardReports)
        applyPressAnimation(binding.cardScanQr)
        applyPressAnimation(binding.cardAiInsights)
    }

    private fun applyPressAnimation(view: View) {

        val press =
            AnimationUtils.loadAnimation(
                this,
                R.anim.card_press
            )

        val release =
            AnimationUtils.loadAnimation(
                this,
                R.anim.card_release
            )

        view.setOnTouchListener { v, event ->

            when (event.action) {

                MotionEvent.ACTION_DOWN ->
                    v.startAnimation(press)

                MotionEvent.ACTION_UP,
                MotionEvent.ACTION_CANCEL ->
                    v.startAnimation(release)
            }

            false
        }
    }

    private fun setupClickListeners() {

        binding.cardAddAsset.setOnClickListener {
            openScreen(AddAssetActivity::class.java)
        }

        binding.cardViewAssets.setOnClickListener {
            openScreen(ViewAssetsActivity::class.java)
        }

        binding.cardReports.setOnClickListener {
            openScreen(ReportsActivity::class.java)
        }

        binding.cardScanQr.setOnClickListener {
            openScreen(ScanQrActivity::class.java)
        }

        binding.cardAiInsights.setOnClickListener {
            openScreen(AiInsightsActivity::class.java)
        }

        binding.btnLogout.setOnClickListener {

            getSharedPreferences(
                "loginPrefs",
                MODE_PRIVATE
            )
                .edit()
                .clear()
                .apply()

            NotificationUtils.popup(
                this,
                "Logged out"
            )

            startActivity(
                Intent(
                    this,
                    LoginActivity::class.java
                )
            )

            finish()
        }
    }

    private fun setupBottomNavigation() {

        binding.bottomNavigation.selectedItemId =
            R.id.nav_dashboard

        binding.bottomNavigation.setOnItemSelectedListener {

            when (it.itemId) {

                R.id.nav_dashboard -> true

                R.id.nav_assets -> {
                    openScreen(ViewAssetsActivity::class.java)
                    true
                }

                R.id.nav_reports -> {
                    openScreen(ReportsActivity::class.java)
                    true
                }

                else -> false
            }
        }
    }

    private fun openScreen(clazz: Class<*>) {

        startActivity(
            Intent(
                this,
                clazz
            )
        )

        overridePendingTransition(
            R.anim.slide_in_right,
            R.anim.slide_out_left
        )
    }

    private fun animateCounter(
        textView: TextView,
        target: Int
    ) {

        val animator =
            ValueAnimator.ofInt(0, target)

        animator.duration = 1200

        animator.addUpdateListener {
            textView.text =
                it.animatedValue.toString()
        }

        animator.start()
    }

    private fun loadDashboardStats() {

        lifecycleScope.launch {

            val total =
                database.assetDao().getTotalAssets()

            val repair =
                database.assetDao().getRepairAssets()

            runOnUiThread {

                animateCounter(
                    binding.tvTotalAssets,
                    total
                )

                animateCounter(
                    binding.tvProblemAssets,
                    repair
                )

                if (repair > 0) {
                    NotificationHelper(this@MainActivity)
                        .showRepairAlert(repair)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadDashboardStats()
    }
}