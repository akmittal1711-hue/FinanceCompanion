package com.financecompanion.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

fun Double.formatCurrency(): String =
    NumberFormat.getCurrencyInstance(Locale.US).format(this)

fun Long.toFormattedDate(): String =
    SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(this))

fun Long.toShortDate(): String =
    SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(this))