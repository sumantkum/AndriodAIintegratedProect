package com.example.expensetracker.utils

import android.content.Context
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Toast
import com.google.android.material.snackbar.Snackbar

fun View.show() { visibility = View.VISIBLE }
fun View.hide() { visibility = View.GONE }
fun View.invisible() { visibility = View.INVISIBLE }

fun Context.toast(message: String) =
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

fun View.snack(message: String, duration: Int = Snackbar.LENGTH_SHORT) =
    Snackbar.make(this, message, duration).show()

fun View.animateFadeIn() {
    alpha = 0f
    visibility = View.VISIBLE
    animate().alpha(1f).setDuration(300).start()
}

fun Double.formatCurrency(): String = "₹%.2f".format(this)

fun String.toDisplayDate(): String {
    return try {
        val inputFmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val outputFmt = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault())
        outputFmt.format(inputFmt.parse(this)!!)
    } catch (e: Exception) {
        this
    }
}