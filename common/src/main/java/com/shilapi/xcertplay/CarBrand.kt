package com.shilapi.xcertplay

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.shilapi.xcertplay.host.R
import java.io.ByteArrayOutputStream

/**
 * The car's brand names the CarPlay "back to car" button and picks its icon.
 * Only logos the user supplied ship as images; every other brand gets a
 * neutral tile with its initials, since car makers' logos are trademarks.
 */
enum class CarBrand(val label: String, val logoRes: Int? = null) {
    GEELY("Geely", R.raw.brand_geely),
    BYD("BYD"),
    CHERY("Chery"),
    CHANGAN("Changan"),
    HAVAL("Haval"),
    TANK("Tank"),
    JETOUR("Jetour"),
    OMODA("Omoda"),
    EXEED("Exeed"),
    LYNK("Lynk & Co"),
    ZEEKR("Zeekr"),
    MG("MG"),
    GAC("GAC"),
    HONGQI("Hongqi"),
    TOYOTA("Toyota"),
    LEXUS("Lexus"),
    NISSAN("Nissan"),
    HONDA("Honda"),
    MAZDA("Mazda"),
    MITSUBISHI("Mitsubishi"),
    HYUNDAI("Hyundai"),
    KIA("Kia"),
    VOLKSWAGEN("Volkswagen"),
    SKODA("Skoda"),
    AUDI("Audi"),
    MERCEDES("Mercedes-Benz"),
    BMW("BMW"),
    FORD("Ford"),
    CHEVROLET("Chevrolet"),
    RENAULT("Renault"),
    PEUGEOT("Peugeot"),
    OTHER("Car");

    val initials: String
        get() = when (this) {
            OTHER -> "CAR"
            MERCEDES -> "MB"
            LYNK -> "L&C"
            else -> if (label.length <= 3) label.uppercase() else label.take(1).uppercase()
        }

    companion object {
        private const val PREFS = "wamda_car_brand"
        private const val KEY = "brand"

        fun saved(context: Context): CarBrand? =
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
                ?.let { name -> entries.firstOrNull { it.name == name } }

        /** Saves the brand and sets the CarPlay car button's name and icon from it. */
        fun apply(context: Context, brand: CarBrand) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, brand.name).apply()
            AirPlayPersistence.saveOemLabel(context, brand.label)
            AirPlayPersistence.saveCustomAirPlayIcon(context, iconBytes(context, brand))
        }

        fun iconBytes(context: Context, brand: CarBrand): ByteArray {
            brand.logoRes?.let { res ->
                runCatching { context.resources.openRawResource(res).use { it.readBytes() } }
                    .getOrNull()?.takeIf { it.isNotEmpty() }?.let { return it }
            }
            return png(initialsTile(brand.initials))
        }

        private fun initialsTile(text: String, size: Int = 256): Bitmap {
            val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val tile = RectF(0f, 0f, size.toFloat(), size.toFloat())
            val radius = size * .22f
            canvas.drawRoundRect(tile, radius, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, size.toFloat(), size.toFloat(),
                    Color.rgb(43, 42, 92), Color.rgb(13, 18, 34), Shader.TileMode.CLAMP)
            })
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(241, 243, 250)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                textSize = size * when (text.length) { 1 -> .5f; 2 -> .4f; else -> .3f }
            }
            val baseline = size / 2f - (textPaint.descent() + textPaint.ascent()) / 2f - size * .03f
            canvas.drawText(text, size / 2f, baseline, textPaint)
            canvas.drawRoundRect(RectF(size * .36f, size * .78f, size * .64f, size * .81f), size * .02f, size * .02f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 181, 71) })
            return bitmap
        }

        private fun png(bitmap: Bitmap): ByteArray =
            ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
    }
}
