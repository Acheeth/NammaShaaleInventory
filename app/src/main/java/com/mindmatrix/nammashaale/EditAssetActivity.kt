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
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.mindmatrix.nammashaale.data.Asset
import com.mindmatrix.nammashaale.database.AssetDatabase
import com.mindmatrix.nammashaale.databinding.ActivityEditAssetBinding
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

class EditAssetActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditAssetBinding
    private lateinit var database: AssetDatabase

    private var assetId = 0
    private var savedImagePath = ""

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
                        "edited_${System.currentTimeMillis()}.jpg"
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
            ActivityEditAssetBinding.inflate(layoutInflater)

        setContentView(binding.root)

        database =
            AssetDatabase.getDatabase(this)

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

        assetId =
            intent.getIntExtra("id", 0)

        binding.etAssetName.setText(
            intent.getStringExtra("assetName")
        )

        binding.etCategory.setText(
            intent.getStringExtra("category"),
            false
        )

        binding.etCondition.setText(
            intent.getStringExtra("condition"),
            false
        )

        binding.etLocation.setText(
            intent.getStringExtra("location")
        )

        binding.etRemarks.setText(
            intent.getStringExtra("remarks")
        )

        savedImagePath =
            intent.getStringExtra("imageUri") ?: ""

        if (savedImagePath.isNotEmpty()) {

            Glide.with(this)
                .load(File(savedImagePath))
                .into(binding.imagePreview)
        }

        binding.btnSelectImage.setOnClickListener {
            showImagePickerDialog()
        }

        binding.btnUpdate.setOnClickListener {

            val updatedAsset =
                Asset(
                    id = assetId,
                    assetName =
                        binding.etAssetName.text.toString(),
                    category =
                        binding.etCategory.text.toString(),
                    condition =
                        binding.etCondition.text.toString(),
                    location =
                        binding.etLocation.text.toString(),
                    remarks =
                        binding.etRemarks.text.toString(),
                    imageUri = savedImagePath
                )

            lifecycleScope.launch {

                database.assetDao()
                    .updateAsset(updatedAsset)

                runOnUiThread {

                    NotificationUtils.success(
                        binding.root,
                        "Asset updated successfully"
                    )

                    finish()
                }
            }
        }
    }

    private fun showImagePickerDialog() {

        AlertDialog.Builder(this)
            .setTitle("Update Image")
            .setItems(
                arrayOf("Camera", "Gallery")
            ) { _, which ->

                when (which) {

                    0 -> openCamera()
                    1 -> openGallery()
                }
            }
            .show()
    }

    private fun openGallery() {

        val intent =
            Intent(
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
            )
            != PackageManager.PERMISSION_GRANTED
        ) {

            requestPermissions(
                arrayOf(
                    Manifest.permission.CAMERA
                ),
                101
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
            "edited_gallery_${System.currentTimeMillis()}.jpg"
        )

        val outputStream =
            FileOutputStream(imageFile)

        inputStream?.copyTo(outputStream)

        inputStream?.close()
        outputStream.close()

        return imageFile.absolutePath
    }

    override fun finish() {
        super.finish()

        overridePendingTransition(
            R.anim.slide_in_left,
            R.anim.slide_out_right
        )
    }
}