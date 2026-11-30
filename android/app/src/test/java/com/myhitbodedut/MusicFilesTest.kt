package com.myhitbodedut

import java.io.File
import java.security.MessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Les morceaux livrés avec l'application.
 *
 * MusicLibrary a besoin d'un Context, donc on ne l'instancie pas ici : on
 * vérifie ce qui se vérifie sans appareil — que chaque morceau déclaré a bien
 * son fichier, qu'aucun n'est livré deux fois sous deux noms, et que le poids
 * embarqué reste sous les yeux. Deux des fichiers envoyés étaient octet pour
 * octet identiques ; sans ce test le doublon serait parti dans l'APK.
 */
class MusicFilesTest {

    /**
     * Deux dossiers depuis le 29/10 : res/raw de main, que toute construction
     * livre, et celui de src/musique_hors_play, que seule la version GitHub
     * livre (PUBLICATION_PLAY_STORE.md § 3.2). Les tests valent pour leur
     * réunion, c'est-à-dire pour la version GitHub ; ceux du bas tiennent la
     * version Play.
     */
    private val rawPlay = File("src/main/res/raw")
    private val rawHorsPlay = File("src/musique_hors_play/res/raw")
    private val codePlay = File("src/main/java/com/myhitbodedut/MusiquePlay.kt").readText()
    private val codeHorsPlay = File("src/musique_hors_play/java/com/myhitbodedut/MusiqueHorsPlay.kt").readText()
    private val code = codePlay + codeHorsPlay

    /** Les morceaux d'un dossier : AAC (.m4a) depuis le 29/10, un .mp3 n'y est relevé que pour être refusé. */
    private fun audio(dossier: File): List<File> =
        dossier.listFiles { f -> f.name.endsWith(".m4a") || f.name.endsWith(".mp3") }.orEmpty().toList()
    private fun embarques(): List<File> = audio(rawPlay) + audio(rawHorsPlay)
    private val strings = File("src/main/res/values/strings.xml").readText()

    /** Les identifiants déclarés dans BUNDLED, dans l'ordre du fichier. */
    private fun declaresDans(code: String): List<String> =
        Regex("""Bundled\("([a-z0-9_]+)", R\.raw\.([a-z0-9_]+), R\.string\.([a-z0-9_]+)\)""")
            .findAll(code)
            .map { it.groupValues[1] + "|" + it.groupValues[2] + "|" + it.groupValues[3] }
            .toList()

    private val declares: List<String> = declaresDans(code)

    @Test
    fun `chaque morceau declare a son fichier et son titre`() {
        assertTrue("aucun morceau déclaré : la lecture est cassée", declares.isNotEmpty())
        declares.forEach { ligne ->
            val (id, res, titre) = ligne.split("|")
            assertEquals("l'identifiant et le fichier doivent porter le même nom", id, res)
            val f = embarques().firstOrNull { it.nameWithoutExtension == res } ?: File(rawPlay, "$res.m4a")
            assertTrue("fichier absent : ${f.path}", f.isFile)
            assertTrue("${f.name} est vide", f.length() > 1_000)
            assertTrue(
                "titre « $titre » absent de values/strings.xml",
                strings.contains("name=\"$titre\""),
            )
        }
    }

    @Test
    fun `aucun morceau n est livre deux fois sous deux noms`() {
        val fichiers = embarques()
        assertTrue("aucun morceau trouvé", fichiers.isNotEmpty())
        val parEmpreinte = fichiers.groupBy { f ->
            MessageDigest.getInstance("SHA-256").digest(f.readBytes()).joinToString("") {
                "%02x".format(it)
            }
        }
        parEmpreinte.forEach { (empreinte, memes) ->
            assertEquals(
                "mêmes octets sous plusieurs noms (${empreinte.take(12)}) : " +
                    memes.joinToString { it.name },
                1,
                memes.size,
            )
        }
    }

    @Test
    fun `tous les morceaux livres sont declares, et reciproquement`() {
        val surDisque = embarques().map { it.nameWithoutExtension }.sorted()
        val cites = declares.map { it.split("|")[1] }.sorted()
        assertEquals(
            "un morceau embarqué que personne ne joue, ou un morceau déclaré sans fichier",
            surDisque,
            cites,
        )
    }

    /**
     * Le poids de l'audio est le poids de l'APK : il ne se compresse plus, ni
     * par R8 ni par le zip. 30 morceaux pèsent dix fois le reste.
     *
     * **Correction — le remède que ce commentaire recommandait était faux.**
     * Il disait « télécharger les morceaux à la demande ». Or l'application
     * ne déclare **aucune permission INTERNET**, et c'est une propriété
     * revendiquée dans le README : pas de réseau, pas d'analytique. Le
     * téléchargement exigerait donc d'ajouter INTERNET, de trouver un
     * hébergement public — le dépôt est privé, il n'y en a pas — et de rendre
     * ces enregistrements publiquement téléchargeables, ce qui est un acte de
     * diffusion plus large que de livrer un APK.
     *
     * **Le vrai remède ne demande rien de neuf** : MusicActivity sait déjà
     * ouvrir un fichier du téléphone (OpenDocument → addUserTrack). Livrer une
     * petite sélection et laisser chacun ajouter les siens ramène l'APK à une
     * vingtaine de Mo, sans permission nouvelle, sans hébergement, sans
     * question de droits supplémentaire.
     *
     * Le seuil a été relevé cinq fois (40 → 80 → 110 → 130 → 150 → 230). La
     * quatrième, le 03/11, sur décision explicite du propriétaire, pour les
     * 23 morceaux de נעם שפייר et de Ianir, autorisés par écrit et livrés aussi
     * par la version Play (environ 146 Mo au total). 150 n'est pas une réserve
     * à remplir : c'est le point où la sélection doit remplacer l'accumulation.
     *
     * La cinquième, le 26/11, encore sur décision explicite du propriétaire
     * (« Relever le plafond »), pour dix morceaux de Shneor Lerer et neuf du
     * Yanuka : 224,2 Mo au total, 139,4 pour la version Play. 230 n'est pas
     * davantage une réserve.
     *
     * La sixième, le 30/11, encore sur décision explicite du propriétaire, pour
     * seize autres morceaux de Shneor Lerer (même accord écrit), dont trois
     * d'une à deux heures, découpés en onze parties : 488,4 Mo au total, 403,6
     * pour la version Play. Le seuil passe à 500. La version Play approche alors la limite de Google
     * pour le module de base (500 Mo compressés) : il ne reste qu'une
     * soixantaine de Mo.
     *
     * Et la version Play a sa propre limite de taille,
     * qui ne se relève pas d'ici (PUBLICATION_PLAY_STORE.md § 2, ligne « Taille »).
     */
    @Test
    fun `le poids embarque reste sous les yeux`() {
        val octets = embarques().sumOf { it.length() }
        val mo = octets / 1_048_576.0
        assertTrue(
            "audio embarqué : %.1f Mo. Seuil relevé six fois ".format(mo) +
                "(40 → 80 → 110 → 130 → 150 → 230 → 500). Le correctif est de n'embarquer qu'une " +
                "sélection et de laisser le reste dans musique/, que " +
                "MusicActivity sait déjà ouvrir depuis le téléphone — pas de " +
                "relever une septième fois, et surtout pas de télécharger à " +
                "la demande : l'édition complète ne déclare INTERNET que pour le " +
                "vol en ligne, et c'est une propriété revendiquée.",
            mo < 500.0,
        )
    }

    /**
     * Les morceaux embarqués sont en AAC 96 kb/s depuis le 29/10 (audit 1.390, écoute validée
     * par le propriétaire) : 130 Mo de MP3 devenus 85. Un MP3 revenu dans raw/ sans passer par
     * tools/audio.py ramènerait le poids d'avant.
     */
    @Test
    fun `chaque morceau embarque est en AAC`() {
        assertTrue("un mp3 dans raw/ : le réencoder (tools/audio.py)",
            embarques().none { it.name.endsWith(".mp3") })
        embarques().forEach { f ->
            val tete = f.inputStream().use { it.readNBytes(8) }
            assertTrue("${f.name} n'est pas un MP4 (« ftyp » absent)",
                tete.size == 8 && String(tete, 4, 4, Charsets.US_ASCII) == "ftyp")
        }
    }

    /**
     * Le dossier `musique/` — les morceaux gardés hors de l'APK — pèse
     * maintenant plus lourd que ce qui est embarqué, et rien ne le regardait.
     * `tools/ajoute_musique.py` contrôle à l'écriture ; ce test contrôle ce
     * qui est dans le dépôt, ce qui n'est pas la même chose : un fichier
     * déposé à la main échappe au premier et pas au second.
     */
    @Test
    fun `le dossier musique ne double ni ne contredit ce qui est embarque`() {
        val hors = File("../../musique").listFiles { f -> f.name.endsWith(".mp3") || f.name.endsWith(".m4a") }.orEmpty()
        assertTrue("dossier musique/ vide ou introuvable", hors.isNotEmpty())

        val embarques = embarques()
            .associateBy { empreinte(it) }
        // Réencodés, les embarqués n'ont plus les octets de leur MP3 d'origine : le nom tranche aussi.
        val nomsEmbarques = embarques.values.map { it.nameWithoutExtension }.toSet()
        val vues = HashMap<String, String>()
        hors.forEach { f ->
            val tete = f.inputStream().use { it.readNBytes(8) }
            assertTrue(
                "${f.name} n'est ni un MP3 (ID3, trame MPEG) ni un MP4",
                tete.copyOf(3).contentEquals("ID3".toByteArray()) ||
                    (tete.size >= 2 && tete[0] == 0xFF.toByte() && (tete[1].toInt() and 0xE0) == 0xE0) ||
                    (tete.size == 8 && String(tete, 4, 4, Charsets.US_ASCII) == "ftyp"),
            )
            assertTrue("${f.name} est à la fois dans musique/ et embarqué", f.nameWithoutExtension !in nomsEmbarques)
            val h = empreinte(f)
            assertTrue(
                "${f.name} est déjà embarqué sous le nom ${embarques[h]?.name} : " +
                    "le même enregistrement livré deux fois",
                !embarques.containsKey(h),
            )
            assertEquals(
                "mêmes octets sous deux noms dans musique/ : ${f.name} = ${vues[h]}",
                null,
                vues.put(h, f.name),
            )
            assertTrue(
                "${f.name} est dans musique/ mais déclaré dans MusicLibrary : " +
                    "il serait joué sans être dans l'APK",
                !code.contains("R.raw.${f.nameWithoutExtension},"),
            )
        }
    }

    /** Ce que la version Play livre, et rien d'autre (29/10). */
    @Test
    fun `la version Play ne livre que les morceaux autorises`() {
        // Yanuka, המלך בשדה, נעם שפייר et יניר קילינסקי (Ianir) : § 3.2. Liste écrite en
        // entier, pas un préfixe : chaque morceau ajouté à Play passe par ici.
        // 26/11 : neuf niggounim du Yanuka (accord oral) et dix morceaux de Shneor Lerer
        // (accord écrit du 21/11), sur décision du propriétaire. 30/11 : seize autres
        // morceaux de Shneor Lerer, même accord, sur décision du propriétaire.
        val autorises = listOf(
            "chabad_shabbos_shneor_lerer",
            "chabad_yamim_noraim_shneor_lerer",
            "hamelech_basade",
            "ianir_al_harega",
            "ianir_baal_shem_tov",
            "ianir_berditchev",
            "ianir_bessarabie",
            "ianir_eden_el_salvador",
            "ianir_hakol_milfanekha",
            "ianir_haleluhu",
            "ianir_hello",
            "ianir_houppa",
            "ianir_kabbalat_chabbat",
            "ianir_kol_bayaar",
            "ianir_mirage",
            "ianir_yohanan_hasandlar",
            "lerer_acheinu",
            "lerer_ani_maamin",
            "lerer_anim_zemirot",
            "lerer_berditchever_nigun",
            "lerer_chabad_jazz",
            "lerer_hanuka_songs",
            "lerer_keli_ata",
            "lerer_ki_hinei_kachomer",
            "lerer_nigun_abaal_shem_tov_for_babies",
            "lerer_nigun_shabbat_yom_tov",
            "lerer_nigunim_for_babies_4_1",
            "lerer_nigunim_for_babies_4_2",
            "lerer_nigunim_for_babies_4_3",
            "lerer_nigunim_for_babies_4_4",
            "lerer_nigunim_for_babies_4_5",
            "lerer_nigunim_rav_hillel_1",
            "lerer_nigunim_rav_hillel_2",
            "lerer_nigunim_rav_hillel_3",
            "lerer_nigunim_rav_hillel_4",
            "lerer_oy_rebbe_piano",
            "lerer_oyfn_pripetchik",
            "lerer_passover_melodies",
            "lerer_purim_songs",
            "lerer_relaxing_flowing_water_1",
            "lerer_relaxing_flowing_water_2",
            "lerer_shamil_nigun",
            "lerer_yaale_tachanuneinu",
            "nigunim_for_neshama_shneor_lerer",
            "relaxing_chabad_melodies_shneor_lerer",
            "shpayer_afilou",
            "shpayer_beyond",
            "shpayer_esh_kamanche",
            "shpayer_hithadshout",
            "shpayer_kenout",
            "shpayer_ki_hine_kahomer",
            "shpayer_pnima",
            "shpayer_tunnels_end",
            "tzomo_lecho_s_lerer",
            "vehi_sheamda_piano_shneor_lerer",
            "vehi_sheamda_s_lerer",
            "yanuka_a_part_of_me",
            "yanuka_anticipation",
            "yanuka_harping_his_praise",
            "yanuka_listening_to_the_heart",
            "yanuka_nigoun_3",
            "yanuka_shlomo_yehuda",
            "yanuka_shlomo_yehuda_2",
            "yanuka_the_king_will_return",
            "yanuka_the_truth_will_rise",
            "yanuka_yearning",
        )
        assertEquals(
            "res/raw de main est livré par la version Play : n'y mettre qu'un morceau dont la " +
                "diffusion publique est établie (PUBLICATION_PLAY_STORE.md § 3.2), sinon dans src/musique_hors_play",
            autorises,
            audio(rawPlay).map { it.nameWithoutExtension }.sorted(),
        )
        assertEquals(autorises, declaresDans(codePlay).map { it.split("|")[0] }.sorted())
        assertEquals(
            "les morceaux de src/musique_hors_play sont déclarés dans sa propre liste",
            audio(rawHorsPlay).map { it.nameWithoutExtension }.sorted(),
            declaresDans(codeHorsPlay).map { it.split("|")[0] }.sorted(),
        )
    }

    @Test
    fun `la construction Play remplace la liste hors Play par une liste vide`() {
        val vide = File("src/musique_play/java/com/myhitbodedut/MusiqueHorsPlay.kt").readText()
        assertTrue(vide.contains("object MusiqueHorsPlay"))
        assertTrue("aucun morceau ne doit y être déclaré", declaresDans(vide).isEmpty())
        assertTrue(File("src/musique_play/res").exists().not())
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("if (play) \"src/musique_play\" else \"src/musique_hors_play\""))
        assertTrue(gradle.contains("if (!play) res.srcDir"))
    }

    private fun empreinte(f: File): String =
        MessageDigest.getInstance("SHA-256").digest(f.readBytes()).joinToString("") {
            "%02x".format(it)
        }
}
