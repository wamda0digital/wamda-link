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
 * Logos are the makers' trademarks, shown only to identify the user's own car
 * (from the MIT car-logos-dataset; Geely from the owner's file). "Other" gets
 * a neutral tile.
 */
enum class CarBrand(val label: String, val logoRes: Int? = null) {
    GEELY("Geely", R.raw.brand_geely),
    BYD("BYD", R.raw.brand_byd),
    CHERY("Chery", R.raw.brand_chery),
    JETOUR("Jetour", R.raw.brand_jetour),
    OMODA("Omoda", R.raw.brand_omoda),
    EXEED("Exeed", R.raw.brand_exeed),
    CHANGAN("Changan", R.raw.brand_changan),
    HAVAL("Haval", R.raw.brand_haval),
    TANK("Tank", R.raw.brand_tank),
    LYNK("Lynk & Co", R.raw.brand_lynk),
    ZEEKR("Zeekr", R.raw.brand_zeekr),
    MG("MG", R.raw.brand_mg),
    GAC("GAC", R.raw.brand_gac),
    HONGQI("Hongqi", R.raw.brand_hongqi),
    TOYOTA("Toyota", R.raw.brand_toyota),
    LEXUS("Lexus", R.raw.brand_lexus),
    NISSAN("Nissan", R.raw.brand_nissan),
    HONDA("Honda", R.raw.brand_honda),
    MAZDA("Mazda", R.raw.brand_mazda),
    MITSUBISHI("Mitsubishi", R.raw.brand_mitsubishi),
    HYUNDAI("Hyundai", R.raw.brand_hyundai),
    KIA("Kia", R.raw.brand_kia),
    VOLKSWAGEN("Volkswagen", R.raw.brand_volkswagen),
    SKODA("Skoda", R.raw.brand_skoda),
    AUDI("Audi", R.raw.brand_audi),
    MERCEDES("Mercedes-Benz", R.raw.brand_mercedes),
    BMW("BMW", R.raw.brand_bmw),
    RENAULT("Renault", R.raw.brand_renault),
    PEUGEOT("Peugeot", R.raw.brand_peugeot),
    FORD("Ford", R.raw.brand_ford),
    CHEVROLET("Chevrolet", R.raw.brand_chevrolet),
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
            // Manufacturer follows the brand; a model from another brand no longer fits.
            if (brand == OTHER) AirPlayPersistence.saveManufacturer(context, "")
            else AirPlayPersistence.saveManufacturer(context, brand.label)
            AirPlayPersistence.saveModel(context, "")
            AirPlayPersistence.saveCustomAirPlayIcon(context, iconBytes(context, brand))
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt("icon_version", ICON_VERSION).apply()
        }

        /** Re-saves the icon when the packaged logos change (0.3.2 replaced initials with real logos). */
        fun refreshIconIfStale(context: Context) {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            if (prefs.getInt("icon_version", 0) >= ICON_VERSION) return
            saved(context)?.let { AirPlayPersistence.saveCustomAirPlayIcon(context, iconBytes(context, it)) }
            prefs.edit().putInt("icon_version", ICON_VERSION).apply()
        }

        private const val ICON_VERSION = 2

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
