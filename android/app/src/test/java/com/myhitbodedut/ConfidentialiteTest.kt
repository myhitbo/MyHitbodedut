package com.myhitbodedut

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Les règles de confidentialité (31/10, Google Play) : la page publique
 * existe, en trois langues, le site la publie, les réglages y mènent, et ce
 * qu'elle affirme tient encore dans le code. Si l'un de ces faits change, ce
 * test échoue : la page est à relire avant de toucher au test.
 */
class ConfidentialiteTest {

    private val page = File("../../web/src/confidentialite.html")
    private val html by lazy { page.readText() }
    private fun source(f: String) = File("src/main/java/com/myhitbodedut/$f").readText()

    private fun section(id: String) = html.substringAfter("<section id=\"$id\"").substringBefore("</section>")

    @Test
    fun `la page existe en trois langues`() {
        assertFalse("le repère du contact est resté", html.contains("TODO_CONTACT"))
        assertTrue("web/src/confidentialite.html manque", page.isFile)
        listOf("fr", "en", "he").forEach { assertTrue("section $it", html.contains("<section id=\"$it\"")) }
        assertTrue(html.contains("<section id=\"he\" lang=\"he\" dir=\"rtl\">"))
        // Une page à part, sans script ni ressource d'ailleurs.
        assertFalse(html.contains("<script"))
        assertFalse(Regex("""(src|href)="https?://""").containsMatchIn(html))
    }

    @Test
    fun `le site la copie et les reglages y menent`() {
        val build = File("../../web/build.mjs").readText()
        assertTrue("build.mjs ne copie plus web/src en entier", build.contains("cpSync(SRC, DIST, { recursive: true })"))
        val reglages = source("SettingsActivity.kt")
        assertTrue(reglages.contains("CelebrationActivity.LIEN_WEB + \"confidentialite.html\""))
        assertTrue(source("CelebrationActivity.kt").contains("const val LIEN_WEB = \"https://myhitbodedut.pages.dev/\""))
        assertTrue(File("src/main/res/layout/activity_settings.xml").readText().contains("@string/settings_confidentialite"))
    }

    /**
     * La même adresse dans les trois éditions (17/12).
     *
     * Ce test ne tenait qu'Android et le site ; iOS a dérivé tout seul, et y est
     * resté : il gardait `hil123.github.io`, morte depuis que le compte s'appelle
     * `myhitbo`. Ses deux partages menaient à une page d'erreur, et le lien des
     * règles de confidentialité aussi — ce que Google Play et l'App Store exigent
     * de trouver. Ses propres tests épinglaient l'adresse morte, donc ils
     * passaient au vert et rien ne sonnait. L'adresse n'est maintenant écrite
     * qu'une fois par édition, et ce test tient les trois ensemble.
     */
    @Test
    fun `les trois editions pointent vers la meme adresse`() {
        val adresse = "https://myhitbodedut.pages.dev/"
        assertTrue("Android", source("CelebrationActivity.kt").contains("const val LIEN_WEB = \"$adresse\""))
        assertTrue("le site", File("../../web/src/js/app.js").readText().contains("const LIEN_WEB = '$adresse';"))
        val ecrans = File("../../ios/Paquets/Coeur/Sources/Ecrans")
        fun swift(f: String) = File(ecrans, "$f.swift").readText()
        assertTrue("iOS, l'adresse", swift("CelebrationModele").contains("public static let lienWeb = \"$adresse\""))
        // Le 'hizouk et la confidentialité la reprennent, au lieu de la recopier.
        assertTrue("iOS, le 'hizouk", swift("ChizukModele").contains("public static let lienWeb = CelebrationModele.lienWeb"))
        assertTrue("iOS, la confidentialité", swift("ReglagesModele")
            .contains("public static let lienConfidentialite = CelebrationModele.lienWeb + \"confidentialite.html\""))
        val morte = File("../../ios").walkTopDown()
            .filter { it.isFile && it.extension == "swift" && it.readText().contains("hil123.github.io") }
            .map { it.path }.toList()
        assertEquals("l'ancienne adresse est revenue", emptyList<String>(), morte)
    }

    @Test
    fun `chaque langue dit les memes faits`() {
        val faits = mapOf(
            "fr" to listOf("SharedPreferences", "exclus", "Transfert d’appareil", "JSON", "approximative", "opensky-network.org",
                "dixième de degré", "désactivé par défaut", "api.adsbdb.com", "numéro de vol", "Ni compte, ni publicité, ni outil d’analyse", "propre messagerie"),
            "en" to listOf("SharedPreferences", "excluded", "Device transfer", "JSON", "Approximate location", "opensky-network.org",
                "tenth of a degree", "off by default", "api.adsbdb.com", "flight number", "No account, no ads, no audience analytics", "own mail app"),
            "he" to listOf("SharedPreferences", "אינם נכללים", "העברה למכשיר חדש", "JSON", "מיקום משוער", "opensky-network.org",
                "לעשירית מעלה", "כבוי כברירת מחדל", "api.adsbdb.com", "מספר הטיסה", "אין חשבון, אין פרסומות", "בתוכנת הדואר שלכם"),
        )
        faits.forEach { (langue, mots) ->
            val texte = section(langue)
            mots.forEach { assertTrue("$langue : « $it » manque", texte.contains(it)) }
            assertTrue("$langue : le contact", texte.contains("<a href=\"mailto:myhitbodedut26@gmail.com\">"))
            assertTrue("$langue : l'éditeur", texte.contains("MyHitbodedut Team"))
            // Compte Play « organisation » (16/11) : la page nomme l'association, titulaire du compte.
            assertTrue("$langue : l'association", texte.contains("HACHIVEINOU LÉTORATEKHA"))
        }
    }

    /** TWEBCONF-10/18 : la date des règles est la même dans les trois langues ; à changer avec le texte. */
    @Test
    fun `la date des regles est la meme dans les trois langues`() {
        val dateRegles = mapOf("fr" to "Mise à jour : 16 novembre 2026", "en" to "Last updated: 16 November 2026", "he" to "עודכן: 16 בנובמבר 2026")
        dateRegles.forEach { (langue, date) ->
            val datee = Regex("""<p class="date">([^.]*)\.""").find(section(langue))?.groupValues?.get(1)
            assertTrue("$langue : date « $date » attendue, trouvé « $datee »", datee == date)
        }
    }

    /** TWEBCONF-18 : formules devenues fausses (position relue sans geste) : elles ne reviennent pas. */
    @Test
    fun `les formules perimees ne reviennent pas`() {
        listOf("n’apparaît que", "only appears", "מופיעה רק").forEach { assertFalse("« $it »", html.contains(it)) }
    }

    /**
     * TWEBCONF-18 : une construction avec relais (-PrelaisVol=https://…) envoie l'indicatif et la
     * position au relais du développeur ; la page doit alors le dire dans les trois langues.
     */
    @Test
    fun `avec un relais la page parle du relais`() {
        if (BuildConfig.RELAIS_VOL.isEmpty()) return
        mapOf("fr" to "relais", "en" to "relay", "he" to "ממסר").forEach { (langue, mot) ->
            assertTrue("$langue : « $mot » manque alors que RELAIS_VOL est configuré", section(langue).contains(mot))
        }
    }

    // --- Ce que la page affirme, relu dans le code ----------------------------------

    @Test
    fun `journal exclu du nuage et inclus au transfert`() {
        val sauvegarde = File("src/main/res/xml/backup_rules.xml").readText()
        assertFalse(sauvegarde.contains("<include domain=\"sharedpref\" path=\"myhitbodedut-journal.xml\""))
        assertTrue(sauvegarde.contains("<include domain=\"sharedpref\" path=\"myhitbodedut.xml\""))
        val regles = File("src/main/res/xml/data_extraction_rules.xml").readText()
        val nuage = regles.substringAfter("<cloud-backup>").substringBefore("</cloud-backup>")
        val transfert = regles.substringAfter("<device-transfer>").substringBefore("</device-transfer>")
        assertFalse(nuage.contains("myhitbodedut-journal.xml"))
        assertTrue(nuage.contains("path=\"myhitbodedut.xml\""))
        assertTrue(transfert.contains("path=\"myhitbodedut-journal.xml\""))
        // Le prénom vit avec le journal.
        assertTrue(source("Store.kt").contains("journalPrefs(context).edit().putString(KEY_NAME"))
    }

    @Test
    fun `l export ne contient pas la position`() {
        val export = source("Store.kt").substringAfter("fun exportJson").substringBefore("fun importJson")
        assertFalse(export.contains("KEY_LIEU"))
        assertFalse(export.contains("lieuZmanim"))
    }

    @Test
    fun `opensky recoit un carre de dix degres arrondi au dixieme`() {
        val suivi = source("SuiviVol.kt")
        assertTrue(suivi.contains("const val DEMI_COTE = 5.0"))
        assertTrue(suivi.contains("val f = { v: Double -> \"%.1f\".format(java.util.Locale.ROOT, v) }"))
        assertEquals("https://opensky-network.org/api/states/all?lamin=27.8&lomin=30.2&lamax=37.8&lomax=40.2",
            SuiviVol.adresseEtats(SuiviVol.carres(32.8123, 35.2456).single()))
        // Le suivi en direct est désactivé tant que l'utilisateur ne l'active pas.
        assertTrue(source("Store.kt").contains("getBoolean(KEY_SUIVI_DIRECT, false)"))
        // L'indicatif ne part pas : il est cherché dans la réponse.
        assertFalse(SuiviVol.adresseEtats(SuiviVol.carres(32.8, 35.2).single()).contains("callsign"))
    }

    @Test
    fun `adsbdb ne recoit que le numero de vol`() {
        val demandees = mutableListOf<String>()
        RouteVol.chercher("LY 81", null) { adresse -> demandees += adresse; 404 to "" }
        assertTrue(demandees.isNotEmpty())
        demandees.forEach {
            assertTrue(it, it.startsWith("https://api.adsbdb.com/v0/callsign/") || it.startsWith("https://api.adsbdb.com/v0/airline/"))
            assertFalse(it, it.contains("?"))
        }
    }

    /** Les deux services de vol sont derrière le même interrupteur, éteint par défaut (02/11). */
    @Test
    fun `adsbdb aussi attend l interrupteur des services en ligne`() {
        val vol = source("VolActivity.kt")
        // La loupe est toujours visible (04/11) ; éteinte, elle demande l'accord avant tout envoi.
        val loupe = vol.substringAfter("private fun loupe() {").substringBefore("\n    }\n")
        assertTrue("la loupe cherche sans l'interrupteur", loupe.contains("if (Store.suiviDirect(this)) return chercherRoute()"))
        assertTrue("la loupe n'allume pas l'interrupteur sur accord", loupe.contains("Store.setSuiviDirect(this, true)"))
        val route = vol.substringAfter("private fun chercherRoute() {").substringBefore("RouteVol.chercher(")
        assertTrue("chercherRoute part sans l'interrupteur", route.contains("if (!BuildConfig.SUIVI_VOL || !Store.suiviDirect(this)) return"))
        assertEquals("un seul appel réseau d'adsbdb", 1, vol.split("RouteVol.chercher(").size - 1)
        val web = File("../../web/src/js/app.js").readText()
        assertTrue(web.substringAfter("async function chercherRouteVol(v) {").substringBefore("Vol.chercherRoute(")
            .contains("if (!store.suiviDirect()) return;"))
    }

    @Test
    fun `seule l edition complete declare Internet`() {
        assertFalse(File("src/main/AndroidManifest.xml").readText().contains("android.permission.INTERNET"))
        assertTrue(File("src/full/AndroidManifest.xml").readText().contains("android.permission.INTERNET"))
        assertFalse(File("src/light/AndroidManifest.xml").let { it.isFile && it.readText().contains("android.permission.INTERNET") })
    }
}
