package com.myhitbodedut

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Le défilement automatique des textes (16/11) : dix vitesses, la troisième par défaut, en
 * lignes plutôt qu'en pixels, et un défilement qui avance même aux vitesses les plus lentes.
 * Les mêmes nombres sont tenus par le site, le Nokia et l'iPhone.
 */
class DefilementAutoTest {

    @Test
    fun `dix vitesses de 6 a 124 dp par seconde, chacune 1,4 fois la precedente`() {
        val attendues = listOf(6.0, 8.4, 11.76, 16.46, 23.05, 32.27, 45.18, 63.25, 88.55, 123.97)
        attendues.forEachIndexed { i, v -> assertEquals(v, DefilementAuto.vitesse(i + 1, 1f, 1f).toDouble(), 0.01) }
        assertEquals(DefilementAuto.vitesse(1, 1f, 1f), DefilementAuto.vitesse(0, 1f, 1f))
        assertEquals(DefilementAuto.vitesse(10, 1f, 1f), DefilementAuto.vitesse(42, 1f, 1f))
        assertEquals(3, DefilementAuto.DEFAUT)
    }

    @Test
    fun `la vitesse suit la taille des lettres et la densite de l ecran`() {
        assertEquals(2 * DefilementAuto.vitesse(3, 1f, 1f), DefilementAuto.vitesse(3, 2f, 1f), 0.001f)
        assertEquals(3 * DefilementAuto.vitesse(3, 1f, 1f), DefilementAuto.vitesse(3, 1f, 3f), 0.001f)
    }

    @Test
    fun `la plus lente avance quand meme, image apres image`() {
        // 6 px/s à 60 images par seconde : un dixième de pixel par image.
        var reste = 0f
        var total = 0
        repeat(600) {
            val (px, r) = DefilementAuto.pas(6f, 16L, reste)
            total += px
            reste = r
        }
        // 600 images de 16 ms : 9,6 s, donc 57 ou 58 pixels.
        assertTrue("$total", total in 57..58)
        assertTrue(reste in 0f..1f)
    }

    @Test
    fun `cent petits pas valent un grand pas`() {
        var reste = 0f
        var total = 0
        repeat(100) {
            val (px, r) = DefilementAuto.pas(45f, 10L, reste)
            total += px
            reste = r
        }
        // Au pixel près : les flottants peuvent laisser 44,999 de côté.
        assertTrue("$total", total in 44..45)
        assertEquals(45f, total + reste, 0.01f)
    }

    @Test
    fun `chaque ecran de lecture a le defilement par la barre de lecture`() {
        val barre = File("src/main/java/com/myhitbodedut/ReglagesLecture.kt").readText()
        assertTrue(barre.contains("DefilementAuto(activite, defilement,"))
        // Une liste donne sa position par computeVerticalScrollOffset (scrollY y reste à 0) ; DefilementAuto, lu par
        // l'oracle d'iOS sans AndroidX, ne nomme pas RecyclerView.
        assertTrue(barre.contains("position = { (defilement as? RecyclerView)?.computeVerticalScrollOffset() ?: defilement.scrollY }"))
        assertTrue(!File("src/main/java/com/myhitbodedut/DefilementAuto.kt").readText().contains("androidx"))
        assertTrue(barre.contains("R.drawable.ic_lecture_defiler, R.string.lecture_defiler"))
        // Le doigt sur le texte, dans une liste comme dans une vue qui défile : l'appui est vu par l'indicateur,
        // posé par-dessus le texte, avant qu'une vue du texte le prenne (24/11) ; la suite du geste par la fenêtre,
        // pour savoir s'il a glissé (02/12).
        assertTrue(barre.contains("surToucher = { reglages.doigtSurLeTexte(it) }"))
        assertTrue(barre.contains("reglages.suivreLeDoigt(e)\n                    return suivant.dispatchTouchEvent(e)"))
        val indicateur = File("src/main/java/com/myhitbodedut/IndicateurDefilement.kt").readText()
        val voit = indicateur.substringAfter("override fun dispatchTouchEvent(").substringBefore("\n    }")
        assertTrue(voit, voit.contains("surToucher?.invoke(event)") && voit.trimEnd().endsWith("return false"))
        listOf("values", "values-en", "values-iw", "values-es", "values-ar-rTN").forEach { d ->
            val textes = File("src/main/res/$d/strings.xml").readText()
            listOf("lecture_defiler", "lecture_defiler_pause", "lecture_vitesse", "lecture_plus_vite", "lecture_moins_vite")
                .forEach { assertTrue("$d : $it", textes.contains("name=\"$it\"")) }
        }
        // Les six écrans qui posent la barre, donc le défilement.
        listOf("SiddurLectureActivity", "TehilimLectureActivity", "TikkunFlowActivity", "LibraryEntryActivity",
            "HalakhaActivity", "HilloulotActivity").forEach {
            assertTrue(it, File("src/main/java/com/myhitbodedut/$it.kt").readText().contains("ReglagesLecture.installer("))
        }
    }

    @Test
    fun `l ecran reste allume tant qu il defile, sur chaque ecran de lecture`() {
        // La halakha et les hilloulot n'ont pas VeilleLecture, que les réglages peuvent aussi couper : le téléphone
        // s'éteignait en plein défilement. La vue qui défile garde l'écran allumé, du départ à l'arrêt (24/11).
        val source = File("src/main/java/com/myhitbodedut/DefilementAuto.kt").readText()
        val demarrer = source.substringAfter("fun demarrer()").substringBefore("\n    }")
        val arreter = source.substringAfter("fun arreter()").substringBefore("\n    }")
        assertTrue(demarrer, demarrer.contains("defilement.keepScreenOn = true"))
        assertTrue(arreter, arreter.contains("defilement.keepScreenOn = false"))
    }

    @Test
    fun `glisser le texte ne l arrete pas, le toucher l arrete`() {
        // Le propriétaire (02/12) : en faisant défiler vers le bas, le défilement automatique s'arrêtait.
        val g = GesteSurLeTexte(seuil = 8f)
        // Un toucher : le doigt se lève sans avoir bougé (ou à peine).
        g.oublier(); g.pose(100f, 400f); g.bouge(103f, 404f)
        assertEquals(false, g.leve())
        // Un glissé vers le bas du texte (le doigt monte), puis vers le haut (le doigt descend).
        g.oublier(); g.pose(100f, 400f); g.bouge(100f, 380f); g.bouge(100f, 120f)
        assertEquals(true, g.leve())
        g.oublier(); g.pose(100f, 200f); g.bouge(101f, 260f)
        assertEquals(true, g.leve())
        // Revenu au point de départ : il a glissé quand même.
        g.oublier(); g.pose(100f, 400f); g.bouge(100f, 300f); g.bouge(100f, 400f)
        assertEquals(true, g.leve())
        // Deux doigts : jamais un toucher.
        g.oublier(); g.pose(100f, 400f); g.autreDoigt()
        assertEquals(true, g.leve())
        // Un appui hors du texte (la commande, la barre) ne compte pas.
        g.oublier(); g.bouge(100f, 100f)
        assertNull(g.leve())
        // Un seul lever par appui.
        g.oublier(); g.pose(1f, 1f)
        assertEquals(false, g.leve())
        assertNull(g.leve())
    }

    @Test
    fun `apres un glisse, il reprend quand le texte s est pose`() {
        val r = Repos()
        assertTrue(r.pose(0))
        r.attendre(1000)
        assertTrue(r.enCours)
        // L'élan : le texte file encore, de moins en moins.
        listOf(1060, 1100, 1120, 1130, 1131).forEach { assertFalse("$it", r.pose(it)) }
        // Posé : il faut six images sans bouger.
        repeat(DefilementAuto.IMAGES_AU_REPOS - 1) { assertFalse(r.pose(1131)) }
        assertTrue(r.pose(1131))
        assertFalse(r.enCours)
        // Un dernier pixel au milieu de l'attente la recommence.
        r.attendre(50)
        repeat(3) { r.pose(50) }
        assertFalse(r.pose(51))
        repeat(DefilementAuto.IMAGES_AU_REPOS - 1) { assertFalse(r.pose(51)) }
        assertTrue(r.pose(51))
        // Arrêté entre-temps : plus rien n'attend.
        r.attendre(0); r.finir()
        assertTrue(r.pose(7))
    }

    @Test
    fun `le doigt pose fait attendre le defilement, sans avancer ni rattraper le temps`() {
        val source = File("src/main/java/com/myhitbodedut/DefilementAuto.kt").readText()
        val avancer = source.substringAfter("private fun avancer()").substringBefore("\n    }")
        val attente = avancer.substringAfter("if (main || repos.enCours && !repos.pose(position())) {").substringBefore("}")
        assertTrue(attente, attente.contains("dernier = 0L") && attente.contains("return"))
        // Le toucher seul arrête ; un glissé fait attendre que le texte se pose.
        val leve = source.substringAfter("fun doigtLeve(glisse: Boolean)").substringBefore("\n    }")
        assertTrue(leve, leve.contains("if (glisse) repos.attendre(position()) else arreter()"))
    }
}
