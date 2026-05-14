package com.mindmatrix.nammashaale

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.mindmatrix.nammashaale.data.Asset
import com.mindmatrix.nammashaale.database.AssetDatabase
import com.mindmatrix.nammashaale.databinding.ActivityAddAssetBinding
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

class AddAssetActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddAssetBinding
    private lateinit var database: AssetDatabase

    private var savedImagePath: String = ""

    private val galleryLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == Activity.RESULT_OK) {

                val selectedUri = result.data?.data

                if (selectedUri != null) {

                    savedImagePath =
                        copyGalleryImageToInternalStorage(selectedUri)

                    binding.imagePreview.setImageURI(
                        Uri.fromFile(File(savedImagePath))
                    )
                }
            }
        }

    private val cameraLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == Activity.RESULT_OK) {

                val bitmap =
                    result.data?.extras?.get("data") as? Bitmap

                if (bitmap != null) {

                    val imageFile = File(
                        filesDir,
                        "camera_${System.currentTimeMillis()}.jpg"
                    )

                    val outputStream =
                        FileOutputStream(imageFile)

                    bitmap.compress(
                        Bitmap.CompressFormat.JPEG,
                        100,
                        outputStream
                    )

                    outputStream.flush()
                    outputStream.close()

                    savedImagePath =
                        imageFile.absolutePath

                    binding.imagePreview.setImageURI(
                        Uri.fromFile(imageFile)
                    )
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding =
            ActivityAddAssetBinding.inflate(layoutInflater)

        setContentView(binding.root)

        database =
            AssetDatabase.getDatabase(this)

        setupDropdowns()
        setupClickListeners()
    }

    private fun setupDropdowns() {

        val categories = listOf(
            "Electronics",
            "Furniture",
            "Lab Equipment",
            "Sports",
            "Books",
            "Office",
            "Others"
        )

        binding.etCategory.setAdapter(
            ArrayAdapter(
                this,
                android.R.layout.simple_dropdown_item_1line,
                categories
            )
        )

        val conditions = listOf(
            "Working",
            "Needs Repair",
            "Damaged"
        )

        binding.etCondition.setAdapter(
            ArrayAdapter(
                this,
                android.R.layout.simple_dropdown_item_1line,
                conditions
            )
        )
    }

    private fun setupClickListeners() {

        binding.btnSelectImage.setOnClickListener {
            showImagePickerDialog()
        }

        binding.btnSave.setOnClickListener {
            saveAsset()
        }
    }

    private fun saveAsset() {

        val assetName =
            binding.etAssetName.text.toString().trim()

        val category =
            binding.etCategory.text.toString().trim()

        val condition =
            binding.etCondition.text.toString().trim()

        val location =
            binding.etLocation.text.toString().trim()

        val remarks =
            binding.etRemarks.text.toString().trim()

        if (assetName.isEmpty()) {

            Toast.makeText(
                this,
                "Enter Asset Name",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val asset = Asset(
            assetName = assetName,
            category = category,
            condition = condition,
            location = location,
            remarks = remarks,
            imageUri = savedImagePath
        )

        lifecycleScope.launch {

            database.assetDao().insertAsset(asset)

            runOnUiThread {

                NotificationUtils.popup(
                    this@AddAssetActivity,
                    "Asset added successfully"
                )

                finish()
            }
        }
    }

    private fun showImagePickerDialog() {

        AlertDialog.Builder(this)
            .setTitle("Select Image")
            .setItems(
                arrayOf(
                    "Camera",
                    "Gallery"
                )
            ) { _, which ->

                when (which) {
                    0 -> openCamera()
                    1 -> openGallery()
                }
            }
            .show()
    }

    private fun openGallery() {

        val intent = Intent(
            Intent.ACTION_PICK,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        )

        galleryLauncher.launch(intent)
    }

    private fun openCamera() {

        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            requestPermissions(
                arrayOf(
                    Manifest.permission.CAMERA
                ),
                100
            )

            return
        }

        val intent =
            Intent(MediaStore.ACTION_IMAGE_CAPTURE)

        cameraLauncher.launch(intent)
    }

    private fun copyGalleryImageToInternalStorage(
        uri: Uri
    ): String {

        val inputStream: InputStream? =
            contentResolver.openInputStream(uri)

        val imageFile = File(
            filesDir,
            "gallery_${System.currentTimeMillis()}.jpg"
        )

        val outputStream =
            FileOutputStream(imageFile)

        inputStream?.copyTo(outputStream)

        inputStream?.close()
        outputStream.close()

        return imageFile.absolutePath
    }
}