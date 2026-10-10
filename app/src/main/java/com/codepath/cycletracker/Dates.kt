package com.codepath.cycletracker

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale


object Dates {


    fun startOfDay(millis: Long): Long =
        Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis


    fun format(millis: Long): String =
        SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault()).format(Date(millis))
}
