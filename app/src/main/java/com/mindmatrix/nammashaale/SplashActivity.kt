package com.mindmatrix.nammashaale

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.mindmatrix.nammashaale.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding =
            ActivitySplashBinding.inflate(layoutInflater)

        setContentView(binding.root)

        val zoomAnimation =
            AnimationUtils.loadAnimation(
                this,
                R.anim.zoom_in
            )

        val fadeAnimation =
            AnimationUtils.loadAnimation(
                this,
                R.anim.fade_in
            )

        binding.imgLogo.startAnimation(
            zoomAnimation
        )

        binding.tvAppName.startAnimation(
            fadeAnimation
        )

        binding.tvSubtitle.startAnimation(
            fadeAnimation
        )

        Handler(Looper.getMainLooper()).postDelayed({

            val loginPreferences =
                getSharedPreferences(
                    "loginPrefs",
                    MODE_PRIVATE
                )

            val isLoggedIn =
                loginPreferences.getBoolean(
                    "isLoggedIn",
                    false
                )

            if (isLoggedIn) {

                startActivity(
                    Intent(
                        this,
                        MainActivity::class.java
                    )
                )

            } else {

                startActivity(
                    Intent(
                        this,
                        LoginActivity::class.java
                    )
                )
            }

            overridePendingTransition(
                R.anim.slide_in_right,
                R.anim.slide_out_left
            )

            finish()

        }, 2500)
    }
}