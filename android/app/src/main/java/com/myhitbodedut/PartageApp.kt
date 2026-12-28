package com.myhitbodedut

import android.content.Context
import android.content.Intent

/**
 * Partager l'application (17/12).
 *
 * Le partage joignait l'adresse web. Un ami qui la suit lit l'application
 * dans son navigateur : rien n'est installé, Google ne compte rien, et il
 * ne peut pas laisser d'avis. Cette édition étant celle du Play Store, les
 * partages mènent désormais à sa fiche.
 *
 * Le premier jet regardait d'abord si com.android.vending était là, pour
 * retomber sur le site sinon. Depuis Android 11 la visibilité des paquets
 * est filtrée : sans « queries » dans le manifeste, cette lecture échoue
 * même quand Play est installé, et le partage serait reparti vers le site
 * sur presque tous les téléphones — exactement ce qu'il fallait corriger.
 * Sans Play, l'adresse s'ouvre de toute façon dans le navigateur.
 *
 * Rien ne part sans un geste : Android ouvre son choix d'applications, et
 * c'est l'utilisateur qui désigne le destinataire.
 */
object PartageApp {

    /** La fiche de l'application sur le Play Store, jointe à chaque partage. */
    const val LIEN_PLAY = "https://play.google.com/store/apps/details?id=com.myhitbodedut"

    /** « Partager l'application » : un mot, puis le lien. */
    fun partager(c: Context) {
        val texte = c.getString(R.string.partage_app_texte) + "\n" +
            c.getString(R.string.partage_lien, LIEN_PLAY)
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
