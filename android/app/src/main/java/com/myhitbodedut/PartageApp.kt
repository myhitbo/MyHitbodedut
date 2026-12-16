package com.myhitbodedut

import android.content.Context
import android.content.Intent

/**
 * Partager l'application (17/12).
 *
 * Le partage de séance joignait l'adresse web. Un ami qui la suit lit
 * l'application dans son navigateur : rien n'est installé, Google ne compte
 * rien, et il ne peut pas laisser d'avis. Sur Android on envoie donc la
 * fiche du Play Store ; la version web reste le repli, pour un appareil
 * sans Play et pour l'édition web.
 *
 * Rien ne part sans un geste : Android ouvre son choix d'applications, et
 * c'est l'utilisateur qui désigne le destinataire.
 */
object PartageApp {

    /** La fiche de l'application sur le Play Store. */
    const val LIEN_PLAY = "https://play.google.com/store/apps/details?id=com.myhitbodedut"

    /** La version web, pour qui n'a pas le Play Store. */
    const val LIEN_WEB = "https://myhitbodedut.pages.dev/"

    /** Le lien à joindre à un partage, sur cette édition. */
    fun lien(c: Context): String =
        if (playPresent(c)) LIEN_PLAY else LIEN_WEB

    private fun playPresent(c: Context): Boolean = runCatching {
        c.packageManager.getPackageInfo("com.android.vending", 0)
        true
    }.getOrDefault(false)

    /** « Partager l'application » : un mot, puis le lien. */
    fun partager(c: Context) {
        val texte = c.getString(R.string.partage_app_texte) + "\n" +
            c.getString(R.string.partage_lien, lien(c))
        val envoi = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, texte)
        runCatching {
            c.startActivity(
                Intent.createChooser(envoi, c.getString(R.string.partage_choix))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}
