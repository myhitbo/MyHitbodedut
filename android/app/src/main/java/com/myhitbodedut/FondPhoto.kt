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
 * Instant (26/12). Par défaut, une photo tirée au hasard à chaque ouverture (27/12) ; le ciel
 * dessiné et chaque photo restent au choix. Les photos d'Ouman ont été données par des amis du
 * propriétaire, avec leurs droits ; les paysages viennent d'Unsplash (licence libre, sans crédit
 * obligatoire) ; les lieux saints de Wikimedia Commons, crédités dans l'écran Licences
 * (licences_photos). La liste et les auteurs : images/fonds-photo.md.
 *
 * Pour ajouter ou retirer une photo : une ligne dans [Photo], son image dans drawable-nodpi
 * (WebP, 1200 px au plus) et son nom dans strings_fond_photo.xml de chaque langue.
 */
object FondPhoto {

    enum class Photo(val cle: String, @StringRes val nom: Int, @DrawableRes val image: Int?) {
        HASARD("hasard", R.string.fond_photo_hasard, null),
        CIEL("ciel", R.string.fond_photo_ciel, null),
        OUMAN_FACADE("ouman_facade", R.string.fond_photo_ouman_facade, R.drawable.fond_ouman_facade),
        OUMAN_INTERIEUR("ouman_interieur", R.string.fond_photo_ouman_interieur, R.drawable.fond_ouman_interieur),
        FORET_LUMIERE("foret_lumiere", R.string.fond_photo_foret_lumiere, R.drawable.fond_foret_lumiere),
        LAC_MONTAGNES("lac_montagnes", R.string.fond_photo_lac_montagnes, R.drawable.fond_lac_montagnes),
        VOIE_LACTEE("voie_lactee", R.string.fond_photo_voie_lactee, R.drawable.fond_voie_lactee),
        DESERT_ETOILE("desert_etoile", R.string.fond_photo_desert_etoile, R.drawable.fond_desert_etoile),
        KOTEL("kotel", R.string.fond_photo_kotel, R.drawable.fond_kotel),
        AIX_LES_BAINS("aix_les_bains", R.string.fond_photo_aix_les_bains, R.drawable.fond_aix_les_bains),
        LAC_DU_BOURGET("lac_du_bourget", R.string.fond_photo_lac_du_bourget, R.drawable.fond_lac_du_bourget),
        TIGNES("tignes", R.string.fond_photo_tignes, R.drawable.fond_tignes),
        DEUX_ALPES("deux_alpes", R.string.fond_photo_deux_alpes, R.drawable.fond_deux_alpes),
        KASBAH_MAROC("kasbah_maroc", R.string.fond_photo_kasbah_maroc, R.drawable.fond_kasbah_maroc),
        DUNES_MAROC("dunes_maroc", R.string.fond_photo_dunes_maroc, R.drawable.fond_dunes_maroc),
        MER_MORTE("mer_morte", R.string.fond_photo_mer_morte, R.drawable.fond_mer_morte),
        KINNERET("kinneret", R.string.fond_photo_kinneret, R.drawable.fond_kinneret),
        EILAT("eilat", R.string.fond_photo_eilat, R.drawable.fond_eilat),
        MEDITERRANEE("mediterranee", R.string.fond_photo_mediterranee, R.drawable.fond_mediterranee),
        TARANAKI("taranaki", R.string.fond_photo_taranaki, R.drawable.fond_taranaki),
        LAC_NZ("lac_nz", R.string.fond_photo_lac_nz, R.drawable.fond_lac_nz),
        MONTAGNE_NZ("montagne_nz", R.string.fond_photo_montagne_nz, R.drawable.fond_montagne_nz),
        ULURU("uluru", R.string.fond_photo_uluru, R.drawable.fond_uluru),
        LAGON_AUSTRALIE("lagon_australie", R.string.fond_photo_lagon_australie, R.drawable.fond_lagon_australie),
        CREPUSCULE_AUSTRALIE("crepuscule_australie", R.string.fond_photo_crepuscule_australie, R.drawable.fond_crepuscule_australie),
        KEVER_RAHEL("kever_rahel", R.string.fond_photo_kever_rahel, R.drawable.fond_kever_rahel),
        MERON("meron", R.string.fond_photo_meron, R.drawable.fond_meron),
        ARI("ari", R.string.fond_photo_ari, R.drawable.fond_ari),
        ALKABETS("alkabets", R.string.fond_photo_alkabets, R.drawable.fond_alkabets),
        RABBI_MEIR("rabbi_meir", R.string.fond_photo_rabbi_meir, R.drawable.fond_rabbi_meir),
        RAMHAL("ramhal", R.string.fond_photo_ramhal, R.drawable.fond_ramhal);

        companion object {
            /** Sans choix, ou pour une clé inconnue (photo retirée d'une version suivante) : au hasard. */
            fun parse(cle: String?): Photo = values().firstOrNull { it.cle == cle } ?: HASARD

            /** Les vraies photos, celles que le hasard tire. */
            val PHOTOS: List<Photo> get() = values().filter { it.image != null }
        }
    }

    /** La photo tirée pour cette ouverture de l'accueil, quand le réglage est « au hasard ». */
    private var tiree: Photo? = null

    /**
     * La photo à poser, ou null pour le ciel dessiné. « Au hasard » tire une photo à chaque ouverture
     * de l'accueil ([nouveauTirage]) et la garde tant que l'écran vit (rotation, retour d'un réglage).
     */
    fun choisie(context: Context): Photo? = when (val p = Store.fondPhoto(context)) {
        Photo.HASARD -> tiree ?: Photo.PHOTOS.random().also { tiree = it }
        else -> p.takeIf { it.image != null }
    }

    /** Un nouveau tirage pour la prochaine ouverture de l'accueil. */
    fun nouveauTirage() { tiree = null }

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
