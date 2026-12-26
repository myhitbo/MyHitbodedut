package com.myhitbodedut

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.Shader
import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/**
 * Une vraie photo à la place du ciel dessiné, sur la carte-paysage des accueils Sérénité et
 * Instant (26/12). Par défaut, le ciel dessiné reste. Les photos d'Ouman ont été données par des
 * amis du propriétaire, avec leurs droits.
 *
 * Pour ajouter ou retirer une photo : une ligne dans [Photo], son image dans drawable-nodpi
 * (WebP, 1200 px au plus) et son nom dans strings_fond_photo.xml de chaque langue.
 */
object FondPhoto {

    enum class Photo(val cle: String, @StringRes val nom: Int, @DrawableRes val image: Int?) {
        CIEL("ciel", R.string.fond_photo_ciel, null),
        OUMAN_FACADE("ouman_facade", R.string.fond_photo_ouman_facade, R.drawable.fond_ouman_facade),
        OUMAN_INTERIEUR("ouman_interieur", R.string.fond_photo_ouman_interieur, R.drawable.fond_ouman_interieur);

        companion object {
            /** Une clé inconnue (photo retirée d'une version suivante) revient au ciel dessiné. */
            fun parse(cle: String?): Photo = values().firstOrNull { it.cle == cle } ?: CIEL
        }
    }

    /** La photo choisie, ou null pour le ciel dessiné. */
    fun choisie(context: Context): Photo? = Store.fondPhoto(context).takeIf { it.image != null }

    /** La photo voilée, prête à poser en fond de carte, ou null pour le ciel dessiné. */
    fun drawable(context: Context): Drawable? {
        val image = choisie(context)?.image ?: return null
        val bitmap = BitmapFactory.decodeResource(context.resources, image) ?: return null
        return PhotoVoilee(bitmap)
    }
}

/**
 * La photo recadrée au centre à la taille de la carte, sous un voile sombre en haut et en bas :
 * le texte blanc des accueils reste lisible, comme sur le ciel du soir.
 */
class PhotoVoilee(private val bitmap: Bitmap) : Drawable() {
    private val image = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
    private val voile = Paint()
    private val source = Rect()

    override fun onBoundsChange(bounds: Rect) {
        val w = bounds.width().toFloat()
        val h = bounds.height().toFloat()
        if (w <= 0f || h <= 0f) return
        val echelle = maxOf(w / bitmap.width, h / bitmap.height)
        val sw = (w / echelle).toInt().coerceAtMost(bitmap.width)
        val sh = (h / echelle).toInt().coerceAtMost(bitmap.height)
        val sx = (bitmap.width - sw) / 2
        val sy = (bitmap.height - sh) / 2
        source.set(sx, sy, sx + sw, sy + sh)
        voile.shader = LinearGradient(0f, bounds.top.toFloat(), 0f, bounds.bottom.toFloat(),
            intArrayOf(0x8C000000.toInt(), 0x33000000, 0xA6000000.toInt()), floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP)
    }

    override fun draw(canvas: Canvas) {
        canvas.drawBitmap(bitmap, source, bounds, image)
        canvas.drawRect(bounds, voile)
    }

    override fun setAlpha(alpha: Int) { image.alpha = alpha }
    override fun setColorFilter(colorFilter: ColorFilter?) { image.colorFilter = colorFilter }
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.OPAQUE
}
