package com.caterlink.app.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

object TimeUtil {

    private val localeId = Locale("id", "ID")

    /** Epoch millis pada awal bulan berjalan (tanggal 1, 00:00). */
    fun startOfMonth(): Long = startOfMonthOffset(0)

    /** Awal bulan N bulan yang lalu (0 = bulan ini). */
    fun startOfMonthOffset(monthsAgo: Int): Long {
        val cal = Calendar.getInstance(localeId)
        cal.add(Calendar.MONTH, -monthsAgo)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    /** Awal bulan berikutnya dari offset tertentu. */
    fun endOfMonthOffset(monthsAgo: Int): Long {
        val cal = Calendar.getInstance(localeId)
        cal.timeInMillis = startOfMonthOffset(monthsAgo)
        cal.add(Calendar.MONTH, 1)
        return cal.timeInMillis
    }

    /** Label singkat bulan, mis. Jan, Feb, Mei. */
    fun monthLabelShort(monthsAgo: Int): String {
        val cal = Calendar.getInstance(localeId)
        cal.add(Calendar.MONTH, -monthsAgo)
        return when (cal.get(Calendar.MONTH)) {
            Calendar.JANUARY -> "Jan"
            Calendar.FEBRUARY -> "Feb"
            Calendar.MARCH -> "Mar"
            Calendar.APRIL -> "Apr"
            Calendar.MAY -> "Mei"
            Calendar.JUNE -> "Jun"
            Calendar.JULY -> "Jul"
            Calendar.AUGUST -> "Agu"
            Calendar.SEPTEMBER -> "Sep"
            Calendar.OCTOBER -> "Okt"
            Calendar.NOVEMBER -> "Nov"
            Calendar.DECEMBER -> "Des"
            else -> ""
        }
    }

    /** Epoch acak antara awal bulan (monthsAgo) dan akhir bulan / sekarang jika bulan ini. */
    fun randomMillisInMonth(monthsAgo: Int, random: Random = Random.Default): Long {
        val start = startOfMonthOffset(monthsAgo)
        val end = if (monthsAgo == 0) {
            System.currentTimeMillis()
        } else {
            endOfMonthOffset(monthsAgo) - 1
        }
        if (end <= start) return start
        return start + random.nextLong(end - start)
    }

    /** Format tampilan dd/MM/yyyy dari epoch. */
    fun formatTanggal(millis: Long): String {
        val formatter = SimpleDateFormat("dd/MM/yyyy", localeId)
        return formatter.format(millis)
    }
}
