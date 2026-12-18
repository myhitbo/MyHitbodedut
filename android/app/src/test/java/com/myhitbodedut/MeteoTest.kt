package com.myhitbodedut

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * La météo du lieu dans le ciel du Jour (18/12, Meteo) : ce qui part (la position arrondie au
 * dixième, rien d'autre), quand (l'interrupteur, une fois par heure), comment le temps se lit,
 * et que chaque texte reste lisible sous un ciel gris.
 */
class MeteoTest {

    @Test
    fun `open meteo ne recoit que la position arrondie au dixieme`() {
        assertEquals("https://api.open-meteo.com/v1/forecast?latitude=31.8&longitude=35.2&current=weather_code,cloud_cover",
            Meteo.adresse(31.7781, 35.2354))
        val demandees = mutableListOf<String>()
        Meteo.demander(-33.86881, 151.20929, 0L) { adresse -> demandees += adresse; 200 to """{"current":{"weather_code":61,"cloud_cover":90}}""" }
        assertEquals(listOf("https://api.open-meteo.com/v1/forecast?latitude=-33.9&longitude=151.2&current=weather_code,cloud_cover"), demandees)
    }

    @Test
    fun `les codes du temps`() {
        assertEquals(Meteo.Temps.CLAIR, Meteo.releve(0, 5.0, 0)!!.temps)
        assertEquals(Meteo.Temps.NUAGEUX, Meteo.releve(2, 50.0, 0)!!.temps)
        assertEquals(Meteo.Temps.COUVERT, Meteo.releve(3, 100.0, 0)!!.temps)
        assertEquals(Meteo.Temps.BROUILLARD, Meteo.releve(45, 100.0, 0)!!.temps)
        assertEquals(Meteo.Temps.PLUIE, Meteo.releve(63, 100.0, 0)!!.temps)
        assertEquals(Meteo.Temps.NEIGE, Meteo.releve(75, 100.0, 0)!!.temps)
        assertEquals(Meteo.Temps.ORAGE, Meteo.releve(95, 100.0, 0)!!.temps)
        assertNull(Meteo.releve(42, 0.0, 0))
        // Une pluie annoncée sous un ciel dit à moitié couvert reste un ciel couvert.
        assertTrue(Meteo.releve(61, 40.0, 0)!!.couverture >= 0.85)
        assertNull(Meteo.lire("{}", 0))
        assertNull(Meteo.lire("pas du json", 0))
        assertEquals(Meteo.Temps.PLUIE, Meteo.lire("""{"current":{"time":"2026-12-18T10:00","weather_code":61,"cloud_cover":90}}""", 0)!!.temps)
    }

    @Test
    fun `le releve se garde et se perime`() {
        val r = Meteo.releve(73, 100.0, 1_000_000L)!!
        assertEquals(r, Meteo.deTexte(Meteo.enTexte(r)))
        assertNull(Meteo.deTexte("n'importe;quoi"))
        assertFalse(Meteo.aRedemander(r, r.lu + 30 * 60_000))
        assertTrue(Meteo.aRedemander(r, r.lu + 61 * 60_000))
        assertTrue(Meteo.valable(r, r.lu + 2 * 60 * 60_000))
        assertFalse(Meteo.valable(r, r.lu + 4 * 60 * 60_000))
        assertEquals(Meteo.Effet.AUCUN, Meteo.effet(null))
    }

    @Test
    fun `les effets`() {
        val clair = Meteo.effet(Meteo.releve(0, 0.0, 0))
        assertEquals(0, PlanCiel.nuagesVisibles(clair.nuages))
        assertEquals(3, PlanCiel.nuagesVisibles(null))
        val pluie = Meteo.effet(Meteo.releve(65, 100.0, 0))
        assertEquals(PlanCiel.NUAGES.size / 4, PlanCiel.nuagesVisibles(pluie.nuages))
        assertTrue(pluie.pluie > 0.9 && pluie.gris > 0.5 && pluie.astre < 0.2)
        assertTrue(Meteo.effet(Meteo.releve(75, 100.0, 0)).neige > 0.9)
        assertTrue(Meteo.effet(Meteo.releve(45, 100.0, 0)).brume > 0.9)
    }

    /** Sous chaque temps, ciel gris, gouttes et flocons bornés : chaque encre garde son seuil. */
    @Test
    fun `chaque texte reste lisible par tous les temps`() {
        val encresSombres = listOf(0xFFE6EFE9 to 7.0, 0xFF9CB0A6 to 4.5, 0xFF6CD3A8 to 4.5, 0xFF6FB7E8 to 4.5, 0xFFE8B45C to 4.5)
            .map { TeintesCiel.Encre(it.first.toInt(), it.second) }
        val encresClaires = listOf(0xFF172B27 to 7.0, 0xFF5E706A to 4.5, 0xFF16775A to 4.5, 0xFF256A9A to 4.5, 0xFF8A5A00 to 4.5)
            .map { TeintesCiel.Encre(it.first.toInt(), it.second) }
        val fautes = mutableListOf<String>()
        for (sombre in listOf(true, false)) for (code in listOf(3, 45, 55, 65, 75, 99)) for (e in -20..50 step 2) {
            val encres = if (sombre) encresSombres else encresClaires
            val effet = Meteo.effet(Meteo.releve(code, 100.0, 0))
            val t = TeintesCiel.pourCiel(e.toDouble(), 1.0, sombre, encres, if (sombre) 0xFF101A16.toInt() else 0xFFF4F7F2.toInt(), effet.gris)
            for (u in 0..48) {
                val fond = t.degrade(u / 48f)
                val sousNuage = TeintesCiel.melange(TeintesCiel.melange(fond, t.bord, t.bordAlpha.toDouble()), t.corps, t.corpsAlpha.toDouble())
                listOf(fond, sousNuage,
                    TeintesCiel.melange(fond, t.pluie, t.pluieAlpha.toDouble()), TeintesCiel.melange(sousNuage, t.pluie, t.pluieAlpha.toDouble()),
                    TeintesCiel.melange(fond, t.neige, t.neigeAlpha.toDouble()), TeintesCiel.melange(sousNuage, t.neige, t.neigeAlpha.toDouble()),
                ).forEach { f -> if (!TeintesCiel.lisible(f, encres)) fautes += "code $code à $e° ${if (sombre) "sombre" else "clair"} : ${CielContinu.hexa(f)}" }
            }
        }
        assertTrue(fautes.take(20).joinToString("\n"), fautes.isEmpty())
    }

    @Test
    fun `rien ne part sans l interrupteur, eteint par defaut`() {
        val store = File("src/main/java/com/myhitbodedut/Store.kt").readText()
        assertTrue(store.contains("getBoolean(KEY_METEO, false)"))
        val main = File("src/main/java/com/myhitbodedut/MainActivity.kt").readText()
        val actualiser = main.substringAfter("private fun actualiserMeteo() {").substringBefore("\n    }\n")
        assertTrue(actualiser.contains("if (!BuildConfig.SUIVI_VOL || !Store.meteo(this) || meteoEnCours) return"))
        assertTrue(actualiser.contains("val lieu = Store.lieuZmanim(this) ?: return"))
        assertEquals("un seul appel réseau d'Open-Meteo", 1, main.split("Meteo.demander(").size - 1)
        // L'export ne contient pas la météo.
        val export = store.substringAfter("fun exportJson").substringBefore("fun importJson")
        assertFalse(export.contains("KEY_METEO"))
    }
}
