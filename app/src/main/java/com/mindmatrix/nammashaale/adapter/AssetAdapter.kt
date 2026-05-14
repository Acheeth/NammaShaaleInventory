package com.mindmatrix.nammashaale.adapter

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.mindmatrix.nammashaale.EditAssetActivity
import com.mindmatrix.nammashaale.NotificationUtils
import com.mindmatrix.nammashaale.ViewAssetsActivity
import com.mindmatrix.nammashaale.data.Asset
import com.mindmatrix.nammashaale.database.AssetDatabase
import com.mindmatrix.nammashaale.databinding.ItemAssetBinding
import kotlinx.coroutines.launch
import java.io.File

class AssetAdapter(
    private val assetList: List<Asset>
) : RecyclerView.Adapter<AssetAdapter.AssetViewHolder>() {

    inner class AssetViewHolder(
        val binding: ItemAssetBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AssetViewHolder {

        val binding =
            ItemAssetBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )

        return AssetViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: AssetViewHolder,
        position: Int
    ) {

        val asset = assetList[position]

        // ASSET DETAILS

        holder.binding.tvAssetName.text =
            asset.assetName

        holder.binding.tvCategory.text =
            asset.category

        holder.binding.tvCondition.text =
            asset.condition

        holder.binding.tvLocation.text =
            asset.location

        // IMAGE LOADING

        if (
            !asset.imageUri.isNullOrEmpty() &&
            asset.imageUri != "null"
        ) {

            val imageFile =
                File(asset.imageUri)

            if (imageFile.exists()) {

                Glide.with(holder.itemView.context)
                    .load(imageFile)
                    .into(holder.binding.assetImage)

            } else {

                holder.binding.assetImage.setImageResource(
                    android.R.drawable.ic_menu_gallery
                )
            }

        } else {

            holder.binding.assetImage.setImageResource(
                android.R.drawable.ic_menu_gallery
            )
        }

        // QR CODE

        val qrText = buildString {

            appendLine("NAMMASHAALE INVENTORY")
            appendLine("━━━━━━━━━━━━━━━━━━")
            appendLine("Asset ID       : ${asset.id}")
            appendLine("Asset Name     : ${asset.assetName}")
            appendLine("Category       : ${asset.category}")
            appendLine("Condition      : ${asset.condition}")
            appendLine("Location       : ${asset.location}")
            appendLine("Remarks        : ${asset.remarks}")

            if (!asset.imageUri.isNullOrEmpty()) {
                appendLine("Image Status   : Available")
            } else {
                appendLine("Image Status   : Not Available")
            }

            appendLine("━━━━━━━━━━━━━━━━━━")
            appendLine("NammaShaale Smart Inventory")
        }

        holder.binding.imgQrCode.setImageBitmap(
            generateQrCode(qrText)
        )

        // EDIT

        holder.itemView.setOnClickListener {

            val intent =
                Intent(
                    holder.itemView.context,
                    EditAssetActivity::class.java
                )

            intent.putExtra("id", asset.id)
            intent.putExtra("assetName", asset.assetName)
            intent.putExtra("category", asset.category)
            intent.putExtra("condition", asset.condition)
            intent.putExtra("location", asset.location)
            intent.putExtra("remarks", asset.remarks)
            intent.putExtra("imageUri", asset.imageUri)

            holder.itemView.context.startActivity(intent)
        }

        // DELETE

        holder.itemView.setOnLongClickListener {

            AlertDialog.Builder(holder.itemView.context)
                .setTitle("Delete Asset")
                .setMessage("Are you sure you want to delete this asset?")
                .setPositiveButton("Delete") { _, _ ->

                    val database =
                        AssetDatabase.getDatabase(
                            holder.itemView.context
                        )

                    holder.itemView
                        .findViewTreeLifecycleOwner()
                        ?.lifecycleScope
                        ?.launch {

                            database.assetDao()
                                .deleteAsset(asset)

                            val activity =
                                holder.itemView.context as Activity

                            activity.runOnUiThread {

                                NotificationUtils.popup(
                                    activity,
                                    "Asset deleted successfully"
                                )

                                if (activity is ViewAssetsActivity) {
                                    activity.recreate()
                                }
                            }
                        }
                }
                .setNegativeButton(
                    "Cancel",
                    null
                )
                .show()

            true
        }
    }

    override fun getItemCount(): Int {
        return assetList.size
    }

    private fun generateQrCode(
        text: String
    ): Bitmap {

        val writer = QRCodeWriter()

        val bitMatrix = writer.encode(
            text,
            BarcodeFormat.QR_CODE,
            900,
            900
        )

        val width = bitMatrix.width
        val height = bitMatrix.height

        val bitmap = Bitmap.createBitmap(
            width,
            height,
            Bitmap.Config.ARGB_8888
        )

        for (x in 0 until width) {
            for (y in 0 until height) {

                bitmap.setPixel(
                    x,
                    y,
                    if (bitMatrix[x, y])
                        Color.BLACK
                    else
                        Color.WHITE
                )
            }
        }

        return bitmap
    }
}