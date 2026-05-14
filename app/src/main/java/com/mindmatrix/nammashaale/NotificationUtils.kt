package com.mindmatrix.nammashaale

import android.app.Activity
import android.view.Gravity
import android.widget.Toast
import com.google.android.material.snackbar.Snackbar
import android.view.View

object NotificationUtils {

    fun success(view: View, message: String) {
        Snackbar.make(view, message, Snackbar.LENGTH_LONG)
            .setBackgroundTint(0xFF2E7D32.toInt())
            .setTextColor(0xFFFFFFFF.toInt())
            .show()
    }

    fun error(view: View, message: String) {
        Snackbar.make(view, message, Snackbar.LENGTH_LONG)
            .setBackgroundTint(0xFFC62828.toInt())
            .setTextColor(0xFFFFFFFF.toInt())
            .show()
    }

    fun info(view: View, message: String) {
        Snackbar.make(view, message, Snackbar.LENGTH_LONG)
            .setBackgroundTint(0xFF1565C0.toInt())
            .setTextColor(0xFFFFFFFF.toInt())
            .show()
    }

    fun popup(activity: Activity, message: String) {
        val toast =
            Toast.makeText(
                activity,
                message,
                Toast.LENGTH_SHORT
            )

        toast.setGravity(
            Gravity.TOP or Gravity.CENTER_HORIZONTAL,
            0,
            120
        )

        toast.show()
    }
}