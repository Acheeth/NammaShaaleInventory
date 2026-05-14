package com.mindmatrix.nammashaale

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.zxing.integration.android.IntentIntegrator
import com.mindmatrix.nammashaale.databinding.ActivityScanQrBinding

class ScanQrActivity : AppCompatActivity() {

    private lateinit var binding: ActivityScanQrBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding =
            ActivityScanQrBinding.inflate(layoutInflater)

        setContentView(binding.root)

        binding.btnScanQr.setOnClickListener {

            startQrScanner()
        }
    }

    private fun startQrScanner() {

        val integrator =
            IntentIntegrator(this)

        integrator.setPrompt(
            "Scan Asset QR Code"
        )

        integrator.setBeepEnabled(true)

        integrator.setOrientationLocked(true)

        integrator.initiateScan()
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {

        val result =
            IntentIntegrator.parseActivityResult(
                requestCode,
                resultCode,
                data
            )

        if (result != null) {

            if (result.contents != null) {

                binding.tvQrResult.text =
                    result.contents

            } else {

                binding.tvQrResult.text =
                    "Scan Cancelled"
            }

        } else {

            super.onActivityResult(
                requestCode,
                resultCode,
                data
            )
        }
    }
}