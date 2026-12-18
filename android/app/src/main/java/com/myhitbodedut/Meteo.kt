package com.myhitbodedut

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/**
 * La météo du lieu dans le ciel du Jour (18/12). Le propriétaire : « je veux que l'arrière-plan
 * s'adapte à la météo locale ». Édition complète seulement (la seule qui déclare Internet),
 * derrière son interrupteur des Réglages, éteint par défaut, et seulement quand un lieu des
 * zmanim est choisi : la position, arrondie au dixième de degré (une dizaine de kilomètres),
 * part vers api.open-meteo.com, gratuit, sans compte ni clé ; rien d'autre. Une fois par heure
 * au plus ; la réponse (le code du temps et la part du ciel couverte) reste sur le téléphone.
 *
 * Le temps devient un [Effet] sur le ciel : nuages en nombre, ciel grisé, astre et étoiles
 * voilés, pluie, neige, brume. CielPage le dessine, TeintesCiel garde tout texte lisible.
 * Même logique côté web (meteo.js).
 */
object Meteo {
    const val OPEN_METEO = "https://api.open-meteo.com/v1/forecast"

    /** Une heure : la météo n'est pas redemandée plus souvent. */
    const val DUREE_MS = 60 * 60 * 1000L

    /** Au-delà de trois heures, une météo gardée ne vaut plus : le ciel redevient celui de l'heure. */
    const val PERIMEE_MS = 3 * 60 * 60 * 1000L

    enum class Temps(val cle: String) {
        CLAIR("clair"), NUAGEUX("nuageux"), COUVERT("couvert"), BROUILLARD("brouillard"),
        BRUINE("bruine"), PLUIE("pluie"), AVERSE("averse"), NEIGE("neige"), ORAGE("orage");

        companion object {
            fun de(cle: String?): Temps? = values().firstOrNull { it.cle == cle }
        }
    }

    /** Le temps lu, la part du ciel couverte (0 à 1), son intensité (0 à 1) et quand il a été lu (ms). */
    data class Releve(val temps: Temps, val couverture: Double, val intensite: Double, val lu: Long)

    /**
     * Ce que le temps fait au ciel, chaque part de 0 à 1 : le nombre de nuages (en part des
     * [PlanCiel.NUAGES] ; null : le ciel d'avant, sans météo), le gris du ciel, ce qui reste de
     * l'astre et des étoiles, la pluie, la neige, la brume, l'orage.
     */
    data class Effet(
        val nuages: Double?, val gris: Double, val astre: Double, val etoiles: Double,
        val pluie: Double, val neige: Double, val brume: Double, val orage: Boolean,
    ) {
        companion object {
            /** Sans météo : le ciel tel qu'il était. */
            val AUCUN = Effet(null, 0.0, 1.0, 1.0, 0.0, 0.0, 0.0, false)
        }
    }

    /** L'adresse demandée : la position arrondie au dixième de degré, le temps présent seulement. */
    fun adresse(latitude: Double, longitude: Double): String {
        val f = { v: Double -> "%.1f".format(Locale.ROOT, v) }
        return "$OPEN_METEO?latitude=${f(latitude)}&longitude=${f(longitude)}&current=weather_code,cloud_cover"
    }

    /**
     * Le code WMO du temps (celui d'Open-Meteo) et la part couverte (%) → le relevé. Null si le
     * code est inconnu.
     */
    fun releve(code: Int, couverturePct: Double, lu: Long): Releve? {
        val c = (couverturePct / 100).coerceIn(0.0, 1.0)
        val (temps, intensite) = when (code) {
            0 -> Temps.CLAIR to 0.0
            1 -> Temps.CLAIR to 0.0
            2 -> Temps.NUAGEUX to 0.0
            3 -> Temps.COUVERT to 0.0
            45, 48 -> Temps.BROUILLARD to 1.0
            51, 56 -> Temps.BRUINE to 0.3
            53 -> Temps.BRUINE to 0.5
            55, 57 -> Temps.BRUINE to 0.7
            61, 66 -> Temps.PLUIE to 0.4
            63 -> Temps.PLUIE to 0.7
            65, 67 -> Temps.PLUIE to 1.0
            80 -> Temps.AVERSE to 0.5
            81 -> Temps.AVERSE to 0.8
            82 -> Temps.AVERSE to 1.0
            71, 77, 85 -> Temps.NEIGE to 0.4
            73 -> Temps.NEIGE to 0.7
            75, 86 -> Temps.NEIGE to 1.0
            95 -> Temps.ORAGE to 0.8
            96, 99 -> Temps.ORAGE to 1.0
            else -> return null
        }
        // Un ciel couvert, pluvieux ou neigeux l'est toujours un peu, quoi que dise la part couverte.
        val couverture = when (temps) {
            Temps.CLAIR -> minOf(c, 0.3)
            Temps.NUAGEUX -> c.coerceIn(0.3, 0.8)
            else -> maxOf(c, 0.85)
        }
        return Releve(temps, couverture, intensite, lu)
    }

    /** La réponse d'Open-Meteo : `current.weather_code` et `current.cloud_cover`. Null si illisible. */
    fun lire(json: String, lu: Long): Releve? = try {
        val c = JSONObject(json).getJSONObject("current")
        releve(c.getInt("weather_code"), c.optDouble("cloud_cover", 0.0).takeUnless { it.isNaN() } ?: 0.0, lu)
    } catch (e: org.json.JSONException) {
        null
    }

    /** Le relevé → ce qu'il fait au ciel. */
    fun effet(r: Releve?): Effet {
        if (r == null) return Effet.AUCUN
        val k = r.intensite
        val couvert = r.couverture
        return when (r.temps) {
            Temps.CLAIR, Temps.NUAGEUX -> Effet(couvert, 0.15 * couvert, 1.0 - 0.4 * couvert, 1.0 - 0.6 * couvert, 0.0, 0.0, 0.0, false)
            Temps.COUVERT -> Effet(1.0, 0.6, 0.15, 0.0, 0.0, 0.0, 0.0, false)
            Temps.BROUILLARD -> Effet(0.5, 0.55, 0.25, 0.0, 0.0, 0.0, 1.0, false)
            Temps.BRUINE -> Effet(1.0, 0.6, 0.1, 0.0, 0.25 + 0.25 * k, 0.0, 0.3, false)
            Temps.PLUIE, Temps.AVERSE -> Effet(1.0, 0.6 + 0.2 * k, 0.05, 0.0, 0.4 + 0.6 * k, 0.0, 0.0, false)
            Temps.NEIGE -> Effet(1.0, 0.55, 0.1, 0.0, 0.0, 0.4 + 0.6 * k, 0.2, false)
            Temps.ORAGE -> Effet(1.0, 0.85, 0.0, 0.0, 1.0, 0.0, 0.0, true)
        }
    }

    /** Le relevé gardé vaut encore à [maintenant] ? */
    fun valable(r: Releve?, maintenant: Long): Boolean = r != null && maintenant - r.lu in 0 until PERIMEE_MS

    /** Faut-il le redemander à [maintenant] ? */
    fun aRedemander(r: Releve?, maintenant: Long): Boolean = r == null || maintenant - r.lu !in 0 until DUREE_MS

    /**
     * Demande la météo de la position (hors du fil de l'interface). Null en cas d'échec : le ciel
     * garde l'ancien relevé tant qu'il vaut, puis redevient celui de l'heure.
     */
    fun demander(latitude: Double, longitude: Double, maintenant: Long, lecteur: Lecteur = Reseau): Releve? = try {
        val (code, corps) = lecteur.lire(adresse(latitude, longitude))
        if (code in 200..299) lire(corps, maintenant) else null
    } catch (e: java.io.IOException) {
        null
    } catch (e: SecurityException) {
        // Sans la permission Internet (édition légère), rien ne part.
        null
    }

    /** Ce qui lit une adresse : le réseau, ou un faux dans les tests. (code HTTP, corps) */
    fun interface Lecteur {
        fun lire(adresse: String): Pair<Int, String>
    }

    /** HTTPS seulement, sans redirection, comme RouteVol. */
    object Reseau : Lecteur {
        override fun lire(adresse: String): Pair<Int, String> {
            val c = URL(adresse).openConnection() as HttpURLConnection
            c.connectTimeout = 15_000
            c.readTimeout = 20_000
            c.instanceFollowRedirects = false
            try {
                val code = c.responseCode
                val flux = (if (code in 200..299) c.inputStream else c.errorStream) ?: return code to ""
                return code to flux.bufferedReader().use { it.readText() }
            } finally {
                c.disconnect()
            }
        }
    }

    /** Le relevé gardé en texte : « temps;couverture;intensité;lu ». */
    fun enTexte(r: Releve): String = listOf(r.temps.cle, r.couverture, r.intensite, r.lu).joinToString(";")

    fun deTexte(s: String?): Releve? {
        val p = s?.split(";") ?: return null
        if (p.size != 4) return null
        val temps = Temps.de(p[0]) ?: return null
        return Releve(temps, p[1].toDoubleOrNull() ?: return null, p[2].toDoubleOrNull() ?: return null, p[3].toLongOrNull() ?: return null)
    }
}
