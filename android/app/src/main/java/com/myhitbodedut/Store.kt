package com.myhitbodedut

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Une case de la bande hebdomadaire. */
data class WeekDay(
    val date: LocalDate,
    val done: Boolean,
    val exempt: Boolean,
    val shabbat: Boolean,
    val future: Boolean
)

/**
 * Une journée de pratique : durée effective, note laissée après la séance,
 * et les sujets des séances de ce jour-là.
 *
 * Les sujets sont une liste et non une valeur : on peut faire deux séances
 * dans la journée et parler d'autre chose la seconde fois. Elle est vide
 * pour toute journée d'avant cette version, et pour toute séance dont on
 * n'a pas voulu dire le sujet — il est facultatif.
 */
data class DayRecord(
    val date: String,
    val minutes: Int,
    val note: String,
    val themes: List<String> = emptyList(),
    /**
     * Une note laissée un jour sans hitbodedout. Elle est gardée, mais ne
     * valide pas la journée : sans cela, enregistrer une note, même vide,
     * suffisait à faire monter la série (revue du 29/09).
     */
    val noteSeule: Boolean = false
) {
    /** La journée compte : une hitbodedout y a eu lieu ou a été déclarée. */
    val faite: Boolean get() = !noteSeule
}

/** Une hitbodedout close : ce qui s'inscrit, et le jour où elle a commencé. */
data class SeanceClose(val minutes: Int, val date: String)

/**
 * Toute la persistance de l'application, dans les préférences locales.
 * L'application n'envoie rien de ce qu'elle garde ici. Le fichier des réglages peut
 * toutefois partir dans la sauvegarde Android du compte Google (backup_rules.xml) ; le
 * journal n'en sort que par l'export ou le transfert d'appareil. Seule l'édition complète
 * déclare Internet, pour les services de vol (13/11, TWEBCONF-07).
 */
object Store {

    private const val PREFS = "myhitbodedut"

    /**
     * Journal, notes et prénom vivent dans un fichier séparé, exclu de la sauvegarde
     * automatique d'Android. La sauvegarde raisonne par fichier et non par
     * clé : garder les réglages tout en écartant le journal impose la
     * séparation. L'export JSON manuel reste la voie pour les emporter.
     */
    private const val PREFS_JOURNAL = "myhitbodedut-journal"

    private const val KEY_DAYS = "days"
    /** Copie d'un journal illisible, gardée pour qu'il ne soit pas écrasé en silence. */
    private const val KEY_DAYS_CORROMPU = "days_corrompu"

    /** Au-delà, une note n'est plus une note ; et chaque écriture recopie tout le journal. */
    const val NOTE_MAX = 4000
    private const val KEY_LEGACY_DONE = "done_dates"
    private const val KEY_APPS = "blocked_apps"
    private const val KEY_START = "window_start"
    private const val KEY_END = "window_end"
    private const val KEY_SNOOZE = "snooze_minutes"
    private const val KEY_SNOOZED_UNTIL = "snoozed_until"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_TARGET = "target_minutes"
    private const val KEY_DAILY_GOAL = "daily_goal_minutes"
    private const val KEY_ANNEAUX_FETES = "anneaux_fetes"
    private const val KEY_PALIERS_VUS = "paliers_vus"
    private const val KEY_PALIERS_NOTIFIES = "paliers_notifies"
    private const val KEY_TROPHEES_VUS = "trophees_vus"
    private const val KEY_TROPHEES_NOTIFIES = "trophees_notifies"
    private const val KEY_HILLOULOT = "hilloulot_affichees"
    private const val KEY_HALAKHA = "halakha_affichee"
    private const val KEY_SOURCE_HALAKHA = "halakha_source"
    private const val KEY_LEVANA = "levana_affichee"
    private const val KEY_LEVANA_USAGE = "levana_usage"
    private const val KEY_OUVERTURE = "ecran_ouverture"
    private const val KEY_SIDDUR_NUSAH = "siddur_nusah"
    private const val KEY_TAHANOUN_TICHRI_SFARD = "sans_tahanoun_fin_tichri_sfard"
    private const val KEY_SANS_TAHANOUN_JOUR = "sans_tahanoun_jour"
    private const val KEY_CALENDRIER_CIVIL = "calendrier_civil"
    private const val KEY_LECTURE_ECHELLE = "lecture_echelle"
    private const val KEY_LECTURE_SOMBRE = "lecture_sombre"
    private const val KEY_LECTURE_POLICE = "lecture_police"
    private const val KEY_LECTURE_DEFILEMENT_VITESSE = "lecture_defilement_vitesse"
    /** Les langues d'un texte à lire (04/11) : « he », « fr », « en », « he+fr », « he+en », « fr+en ». */
    private const val KEY_LECTURE_LANGUES = "lecture_langues"
    private const val KEY_LECTURE_MASQUEE = "lecture_masquee"
    private const val KEY_LECTURE_BARRE_BORD = "lecture_barre_bord"
    private const val KEY_LECTURE_BARRE_PLACE = "lecture_barre_place"
    private const val KEY_LECTURE_ECRAN_ALLUME = "lecture_ecran_allume"
    private const val KEY_PAUSE_SHABBAT = "pause_shabbat"
    private const val KEY_IN_ISRAEL = "in_israel"
    private const val KEY_IN_ISRAEL_MANUEL = "in_israel_manuel"
    private const val KEY_REGION_PROPOSEE = "region_proposee"
    private const val KEY_LIEU_NOM = "lieu_nom"
    private const val KEY_LIEU_LAT = "lieu_latitude"
    private const val KEY_LIEU_LON = "lieu_longitude"
    private const val KEY_LIEU_ALT = "lieu_altitude"
    private const val KEY_LIEU_FUSEAU = "lieu_fuseau"
    private const val KEY_LIEU_VILLE = "lieu_ville"
    private const val KEY_LIEU_T = "lieu_t"
    private const val KEY_FAIT_A = "seance_faite_a"
    private const val KEY_VOL_NUMERO = "vol_numero"
    private const val KEY_VOL_DEPART = "vol_depart"
    private const val KEY_VOL_ARRIVEE = "vol_arrivee"
    private const val KEY_VOL_DECOLLAGE = "vol_decollage"
    private const val KEY_VOL_ATTERRISSAGE = "vol_atterrissage"
    private const val KEY_VOL_RELEVE_LAT = "vol_releve_latitude"
    private const val KEY_VOL_RELEVE_LON = "vol_releve_longitude"
    private const val KEY_VOL_RELEVE_T = "vol_releve_instant"
    private const val KEY_VOL_RELEVE_SOURCE = "vol_releve_source"
    private const val KEY_VOL_INDICATIF = "vol_indicatif"
    private const val KEY_VOL_RAPPELS = "vol_rappels"
    private const val KEY_VOL_ARRIVEE_ESTIMEE = "vol_arrivee_estimee"
    private const val KEY_VOL_RAPPELS_ACTIFS = "vol_rappels_actifs"
    private const val KEY_VOL_RAPPEL_VU = "vol_rappel_vu"
    private const val KEY_SUIVI_DIRECT = "vol_suivi_direct"
    private const val KEY_METEO = "ciel_meteo"
    private const val KEY_METEO_RELEVE = "ciel_meteo_releve"
    private const val KEY_BOUSSOLE_ROSE = "boussole_rose"
    private const val KEY_POSITION_PROPOSEE = "position_proposee"
    private const val KEY_BOUSSOLE_CARTE = "boussole_carte"
    private const val KEY_ALLUMAGE = "allumage_minutes"
    private const val KEY_PAUSED_DATES = "paused_dates"
    private const val KEY_REMINDER_ON = "reminder_on"
    private const val KEY_REMINDER_MIN = "reminder_minutes"
    private const val KEY_REMINDER_TIMES = "reminder_times"
    private const val KEY_REMINDER_SNOOZE = "reminder_snoozed_until"
    private const val KEY_SESSION_END = "session_ends_at"
    private const val KEY_SESSION_TARGET = "session_target"
    private const val KEY_SESSION_START = "session_started_at"
    private const val KEY_SESSION_THEME = "session_theme"
    private const val KEY_SESSION_START_MONO = "session_started_mono"
    private const val KEY_SESSION_BOOT = "session_boot"
    private const val KEY_SESSION_PAS = "session_pas"
    private const val KEY_SESSION_SUITE = "session_suite_etat"
    private const val KEY_PROPOSER_SUITE = "proposer_suite"
    private const val KEY_HIDE_COUNTDOWN = "hide_countdown"
    private const val KEY_JOURNAL_VERROU = "journal_verrou"
    private const val KEY_GUIDED = "guided_hitbodedut"
    private const val KEY_ONBOARDED = "onboarded_version"
    /** Le booléen de la v1.96, retiré au premier passage. */
    private const val KEY_ONBOARDED_ANCIEN = "onboarded"
    private const val KEY_NAME = "first_name"
    private const val KEY_ADRESSE = "adresse"
    private const val KEY_CELEBRATION = "celebration_minutes"
    private const val KEY_CELEBRATION_DATE = "celebration_date"
    private const val KEY_MODE = "apparence_mode"
    private const val KEY_FOND = "apparence_fond"
    private const val KEY_FOND_PHOTO = "apparence_fond_photo"
    private const val KEY_ACCENT = "apparence_accent"
    /** La version de l'application (17/11) : Classique, Sérénité, Bento ou Pile. Absente tant qu'on n'a pas choisi. */
    private const val KEY_VERSION_APP = "version_app"
    private const val KEY_LANGUE_APP = "langue_app"
    private const val KEY_LANGUE_REPLI = "langue_repli"
    private const val KEY_MUSIC_ON = "music_enabled"
    private const val KEY_MUSIC_TRACK = "music_track"
    private const val KEY_MUSIC_VOLUME = "music_volume"
    private const val KEY_MUSIC_SHUFFLE = "music_shuffle"
    private const val KEY_MUSIC_NOW = "music_now"
    private const val KEY_MUSIC_USER = "music_user_tracks"
    private const val KEY_TIKKUN_DAY = "tikkun_day"
    private const val KEY_TIKKUN_DONE = "tikkun_done"
    /** Les jours où le Tikoun a été dit en entier (04/11), « 2026-11-04,… » : pour ses trophées. */
    private const val KEY_TIKKUN_JOURNAL = "tikkun_journal"

    /** Le jour du Tikoun bascule à 4 h, pas à minuit : commencé à 23 h 45, il se finit après minuit (bug du 02/11). */
    fun jourTikkun(maintenant: java.time.LocalDateTime = java.time.LocalDateTime.now()): String =
        maintenant.minusHours(4).toLocalDate().format(FORMAT)
    private const val KEY_CHIZUK_BAG = "chizuk_bag_"
    private const val KEY_CHIZUK_LAST = "chizuk_last_"
    private const val KEY_MUSIC_NAMES = "music_names"

    const val DEFAULT_START = 6 * 60
    const val DEFAULT_END = 11 * 60
    const val DEFAULT_SNOOZE = 15
    // 15 minutes : c'est ce que le conseil n° 2 recommande pour commencer.
    // Une heure par défaut accueillait un débutant avec une marche trop
    // haute (revue du 29/09). Un choix déjà fait est conservé.
    const val DEFAULT_TARGET = 15
    const val DEFAULT_REMINDER = 7 * 60
    const val DEFAULT_VOLUME = 60

    private val FORMAT: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun journalPrefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_JOURNAL, Context.MODE_PRIVATE)

    /**
     * Réinitialiser l'application (12/10) : tout ce qu'elle garde sur le
     * téléphone, réglages et journal, est effacé ; l'écran d'accueil
     * repart de la présentation.
     */
    fun reinitialiser(context: Context) {
        prefs(context).edit().clear().commit()
        journalPrefs(context).edit().clear().commit()
    }

    fun today(): String = LocalDate.now().format(FORMAT)

    fun parse(date: String): LocalDate = LocalDate.parse(date, FORMAT)

    // --- Journées -----------------------------------------------------------

    /*
     * La dernière lecture du journal, gardée tant que son texte ne change pas.
     * L'accueil appelait days() des dizaines de fois à chaque retour, et chaque
     * appel réanalysait tout l'historique : l'application ralentissait à mesure
     * qu'on s'en servait (check-up du 11/11). La clé est le texte lui-même, que
     * SharedPreferences rend tel quel tant que rien ne l'a réécrit. Un journal
     * illisible n'est jamais gardé : sa copie de secours doit toujours être faite.
     */
    @Volatile private var joursBrut: String? = null
    @Volatile private var joursAnciens: Set<String>? = null
    @Volatile private var joursLus: Map<String, DayRecord>? = null

    /** Lit la carte des journées, en reprenant l'ancien format s'il existe encore. */
    fun days(context: Context): Map<String, DayRecord> {
        // Fichier du journal d'abord, puis reprise de l'ancien emplacement.
        val raw = journalPrefs(context).getString(KEY_DAYS, null)
            ?: prefs(context).getString(KEY_DAYS, null)
        val anciens = prefs(context).getStringSet(KEY_LEGACY_DONE, emptySet()) ?: emptySet()
        val memoire = joursLus
        if (memoire != null && raw == joursBrut && anciens == joursAnciens) return memoire
        var lisible = true
        val lus = lireJours(context, raw, anciens) { lisible = false }
        if (lisible) {
            joursLus = null
            joursBrut = raw
            joursAnciens = HashSet(anciens)
            joursLus = lus
        }
        return lus
    }

    private fun lireJours(context: Context, raw: String?, legacy: Set<String>, illisible: () -> Unit): Map<String, DayRecord> {
        val result = linkedMapOf<String, DayRecord>()
        if (raw != null) {
            runCatching {
                val root = JSONObject(raw)
                for (date in root.keys()) {
                    val entry = root.optJSONObject(date) ?: continue
                    // Une clé mal formée (fichier importé par une version
                    // d'avant la vérification) ne doit pas faire tomber le
                    // journal : elle est ignorée.
                    if (dateValide(date) == null) continue
                    result[date] = DayRecord(
                        date = date,
                        minutes = entry.optInt("minutes", 0),
                        note = entry.optString("note", ""),
                        themes = readThemes(entry),
                        noteSeule = entry.optBoolean("note_seule", false)
                    )
                }
            }.onFailure {
                illisible()
                // Illisible : on en garde une copie avant que la prochaine
                // écriture ne le remplace par la seule journée du jour.
                val p = journalPrefs(context)
                if (!p.contains(KEY_DAYS_CORROMPU)) p.edit().putString(KEY_DAYS_CORROMPU, raw).apply()
            }
        }
        // Reprise des jours validés par les versions précédentes.
        legacy.forEach { date ->
            if (!result.containsKey(date)) result[date] = DayRecord(date, 0, "")
        }
        // Partagée entre les appels : personne ne doit pouvoir la modifier.
        return java.util.Collections.unmodifiableMap(result)
    }

    private fun writeDays(context: Context, days: Map<String, DayRecord>) {
        val root = JSONObject()
        days.values.forEach { record ->
            root.put(record.date, toJson(record))
        }
        journalPrefs(context).edit().putString(KEY_DAYS, root.toString()).apply()
        // L'ancien emplacement, dans le fichier des réglages, est vidé.
        prefs(context).edit().remove(KEY_DAYS).remove(KEY_LEGACY_DONE).apply()
    }

    /** Les sujets d'une journée, absents des journaux d'avant cette version. */
    private fun readThemes(entry: JSONObject): List<String> {
        val array = entry.optJSONArray("themes") ?: return emptyList()
        // Bornés comme le web (revue du 15/11) : 20 sujets de 40 caractères au plus.
        return (0 until array.length()).mapNotNull { array.optString(it).ifBlank { null }?.takeIf { s -> s.length <= 40 } }.take(20)
    }

    private fun toJson(record: DayRecord): JSONObject {
        val entry = JSONObject().put("minutes", record.minutes).put("note", record.note)
        // Une clé absente vaut mieux qu'un tableau vide : le journal des
        // journées sans sujet reste exactement ce qu'il était.
        if (record.themes.isNotEmpty()) {
            entry.put("themes", org.json.JSONArray(record.themes))
        }
        if (record.noteSeule) entry.put("note_seule", true)
        return entry
    }

    /**
     * La date si la clé est une vraie date ISO (2026-09-29), sinon null. Ni avant 2000 ni après
     * 2100, comme le web (revue du 15/11) : « 0000-01-01 » importé faisait planter l'accueil à chaque
     * lancement (JewishCalendar refuse l'ère avant J.-C.), et « -999999999-01-01 » le bloquait.
     */
    fun dateValide(cle: String): LocalDate? =
        runCatching { LocalDate.parse(cle, FORMAT) }.getOrNull()
            ?.takeIf { it.format(FORMAT) == cle && it.year in 2000..2100 }

    /** Le jour civil d'un instant, dans le fuseau du téléphone. */
    fun dateOf(millis: Long): String =
        java.time.Instant.ofEpochMilli(millis).atZone(java.time.ZoneId.systemDefault())
            .toLocalDate().format(FORMAT)

    /** Les journées qui comptent : faites ou déclarées, pas les notes seules. */
    fun joursFaits(context: Context): Set<String> =
        days(context).values.filter { it.faite }.map { it.date }.toSet()

    fun record(context: Context, date: String = today()): DayRecord? = days(context)[date]

    fun isDone(context: Context, date: String = today()): Boolean =
        days(context)[date]?.faite == true

    /**
     * Valide la journée. Les minutes s'ajoutent si plusieurs séances ont lieu.
     *
     * [date] est le jour où la hitbodedout a commencé : celle de 23 h 40 qui
     * finit à 0 h 20 compte pour la veille, sinon la veille restait vide et
     * la série cassait (revue du 29/09).
     */
    fun addSession(
        context: Context,
        minutes: Int,
        note: String? = null,
        theme: Theme? = null,
        date: String = today()
    ) {
        val all = days(context).toMutableMap()
        val existing = all[date]
        all[date] = DayRecord(
            date = date,
            minutes = (existing?.minutes ?: 0) + minutes.coerceAtLeast(0),
            note = note ?: existing?.note ?: "",
            // Le sujet s'ajoute à ceux du jour ; sans sujet, rien n'est ajouté.
            themes = (existing?.themes ?: emptyList()) + listOfNotNull(theme?.cle),
            noteSeule = false
        )
        writeDays(context, all)
        // L'instant que la séance couvre, pour la fenêtre de nuit (fenetreFaite) : maintenant pour
        // aujourd'hui ; un jour passé (séance commencée avant minuit, ajout après coup) au plus tard
        // à sa dernière minute, pour ne pas couvrir le soir qui vient.
        val maintenant = System.currentTimeMillis()
        val credit = if (date == today()) maintenant else minOf(maintenant,
            parse(date).atTime(23, 59, 59).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli())
        val p = prefs(context)
        if (credit > p.getLong(KEY_FAIT_A, 0L)) p.edit().putLong(KEY_FAIT_A, credit).apply()
        clearSnooze(context)
        // La journée est faite : le rappel « Il est temps… » ne reste pas dans le volet jusqu'au lendemain (02/11).
        // Même à 0 minute (« Je l'ai déjà faite », séance sans durée) : le jour est fait (FBARRIERE-11).
        runCatching { androidx.core.app.NotificationManagerCompat.from(context).cancel(Notifications.ID_REMINDER) }
    }

    /** La note d'un jour. Sur un jour sans hitbodedout, elle ne le valide pas. */
    fun setNote(context: Context, date: String, note: String) {
        val all = days(context).toMutableMap()
        val existing = all[date]
        // Une humeur ou une gratitude gardée pour ce jour lui garde sa ligne : sans elle, le journal ne
        // la montrerait plus et rien ne permettrait de la modifier (FDONNEES-14 ; même règle que le site).
        val garde = !JournalPlus.lire(context, date).vide
        when {
            existing?.noteSeule == true && note.isBlank() && garde -> all[date] = existing.copy(note = "")
            // Une note seule qu'on efface : la ligne n'a plus de raison d'être.
            existing?.noteSeule == true && note.isBlank() -> all.remove(date)
            existing != null -> all[date] = existing.copy(note = note.take(NOTE_MAX))
            note.isNotBlank() || garde -> all[date] = DayRecord(date, 0, note.take(NOTE_MAX), emptyList(), noteSeule = true)
            else -> return
        }
        writeDays(context, all)
    }

    /**
     * Ce que devient un jour quand on corrige sa durée (FDONNEES-04) : [minutes] remplace les
     * minutes inscrites ; 0 retire la journée (sa note, si elle en a une, reste, sans valider
     * le jour). Null : rien à garder, la ligne disparaît. [garde] : une humeur ou une gratitude
     * de ce jour lui garde sa ligne, sans valider le jour (même règle que setNote, FDONNEES-14).
     */
    fun jourCorrige(existant: DayRecord?, date: String, minutes: Int, garde: Boolean = false): DayRecord? {
        if (existant == null) return null
        if (minutes > 0) return existant.copy(minutes = minutes.coerceAtMost(24 * 60), noteSeule = false)
        return if (existant.note.isBlank() && !garde) null else DayRecord(date, 0, existant.note, emptyList(), noteSeule = true)
    }

    /** Remplace la durée d'un jour (0 : retire la journée). Sans effet sur un jour sans durée. */
    fun corrigerJour(context: Context, date: String, minutes: Int) {
        val all = days(context).toMutableMap()
        val existant = all[date]?.takeIf { it.faite } ?: return
        val nouveau = jourCorrige(existant, date, minutes, garde = !JournalPlus.lire(context, date).vide)
        if (nouveau == null) all.remove(date) else all[date] = nouveau
        writeDays(context, all)
        // Aujourd'hui retiré : l'instant de la dernière séance ne doit plus honorer la barrière.
        if (minutes <= 0 && date == today()) prefs(context).edit().remove(KEY_FAIT_A).apply()
    }

    fun unmarkToday(context: Context) {
        val all = days(context).toMutableMap()
        all.remove(today())
        writeDays(context, all)
        prefs(context).edit().remove(KEY_FAIT_A).apply()
    }

    /**
     * La fenêtre de « Je suis avec Hachem » est-elle déjà honorée (02/11) ? Une fenêtre qui
     * passe minuit (21:00–02:00) appartient au soir où elle commence : à 0 h 30, c'est encore
     * la nuit de la veille, et la séance de 21 h 30 la couvre. Avant, la barrière regardait le
     * seul jour civil et se réarmait à minuit, séance faite. Compte une séance close après la
     * fin de la fenêtre précédente (le même jour à [end]) : celle de 0 h 30 sert la nuit d'avant,
     * pas le soir qui suit ; celle de 10 h sert le soir. Sans heure connue (journal d'avant
     * cette version), le jour de la fenêtre fait foi. Fenêtre dans la journée : inchangé.
     */
    fun fenetreFaite(
        start: Int,
        end: Int,
        maintenant: java.time.LocalDateTime,
        faitA: java.time.LocalDateTime?,
        faitLe: (LocalDate) -> Boolean,
    ): Boolean {
        if (start <= end) return faitLe(maintenant.toLocalDate())
        val minutes = maintenant.hour * 60 + maintenant.minute
        val jour = if (minutes < end) maintenant.toLocalDate().minusDays(1) else maintenant.toLocalDate()
        if (faitA == null) return faitLe(jour)
        return !faitA.isBefore(jour.atTime(end / 60, end % 60))
    }

    fun fenetreFaite(context: Context): Boolean {
        val t = prefs(context).getLong(KEY_FAIT_A, 0L)
        val faitA = if (t > 0) java.time.LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(t), java.time.ZoneId.systemDefault()) else null
        return fenetreFaite(windowStart(context), windowEnd(context), java.time.LocalDateTime.now(), faitA) {
            isDone(context, it.format(FORMAT))
        }
    }

    fun totalMinutes(context: Context): Int = days(context).values.sumOf { it.minutes }

    /** Au moins une journée faite, un jour : il y a une série à perdre. */
    fun aDejaPratique(context: Context): Boolean = days(context).values.any { it.faite }

    // --- Jours sans obligation ---------------------------------------------

    /** Shabbat et Yom Tov : un seul réglage, la clé d'origine est conservée. */
    fun shabbatMode(context: Context): Boolean = prefs(context).getBoolean(KEY_PAUSE_SHABBAT, true)

    fun setShabbatMode(context: Context, value: Boolean) {
        val ancienne = shabbatMode(context)
        prefs(context).edit().putBoolean(KEY_PAUSE_SHABBAT, value)
            .putString(KEY_HISTO_SHABBAT, datee(context, KEY_HISTO_SHABBAT, ancienne, value)).apply()
    }

    /** Historique daté d'un réglage qui pèse sur le passé (FDONNEES-05) : voir [HistoriqueReglage]. */
    private const val KEY_HISTO_SHABBAT = "pause_shabbat_histoire"
    private const val KEY_HISTO_ISRAEL = "in_israel_histoire"

    private fun histoire(context: Context, cle: String): List<HistoriqueReglage.Entree> =
        HistoriqueReglage.decoder(prefs(context).getString(cle, null))

    private fun datee(context: Context, cle: String, ancienne: Boolean, nouvelle: Boolean): String =
        HistoriqueReglage.encoder(HistoriqueReglage.apresChangement(histoire(context, cle), LocalDate.now(), ancienne, nouvelle))

    /**
     * Israël ou diaspora : le statut pour le deuxième jour de fête, qui suit la
     * résidence et non l'endroit où l'on est (audit du 16/11, Choul'han Aroukh
     * 496:3). Le premier accès fige la valeur déduite du fuseau (revue du
     * 01/10), le premier lieu la remplace ; ensuite, seuls les réglages ou la
     * réponse à la question d'un lieu de l'autre région ([regionProposee]) la
     * changent (ZMANIM.md).
     */
    fun inIsrael(context: Context): Boolean {
        val p = prefs(context)
        if (!p.contains(KEY_IN_ISRAEL)) {
            p.edit().putBoolean(KEY_IN_ISRAEL, Holidays.defaultInIsrael(java.util.TimeZone.getDefault().id)).apply()
        }
        return p.getBoolean(KEY_IN_ISRAEL, false)
    }

    /**
     * La région a été choisie à la main dans les réglages (audit du 12/11,
     * FCALENDRIER-06) : une reprise de la position du téléphone ne la réécrit
     * plus (TerritoireIsrael.regionPourPosition). Choisir un lieu (une ville,
     * « Ma position ») efface ce drapeau et redéduit la région.
     */
    fun inIsraelManuel(context: Context): Boolean = prefs(context).getBoolean(KEY_IN_ISRAEL_MANUEL, false)

    /** [manuel] : choisie à la main dans les réglages, et non déduite du lieu. */
    fun setInIsrael(context: Context, value: Boolean, manuel: Boolean = false) {
        val ancienne = inIsrael(context)
        prefs(context).edit().putBoolean(KEY_IN_ISRAEL, value).putBoolean(KEY_IN_ISRAEL_MANUEL, manuel)
            .putString(KEY_HISTO_ISRAEL, datee(context, KEY_HISTO_ISRAEL, ancienne, value)).apply()
        // Un statut choisi répond à la question en attente (audit du 16/11).
        if (manuel) setRegionProposee(context, null)
    }

    /**
     * Le lieu des zmanim (10/10) : une ville de la liste ou la position du
     * téléphone ; null tant que rien n'est choisi. Il reste sur l'appareil,
     * comme tout le reste. Les nombres sont gardés en texte :
     * SharedPreferences n'a pas de type décimal double.
     */
    fun lieuZmanim(context: Context): Zmanim.Lieu? {
        val p = prefs(context)
        val lat = p.getString(KEY_LIEU_LAT, null)?.toDoubleOrNull() ?: return null
        val lon = p.getString(KEY_LIEU_LON, null)?.toDoubleOrNull() ?: return null
        val fuseau = p.getString(KEY_LIEU_FUSEAU, null) ?: return null
        // Un identifiant de fuseau que ce téléphone ne connaît pas (sauvegarde reprise sur un appareil
        // plus ancien, « Europe/Kyiv » avant Android 10) est ramené à un fuseau qu'il connaît : tout
        // ce qui lit le lieu reçoit un identifiant utilisable (Zmanim.fuseau, relecture du 23/11).
        return Zmanim.Lieu(p.getString(KEY_LIEU_NOM, "").orEmpty(), lat, lon,
            p.getString(KEY_LIEU_ALT, null)?.toDoubleOrNull() ?: 0.0, Zmanim.fuseau(fuseau).id)
    }

    /** Quand le lieu a été enregistré (millisecondes), 0 s'il date d'avant le 02/11. */
    fun lieuDepuis(context: Context): Long = prefs(context).getLong(KEY_LIEU_T, 0L)

    /**
     * La position du téléphone prise dans un autre fuseau que celui du téléphone aujourd'hui
     * (02/11) : on a voyagé depuis, et ses horaires sont ceux de l'endroit quitté. Une ville
     * choisie n'est jamais périmée : elle est voulue, ailleurs ou non.
     */
    fun lieuPerime(context: Context, fuseauTelephone: String = java.util.TimeZone.getDefault().id): Boolean {
        val lieu = lieuZmanim(context) ?: return false
        return lieuVille(context) == -1L && lieu.fuseau != fuseauTelephone
    }

    /**
     * Le lieu des alertes programmées (Chabbat, Levana) : celui des zmanim, sauf une position
     * périmée par un voyage — mieux vaut pas d'alerte, ou celle de 20 h, qu'un « Chabbat dans
     * 3 h » à l'heure de l'endroit quitté (six heures trop tôt à New York en venant de Paris).
     * La position est reprise au changement de fuseau quand Android la donne, sinon à
     * l'ouverture suivante de l'application, et les alertes reprogrammées.
     */
    fun lieuAlertes(context: Context): Zmanim.Lieu? = if (lieuPerime(context)) null else lieuZmanim(context)

    /** La ville choisie dans la liste (identifiant GeoNames), ou -1 pour la position du téléphone. */
    fun lieuVille(context: Context): Long = prefs(context).getLong(KEY_LIEU_VILLE, -1L)

    /**
     * Pourim le 15 Adar (CalendrierJuif.jour), d'après le lieu des zmanim, sans
     * réglage (demande du 13/10) : la ville de Jérusalem, ou une position dans
     * Jérusalem (CalendrierJuif.aJerusalem).
     */
    fun mukafChoma(context: Context): Boolean =
        lieuVille(context) == CalendrierJuif.JERUSALEM_GEONAMES ||
            (lieuVille(context) == -1L && lieuZmanim(context)?.let { CalendrierJuif.aJerusalem(it.latitude, it.longitude) } == true)

    /**
     * Le lieu des zmanim. La région qu'il indique ([impliquee] : une ville le
     * dit, une position se lit sur le contour du territoire) ne règle le statut
     * Israël ou diaspora que pour le tout premier lieu ; ensuite, si elle
     * diffère, elle devient une question (audit du 16/11, TerritoireIsrael.decisionRegion).
     */
    fun setLieuZmanim(
        context: Context, lieu: Zmanim.Lieu, ville: Ville?,
        impliquee: Boolean = ville?.enIsrael ?: TerritoireIsrael.contient(lieu.latitude, lieu.longitude),
    ) {
        // Audit du 16/11 : le statut pour le Yom tov chéni suit la résidence, pas le lieu
        // (TerritoireIsrael.decisionRegion) ; un lieu de l'autre région pose la question.
        val decision = TerritoireIsrael.decisionRegion(impliquee, inIsrael(context), lieuZmanim(context) == null, inIsraelManuel(context))
        prefs(context).edit()
            .putString(KEY_LIEU_NOM, lieu.nom)
            .putString(KEY_LIEU_LAT, lieu.latitude.toString())
            .putString(KEY_LIEU_LON, lieu.longitude.toString())
            .putString(KEY_LIEU_ALT, lieu.altitude.toString())
            .putString(KEY_LIEU_FUSEAU, lieu.fuseau)
            .putLong(KEY_LIEU_VILLE, ville?.id ?: -1L)
            .putLong(KEY_LIEU_T, System.currentTimeMillis())
            .apply()
        decision.region?.let { setInIsrael(context, it) }
        setRegionProposee(context, decision.proposition)
    }

    /**
     * La position du téléphone comme lieu des zmanim : Israël ou diaspora se lit sur le
     * territoire (TerritoireIsrael, 16/10), et ne fait que poser la question (audit du 16/11),
     * que la position soit choisie dans la liste ([choisie]) ou seulement reprise.
     */
    @Suppress("UNUSED_PARAMETER")
    fun setLieuPosition(context: Context, lieu: Zmanim.Lieu, choisie: Boolean) {
        setLieuZmanim(context, lieu, null)
    }

    /**
     * Le statut que le lieu suggère quand il diffère du statut enregistré (audit du 16/11) :
     * true, Israël ; false, diaspora ; null, aucune question en attente.
     */
    fun regionProposee(context: Context): Boolean? = when (prefs(context).getString(KEY_REGION_PROPOSEE, null)) {
        "israel" -> true
        "diaspora" -> false
        else -> null
    }

    /**
     * Le statut Israël ou diaspora est-il confirmé (26/11, Q7) ? Choisi à la main (réglages, question d'un
     * lieu, question du siddour), ou réglé par un lieu sans question en attente. Déduit du seul fuseau, ou
     * contredit par le lieu : non, et le siddour le demande quand un texte en dépend.
     */
    fun regionConfirmee(context: Context): Boolean =
        inIsraelManuel(context) || (lieuZmanim(context) != null && regionProposee(context) == null)

    fun setRegionProposee(context: Context, valeur: Boolean?) {
        prefs(context).edit().apply {
            if (valeur == null) remove(KEY_REGION_PROPOSEE) else putString(KEY_REGION_PROPOSEE, if (valeur) "israel" else "diaspora")
        }.apply()
    }

    /**
     * Le vol des zmanim en vol (28/10) : numéro, codes IATA, instants prévus en
     * millisecondes UTC, et le dernier relevé GPS pris en vol. Il reste sur
     * l'appareil, comme tout le reste ; null tant qu'aucun vol complet n'a été
     * calculé.
     */
    fun vol(context: Context, aeroports: List<Vol.Aeroport>): Vol.Plan? {
        val p = prefs(context)
        val depart = p.getString(KEY_VOL_DEPART, null)?.let { Aeroports.parIata(aeroports, it) } ?: return null
        val arrivee = p.getString(KEY_VOL_ARRIVEE, null)?.let { Aeroports.parIata(aeroports, it) } ?: return null
        val decollage = p.getLong(KEY_VOL_DECOLLAGE, -1L).takeIf { it >= 0 } ?: return null
        val atterrissage = p.getLong(KEY_VOL_ATTERRISSAGE, -1L).takeIf { it >= 0 } ?: return null
        val releve = run {
            val lat = p.getString(KEY_VOL_RELEVE_LAT, null)?.toDoubleOrNull() ?: return@run null
            val lon = p.getString(KEY_VOL_RELEVE_LON, null)?.toDoubleOrNull() ?: return@run null
            val t = p.getLong(KEY_VOL_RELEVE_T, -1L).takeIf { it >= 0 } ?: return@run null
            Vol.Point(java.time.Instant.ofEpochMilli(t), lat, lon)
        }
        return Vol.Plan(p.getString(KEY_VOL_NUMERO, "").orEmpty(), depart, arrivee,
            java.time.Instant.ofEpochMilli(decollage), java.time.Instant.ofEpochMilli(atterrissage), releve,
            if (p.getString(KEY_VOL_RELEVE_SOURCE, null) == Vol.SourceReleve.DIRECT.name) Vol.SourceReleve.DIRECT else Vol.SourceReleve.GPS)
    }

    /** Le numéro et les codes du dernier vol, pour l'accès depuis l'onglet Zmanim, sans lire les aéroports. */
    fun volResume(context: Context): Triple<String, String, String>? {
        val p = prefs(context)
        val depart = p.getString(KEY_VOL_DEPART, null) ?: return null
        val arrivee = p.getString(KEY_VOL_ARRIVEE, null) ?: return null
        return Triple(p.getString(KEY_VOL_NUMERO, "").orEmpty(), depart, arrivee)
    }

    fun setVol(context: Context, plan: Vol.Plan?) {
        val e = prefs(context).edit()
        val releve = listOf(KEY_VOL_RELEVE_LAT, KEY_VOL_RELEVE_LON, KEY_VOL_RELEVE_T, KEY_VOL_RELEVE_SOURCE)
        if (plan == null) {
            (listOf(KEY_VOL_NUMERO, KEY_VOL_DEPART, KEY_VOL_ARRIVEE, KEY_VOL_DECOLLAGE, KEY_VOL_ATTERRISSAGE, KEY_VOL_RAPPELS, KEY_VOL_ARRIVEE_ESTIMEE) + releve).forEach { e.remove(it) }
        } else {
            e.putString(KEY_VOL_NUMERO, plan.numero)
                .putString(KEY_VOL_DEPART, plan.depart.iata)
                .putString(KEY_VOL_ARRIVEE, plan.arrivee.iata)
                .putLong(KEY_VOL_DECOLLAGE, plan.decollage.toEpochMilli())
                .putLong(KEY_VOL_ATTERRISSAGE, plan.atterrissage.toEpochMilli())
            // Le relevé GPS appartient à ce vol : un vol saisi à nouveau l'efface.
            val r = plan.releve
            if (r == null) releve.forEach { e.remove(it) }
            else e.putString(KEY_VOL_RELEVE_LAT, r.latitude.toString()).putString(KEY_VOL_RELEVE_LON, r.longitude.toString())
                .putLong(KEY_VOL_RELEVE_T, r.instant.toEpochMilli()).putString(KEY_VOL_RELEVE_SOURCE, plan.sourceReleve.name)
        }
        e.apply()
    }

    /** L'arrivée du vol enregistré est une estimation d'après la distance, pas l'heure du billet (FVOL-03). */
    fun volArriveeEstimee(context: Context): Boolean = prefs(context).getBoolean(KEY_VOL_ARRIVEE_ESTIMEE, false)

    fun setVolArriveeEstimee(context: Context, estimee: Boolean) {
        prefs(context).edit().putBoolean(KEY_VOL_ARRIVEE_ESTIMEE, estimee).apply()
    }

    /** Les rappels en vol (VolRappels, VolAlerte) : actifs par défaut, un interrupteur sur l'écran du vol. */
    fun volRappelsActifs(context: Context): Boolean = prefs(context).getBoolean(KEY_VOL_RAPPELS_ACTIFS, true)

    fun setVolRappelsActifs(context: Context, actifs: Boolean) {
        prefs(context).edit().putBoolean(KEY_VOL_RAPPELS_ACTIFS, actifs).apply()
    }

    /**
     * Les rappels du vol enregistré, une ligne par rappel (millisecondes) :
     * « TYPE|instant|prière|limite|omer|chema|chemaCle|chemaAutre ».
     *
     * Les trois derniers champs (la fin du Chema du rite, sa clé, celle de l'autre avis, audit du
     * 16/11) n'étaient pas écrits : la notification, qui relit les rappels d'ici, annonçait pour
     * fin du Chema l'heure du rappel lui-même, trente minutes trop tôt, toujours « selon le Gra »,
     * et « — » pour l'autre avis (relecture du 23/11). Les lignes à cinq champs d'un vol
     * enregistré avant se lisent encore.
     */
    fun volRappels(context: Context): List<VolRappels.Rappel> = volRappelsDe(prefs(context).getString(KEY_VOL_RAPPELS, "").orEmpty())

    fun volRappelsDe(texte: String): List<VolRappels.Rappel> =
        texte.lines().mapNotNull { ligne ->
            val c = ligne.split("|")
            if (c.size != 5 && c.size != 8) return@mapNotNull null
            val type = runCatching { VolRappels.Type.valueOf(c[0]) }.getOrNull() ?: return@mapNotNull null
            val t = c[1].toLongOrNull() ?: return@mapNotNull null
            fun instant(i: Int) = c.getOrNull(i)?.toLongOrNull()?.let(java.time.Instant::ofEpochMilli)
            VolRappels.Rappel(type, java.time.Instant.ofEpochMilli(t), c[2].ifEmpty { null }, instant(3), c[4].toIntOrNull() ?: 0,
                chema = instant(5), chemaCle = c.getOrNull(6)?.ifEmpty { null }, chemaAutre = instant(7))
        }

    fun volRappelsEnTexte(rappels: List<VolRappels.Rappel>): String = rappels.joinToString("\n") { r ->
        "${r.type.name}|${r.instant.toEpochMilli()}|${r.priere.orEmpty()}|${r.limite?.toEpochMilli() ?: ""}|${r.omer}" +
            "|${r.chema?.toEpochMilli() ?: ""}|${r.chemaCle.orEmpty()}|${r.chemaAutre?.toEpochMilli() ?: ""}"
    }

    fun setVolRappels(context: Context, rappels: List<VolRappels.Rappel>) {
        prefs(context).edit().putString(KEY_VOL_RAPPELS, volRappelsEnTexte(rappels)).apply()
    }

    /** L'instant du dernier rappel montré : un rappel n'est pas montré deux fois. */
    fun volRappelVu(context: Context): Long = prefs(context).getLong(KEY_VOL_RAPPEL_VU, 0L)

    fun setVolRappelVu(context: Context, instant: Long) {
        prefs(context).edit().putLong(KEY_VOL_RAPPEL_VU, instant).apply()
    }

    /** Le suivi de vol en direct (SuiviVol) : désactivé tant que l'utilisateur ne l'active pas. */
    /** L'affichage de la boussole (28/10) : le hassid (design C, par défaut) ou la rose des vents. */
    /** La position a-t-elle déjà été demandée d'office à l'ouverture des zmanim (01/12) ? Une seule fois. */
    fun positionProposee(context: Context): Boolean = prefs(context).getBoolean(KEY_POSITION_PROPOSEE, false)

    fun setPositionProposee(context: Context) {
        prefs(context).edit().putBoolean(KEY_POSITION_PROPOSEE, true).apply()
    }

    fun boussoleRose(context: Context): Boolean = prefs(context).getBoolean(KEY_BOUSSOLE_ROSE, false)

    fun setBoussoleRose(context: Context, rose: Boolean) {
        prefs(context).edit().putBoolean(KEY_BOUSSOLE_ROSE, rose).apply()
    }

    /**
     * La direction que suit la boussole (03/11) : la direction réelle, par le grand cercle (par
     * défaut, décision du 28/10), ou celle de la carte de Mercator (cap constant), au choix.
     */
    fun boussoleCarte(context: Context): Boolean = prefs(context).getBoolean(KEY_BOUSSOLE_CARTE, false)

    fun setBoussoleCarte(context: Context, carte: Boolean) {
        prefs(context).edit().putBoolean(KEY_BOUSSOLE_CARTE, carte).apply()
    }

    /**
     * La météo locale dans le ciel du Jour (18/12, Meteo) : éteinte par défaut. Éteinte, le dernier
     * relevé est oublié.
     */
    fun meteo(context: Context): Boolean = prefs(context).getBoolean(KEY_METEO, false)

    fun setMeteo(context: Context, actif: Boolean) {
        prefs(context).edit().putBoolean(KEY_METEO, actif).apply { if (!actif) remove(KEY_METEO_RELEVE) }.apply()
    }

    /** Le dernier relevé météo (Meteo.enTexte), qui reste sur le téléphone. */
    fun meteoReleve(context: Context): Meteo.Releve? = Meteo.deTexte(prefs(context).getString(KEY_METEO_RELEVE, null))

    fun setMeteoReleve(context: Context, r: Meteo.Releve) {
        prefs(context).edit().putString(KEY_METEO_RELEVE, Meteo.enTexte(r)).apply()
    }

    fun suiviDirect(context: Context): Boolean = prefs(context).getBoolean(KEY_SUIVI_DIRECT, false)

    fun setSuiviDirect(context: Context, actif: Boolean) {
        prefs(context).edit().putBoolean(KEY_SUIVI_DIRECT, actif).apply()
    }

    /** L'indicatif radio du vol (« ELY1 »), pour le suivi en direct. */
    fun volIndicatif(context: Context): String = prefs(context).getString(KEY_VOL_INDICATIF, "").orEmpty()

    fun setVolIndicatif(context: Context, indicatif: String) {
        prefs(context).edit().putString(KEY_VOL_INDICATIF, indicatif).apply()
    }

    /** Les minutes d'allumage avant la chki'a ; 18 par défaut (Zmanim.ALLUMAGES). */
    fun allumage(context: Context): Int =
        prefs(context).getInt(KEY_ALLUMAGE, Zmanim.ALLUMAGE_DEFAUT).takeIf { it in Zmanim.ALLUMAGES } ?: Zmanim.ALLUMAGE_DEFAUT

    fun setAllumage(context: Context, minutes: Int) {
        prefs(context).edit().putInt(KEY_ALLUMAGE, minutes).apply()
    }

    /**
     * Pas de Ta'hanoun du 22 Tichri à la fin du mois : toujours en Edot,
     * jamais en Ashkenaz, au choix en Sfard (10/10 ; faux par défaut).
     */
    fun sansTahanounFinTichri(context: Context): Boolean = when (siddurNusah(context).cle) {
        "edot" -> true
        "sefard" -> prefs(context).getBoolean(KEY_TAHANOUN_TICHRI_SFARD, false)
        else -> false
    }

    fun setSansTahanounFinTichriSfard(context: Context, sans: Boolean) {
        prefs(context).edit().putBoolean(KEY_TAHANOUN_TICHRI_SFARD, sans).apply()
    }

    /**
     * « Pas de Ta'hanoun aujourd'hui » (audit du 16/11 ; Choul'han Aroukh O.H. 131:4) : maison en deuil,
     * brit mila, 'hatan. Un réglage ponctuel : on garde le jour choisi, il ne vaut que pour ce jour-là.
     */
    fun sansTahanounLe(context: Context, date: LocalDate): Boolean =
        prefs(context).getString(KEY_SANS_TAHANOUN_JOUR, null) == date.toString()

    fun setSansTahanounLe(context: Context, date: LocalDate, sans: Boolean) {
        prefs(context).edit().apply { if (sans) putString(KEY_SANS_TAHANOUN_JOUR, date.toString()) else remove(KEY_SANS_TAHANOUN_JOUR) }.apply()
    }

    /**
     * Les conditions d'un jour, avec « Pas de Ta'hanoun aujourd'hui » si on l'a choisi pour ce jour-là, et le
     * réglage צדיק / צדקת (26/11, Q12) : seule la forme de l'homme ou de la femme se lit ; sans réglage, les deux.
     */
    fun conditionsDuJour(context: Context, jour: CalendrierJuif.Jour): Set<String> =
        SiddurJour.avecAdresse(SiddurJour.avecSansTahanoun(jour.conditions, sansTahanounLe(context, jour.date)), adresse(context)?.cle)

    /** Le calendrier s'ouvre sur le mois hébreu ; le mois civil est au choix. */
    fun calendrierCivil(context: Context): Boolean = prefs(context).getBoolean(KEY_CALENDRIER_CIVIL, false)

    fun setCalendrierCivil(context: Context, civil: Boolean) {
        prefs(context).edit().putBoolean(KEY_CALENDRIER_CIVIL, civil).apply()
    }

    fun pausedDates(context: Context): Set<String> =
        prefs(context).getStringSet(KEY_PAUSED_DATES, emptySet()) ?: emptySet()

    fun togglePausedDate(context: Context, date: String) {
        val dates = pausedDates(context).toMutableSet()
        if (!dates.remove(date)) dates.add(date)
        prefs(context).edit().putStringSet(KEY_PAUSED_DATES, HashSet(dates)).apply()
    }

    /**
     * Jour où la pratique n'est pas attendue : Shabbat ou Yom Tov si l'option
     * est active, ou une date mise en pause à la main pour un voyage.
     */
    fun isExempt(context: Context, date: LocalDate): Boolean {
        if (pausedDates(context).contains(date.format(FORMAT))) return true
        // Chaque jour se juge avec le réglage en vigueur ce jour-là (FDONNEES-05) : un voyage
        // ou un interrupteur changé après coup ne réécrit pas le passé.
        val chabbat = HistoriqueReglage.valeurLe(histoire(context, KEY_HISTO_SHABBAT), date, shabbatMode(context))
        return chabbat && Holidays.isRestDay(date, HistoriqueReglage.valeurLe(histoire(context, KEY_HISTO_ISRAEL), date, inIsrael(context)))
    }

    /** Veille d'un jour chômé, pour taire le rappel du soir. */
    fun isEveOfRestDay(context: Context, date: LocalDate): Boolean =
        shabbatMode(context) && Holidays.isEveOfRestDay(date, inIsrael(context))

    // --- Série --------------------------------------------------------------

    /** Jours consécutifs validés. Les jours exemptés ne comptent pas et ne cassent pas. */
    fun streak(context: Context): Int {
        val done = joursFaits(context)
        var day = LocalDate.now()
        if (!done.contains(day.format(FORMAT)) && !isExempt(context, day)) day = day.minusDays(1)
        var count = 0
        var guard = 0
        while (guard++ < 3650) {
            val key = day.format(FORMAT)
            when {
                done.contains(key) -> count++
                isExempt(context, day) -> Unit
                else -> return count
            }
            day = day.minusDays(1)
        }
        return count
    }

    /** La plus longue série jamais tenue (Plaque.meilleureSerie), au moins la série en cours. */
    fun meilleureSerie(context: Context): Int {
        val faits = joursFaits(context).mapNotNull { dateValide(it) }.toSet()
        return maxOf(Plaque.meilleureSerie(faits) { isExempt(context, it) }, streak(context))
    }

    /**
     * La semaine en cours, du dimanche au samedi : c'est ainsi que se compte la
     * semaine juive, et le samedi doit tomber en fin de bande, pas au milieu.
     */
    fun currentWeek(context: Context): List<WeekDay> {
        val done = joursFaits(context)
        val today = LocalDate.now()
        // DayOfWeek va de lundi=1 à dimanche=7 ; le reste modulo 7 ramène au dimanche.
        val sunday = today.minusDays((today.dayOfWeek.value % 7).toLong())
        return (0..6).map { offset ->
            val day = sunday.plusDays(offset.toLong())
            WeekDay(
                date = day,
                done = done.contains(day.format(FORMAT)),
                exempt = isExempt(context, day),
                shabbat = day.dayOfWeek == DayOfWeek.SATURDAY,
                future = day.isAfter(today)
            )
        }
    }

    // --- Applications bloquées ---------------------------------------------

    fun blockedApps(context: Context): Set<String> =
        prefs(context).getStringSet(KEY_APPS, emptySet()) ?: emptySet()

    fun setBlockedApps(context: Context, apps: Set<String>) {
        prefs(context).edit().putStringSet(KEY_APPS, HashSet(apps)).apply()
    }

    // --- Fenêtre, report, durée --------------------------------------------

    fun windowStart(context: Context): Int = prefs(context).getInt(KEY_START, DEFAULT_START)

    fun windowEnd(context: Context): Int = prefs(context).getInt(KEY_END, DEFAULT_END)

    fun setWindow(context: Context, startMinutes: Int, endMinutes: Int) {
        prefs(context).edit().putInt(KEY_START, startMinutes).putInt(KEY_END, endMinutes).apply()
    }

    fun inWindow(context: Context): Boolean {
        val now = LocalTime.now()
        return GateRule.dansLaFenetre(now.hour * 60 + now.minute, windowStart(context), windowEnd(context))
    }

    fun snoozeMinutes(context: Context): Int = prefs(context).getInt(KEY_SNOOZE, DEFAULT_SNOOZE)

    fun setSnoozeMinutes(context: Context, minutes: Int) {
        prefs(context).edit().putInt(KEY_SNOOZE, minutes).apply()
    }

    fun snoozedUntil(context: Context): Long = prefs(context).getLong(KEY_SNOOZED_UNTIL, 0L)

    fun snooze(context: Context) {
        val until = System.currentTimeMillis() + snoozeMinutes(context) * 60_000L
        prefs(context).edit().putLong(KEY_SNOOZED_UNTIL, until).apply()
    }

    fun clearSnooze(context: Context) {
        prefs(context).edit().putLong(KEY_SNOOZED_UNTIL, 0L).apply()
    }

    fun isSnoozed(context: Context): Boolean = snoozedUntil(context) > System.currentTimeMillis()

    fun targetMinutes(context: Context): Int = prefs(context).getInt(KEY_TARGET, DEFAULT_TARGET)

    fun setTargetMinutes(context: Context, minutes: Int) {
        prefs(context).edit().putInt(KEY_TARGET, minutes).apply()
    }

    /**
     * L'objectif de l'anneau du jour, en minutes. Tant qu'il n'est pas
     * réglé, c'est la durée habituelle d'une hitbodedout (Anneaux).
     */
    fun dailyGoal(context: Context): Int =
        Anneaux.objectifEffectif(prefs(context).getInt(KEY_DAILY_GOAL, 0), targetMinutes(context))

    /** La taille des lettres dans les écrans de lecture, de 0,8 à 2 fois la taille de base. */
    fun lectureEchelle(context: Context): Float =
        // NaN passe coerceIn : il faisait planter chaque écran de lecture et l'export (revue du 15/11).
        prefs(context).getFloat(KEY_LECTURE_ECHELLE, 1f).takeIf { it.isFinite() }?.coerceIn(ReglagesLecture.MIN, ReglagesLecture.MAX) ?: 1f

    fun setLectureEchelle(context: Context, echelle: Float) {
        prefs(context).edit().putFloat(KEY_LECTURE_ECHELLE, echelle).apply()
    }

    /** La vitesse du défilement automatique des textes (16/11), de 1 à 10 ; la troisième par défaut. */
    fun lectureDefilementVitesse(context: Context): Int =
        prefs(context).getInt(KEY_LECTURE_DEFILEMENT_VITESSE, DefilementAuto.DEFAUT).coerceIn(DefilementAuto.MIN, DefilementAuto.MAX)

    fun setLectureDefilementVitesse(context: Context, niveau: Int) {
        prefs(context).edit().putInt(KEY_LECTURE_DEFILEMENT_VITESSE, niveau.coerceIn(DefilementAuto.MIN, DefilementAuto.MAX)).apply()
    }

    /** La police des textes (12/10) : clé de PoliceHebraique.Police, l'hébraïque à empattements par défaut. */
    fun lecturePolice(context: Context): PoliceHebraique.Police =
        PoliceHebraique.Police.entries.firstOrNull { it.cle == prefs(context).getString(KEY_LECTURE_POLICE, null) } ?: PoliceHebraique.Police.SERIF

    fun setLecturePolice(context: Context, police: PoliceHebraique.Police) {
        prefs(context).edit().putString(KEY_LECTURE_POLICE, police.cle).apply()
    }

    /** Le choix des langues des textes à lire (LanguesTexte) ; null : celui de la langue de l'application. */
    fun lectureLangues(context: Context): String? = prefs(context).getString(KEY_LECTURE_LANGUES, null)

    fun setLectureLangues(context: Context, cle: String) {
        prefs(context).edit().putString(KEY_LECTURE_LANGUES, cle).apply()
    }

    /** La lecture sur fond noir, choisie d'un toucher sur la lune. */
    fun lectureSombre(context: Context): Boolean = prefs(context).getBoolean(KEY_LECTURE_SOMBRE, false)

    fun setLectureSombre(context: Context, sombre: Boolean) {
        prefs(context).edit().putBoolean(KEY_LECTURE_SOMBRE, sombre).apply()
    }

    /**
     * Le bouton de lecture masqué tout à fait (demande du 04/10) : il ne
     * revient que par un appui long sur le texte, ou par l'action
     * d'accessibilité « Réglages de lecture » de la vue qui défile.
     */
    fun lectureMasquee(context: Context): Boolean = prefs(context).getBoolean(KEY_LECTURE_MASQUEE, false)

    fun setLectureMasquee(context: Context, masquee: Boolean) {
        prefs(context).edit().putBoolean(KEY_LECTURE_MASQUEE, masquee).apply()
    }

    /**
     * Le bord où se pose le bouton de lecture (01/12) : « gauche » par défaut, debout le long du
     * texte ; « droite », ou « haut » et « bas », couché. Un appui long sur la barre la déplace.
     */
    fun lectureBarreBord(context: Context): String = prefs(context).getString(KEY_LECTURE_BARRE_BORD, "gauche") ?: "gauche"

    /** La place le long de ce bord, de 0 (en haut, ou à gauche) à 1 ; 0,5 au milieu. */
    fun lectureBarrePlace(context: Context): Float = prefs(context).getFloat(KEY_LECTURE_BARRE_PLACE, 0.5f)

    fun setLectureBarre(context: Context, bord: String, place: Float) {
        prefs(context).edit().putString(KEY_LECTURE_BARRE_BORD, bord).putFloat(KEY_LECTURE_BARRE_PLACE, place.coerceIn(0f, 1f)).apply()
    }

    /**
     * L'écran gardé allumé pendant la lecture (audit du 12/11, FLECTURE-01), par défaut : il
     * s'éteignait au milieu d'une prière. VeilleLecture le relâche après dix minutes sans toucher.
     */
    fun lectureEcranAllume(context: Context): Boolean = prefs(context).getBoolean(KEY_LECTURE_ECRAN_ALLUME, true)

    fun setLectureEcranAllume(context: Context, allume: Boolean) {
        prefs(context).edit().putBoolean(KEY_LECTURE_ECRAN_ALLUME, allume).apply()
    }

    /** Le nusah du siddour : Edot HaMizra'h par défaut. */
    fun siddurNusah(context: Context): Nusah = Nusah.de(prefs(context).getString(KEY_SIDDUR_NUSAH, null))

    fun setSiddurNusah(context: Context, nusah: Nusah) {
        prefs(context).edit().putString(KEY_SIDDUR_NUSAH, nusah.cle).apply()
    }

    /** Les marques des anneaux déjà fêtés (Anneaux.marque). */
    fun anneauxFetes(context: Context): Set<String> =
        prefs(context).getStringSet(KEY_ANNEAUX_FETES, null)?.toSet() ?: emptySet()

    fun setAnneauxFetes(context: Context, marques: Set<String>) {
        prefs(context).edit().putStringSet(KEY_ANNEAUX_FETES, marques.toSet()).apply()
    }

    /** La hilloula du jour sur la carte du jour (11/10) : affichée par défaut. */
    fun hilloulotAffichees(context: Context): Boolean = prefs(context).getBoolean(KEY_HILLOULOT, true)

    fun setHilloulotAffichees(context: Context, v: Boolean) {
        prefs(context).edit().putBoolean(KEY_HILLOULOT, v).apply()
    }

    /** La halakha du jour sur la carte du jour (11/10) : affichée par défaut. */
    fun halakhaAffichee(context: Context): Boolean = prefs(context).getBoolean(KEY_HALAKHA, true)

    fun setHalakhaAffichee(context: Context, v: Boolean) {
        prefs(context).edit().putBoolean(KEY_HALAKHA, v).apply()
    }

    /**
     * Le livre de la halakha du jour (14/10, « propose le choix ») : le
     * Yalkut Yosef par défaut, le Ben Ish 'Haï de la paracha, ou les deux.
     */
    enum class SourceHalakha(val cle: String, val libelle: Int) {
        YALKUT("yalkut", R.string.halakha_source_yalkut),
        BEN_ISH_HAI("ben_ish_hai", R.string.halakha_source_bih),
        LES_DEUX("les_deux", R.string.halakha_source_deux);

        val yalkut get() = this != BEN_ISH_HAI
        val benIshHai get() = this != YALKUT

        /** Les deux livres quand on vient de la recherche globale, qui les interroge tous deux (FLECTURE-05). */
        fun pourRecherche(deuxLivres: Boolean): SourceHalakha = if (deuxLivres) LES_DEUX else this
    }

    fun sourceHalakha(context: Context): SourceHalakha =
        prefs(context).getString(KEY_SOURCE_HALAKHA, null)?.let { c -> SourceHalakha.values().firstOrNull { it.cle == c } } ?: SourceHalakha.YALKUT

    fun setSourceHalakha(context: Context, v: SourceHalakha) {
        prefs(context).edit().putString(KEY_SOURCE_HALAKHA, v.cle).apply()
    }

    /** Birkat haLevana sur l'écran Zmanim (14/10) : affichée par défaut. */
    fun levanaAffichee(context: Context): Boolean = prefs(context).getBoolean(KEY_LEVANA, true)

    fun setLevanaAffichee(context: Context, v: Boolean) {
        prefs(context).edit().putBoolean(KEY_LEVANA, v).apply()
    }

    /** L'usage de Birkat haLevana choisi (14/10) ; null : celui du noussa'h (VueJour.usageLevana). */
    fun levanaUsage(context: Context): Levana.Usage? =
        prefs(context).getString(KEY_LEVANA_USAGE, null)?.let { c -> Levana.Usage.values().firstOrNull { it.cle == c } }

    fun setLevanaUsage(context: Context, v: Levana.Usage?) {
        prefs(context).edit().apply { if (v == null) remove(KEY_LEVANA_USAGE) else putString(KEY_LEVANA_USAGE, v.cle) }.apply()
    }

    /** Le lieu des zmanim est au sud de l'équateur (14/10) : Ilanot, Morid hatal des Edot. */
    fun hemisphereSud(context: Context): Boolean = (lieuZmanim(context)?.latitude ?: 0.0) < 0

    /** L'alerte « Chabbat dans 3 h » (audit du 12/11, FCALENDRIER-07) : allumée d'origine. */
    fun chabbatAlerte(context: Context): Boolean = prefs(context).getBoolean("chabbat_alerte", true)

    fun setChabbatAlerte(context: Context, v: Boolean) {
        prefs(context).edit().putBoolean("chabbat_alerte", v).apply()
    }

    /** Le rappel de Birkat haLevana (14/10) : activé par défaut ; le soir annoncé par l'alarme posée. */
    fun levanaRappel(context: Context): Boolean = prefs(context).getBoolean("levana_rappel", true)

    fun setLevanaRappel(context: Context, v: Boolean) {
        prefs(context).edit().putBoolean("levana_rappel", v).apply()
    }

    fun levanaRappelSoir(context: Context): String? = prefs(context).getString("levana_rappel_soir", null)

    fun setLevanaRappelSoir(context: Context, v: String) {
        prefs(context).edit().putString("levana_rappel_soir", v).apply()
    }

    /** « Ne pas déranger » pendant la hitbodedout (14/10) : désactivé par défaut. */
    fun nePasDeranger(context: Context): Boolean = prefs(context).getBoolean("ne_pas_deranger", false)

    fun setNePasDeranger(context: Context, v: Boolean) {
        prefs(context).edit().putBoolean("ne_pas_deranger", v).apply()
    }

    /** Le mode du téléphone avant la séance, à rétablir à la fin ; null s'il n'a pas été changé. */
    fun filtreAvantSeance(context: Context): Int? = prefs(context).getInt("filtre_avant_seance", -1).takeIf { it >= 0 }

    fun setFiltreAvantSeance(context: Context, v: Int?) {
        prefs(context).edit().apply { if (v == null) remove("filtre_avant_seance") else putInt("filtre_avant_seance", v) }.apply()
    }

    /**
     * Favoris et reprise de lecture (14/10) : des clés « s:id » (siddour) ou
     * « l:id » (livre) ; la dernière lue, et sa place (le premier paragraphe visible).
     */
    fun favoris(context: Context): List<String> =
        prefs(context).getString("favoris", "").orEmpty().split('|').filter { it.isNotBlank() }

    fun basculerFavori(context: Context, cle: String) {
        val l = favoris(context).toMutableList()
        if (!l.remove(cle)) l.add(0, cle)
        prefs(context).edit().putString("favoris", l.joinToString("|")).apply()
    }

    /** L'ambiance des séances (19/10) : la clé d'une Ambiance ; le silence par défaut. */
    fun ambiance(context: Context): String = prefs(context).getString("ambiance", Ambiance.SILENCE.cle) ?: Ambiance.SILENCE.cle

    fun setAmbiance(context: Context, cle: String) {
        prefs(context).edit().putString("ambiance", cle).apply()
    }

    /** Les textes de 'hizouk gardés (19/10), le plus récent en tête ; sur l'appareil seulement. */
    fun chizukFavoris(context: Context): List<String> =
        prefs(context).getString("chizuk_favoris", "").orEmpty().split('|').filter { it.isNotBlank() }

    fun basculerChizukFavori(context: Context, id: String) {
        val l = chizukFavoris(context).toMutableList()
        if (!l.remove(id)) l.add(0, id)
        prefs(context).edit().putString("chizuk_favoris", l.joinToString("|")).apply()
    }

    /** Les marque-pages des lectures (15/10) : MarquesPages. */
    fun marques(context: Context): List<MarquesPages.Marque> = MarquesPages.decoder(prefs(context).getString("marques_pages", null))

    /** Pose ou retire ; vrai si la marque est maintenant posée. */
    fun basculerMarque(context: Context, m: MarquesPages.Marque): Boolean {
        val l = MarquesPages.basculer(marques(context), m)
        prefs(context).edit().putString("marques_pages", MarquesPages.encoder(l)).apply()
        return l.any { it.memePlace(m) }
    }

    fun derniereLecture(context: Context): String? = prefs(context).getString("derniere_lecture", null)

    /**
     * La place où reprendre un texte. Un livre reprend toujours ; une prière du
     * siddour seulement juste après une interruption (PRIERE_REPRISE_MS) : le
     * lendemain, elle recommence au début (bug du 02/11).
     */
    fun positionLecture(context: Context, cle: String, maintenant: Long = System.currentTimeMillis()): Int? {
        val p = prefs(context)
        val position = p.getInt("position:$cle", -1).takeIf { it > 0 } ?: return null
        return position.takeIf { repriseValable(cle, p.getLong("position_t:$cle", 0L), maintenant) }
    }

    fun setPositionLecture(context: Context, cle: String, position: Int, maintenant: Long = System.currentTimeMillis()) {
        prefs(context).edit().putInt("position:$cle", position).putLong("position_t:$cle", maintenant)
            .putString("derniere_lecture", cle).apply()
    }

    /** Trois heures : un appel, une pause ; pas la prière du lendemain. */
    const val PRIERE_REPRISE_MS = 3 * 60 * 60 * 1000L

    /** Une place enregistrée à [quand] vaut-elle encore pour [cle] ? */
    fun repriseValable(cle: String, quand: Long, maintenant: Long): Boolean =
        !cle.startsWith("s:") || (quand > 0 && maintenant - quand in 0 until PRIERE_REPRISE_MS)

    /** Le journal enrichi (14/10), en JSON : JournalPlus. Dans le fichier du journal, comme les notes. */
    fun journalPlusBrut(context: Context): String? = journalPrefs(context).getString("journal_plus", null)

    fun setJournalPlusBrut(context: Context, v: String) {
        journalPrefs(context).edit().putString("journal_plus", v).apply()
    }

    /** Les brouillons de note (13/11), en JSON : NoteBrouillon. Dans le fichier du journal : ni nuage, ni export. */
    fun noteBrouillonsBrut(context: Context): String? = journalPrefs(context).getString("note_brouillons", null)

    fun setNoteBrouillonsBrut(context: Context, v: String?) {
        journalPrefs(context).edit().apply { if (v == null) remove("note_brouillons") else putString("note_brouillons", v) }.apply()
    }

    /** L'écran d'ouverture (14/10) : Aujourd'hui, Textes ou Zmanim. */
    enum class Ouverture(val cle: String, val libelle: Int) {
        AUJOURDHUI("aujourdhui", R.string.nav_today),
        TEXTES("textes", R.string.nav_texts),
        ZMANIM("zmanim", R.string.nav_zmanim),
    }

    fun ouverture(context: Context): Ouverture =
        prefs(context).getString(KEY_OUVERTURE, null)?.let { c -> Ouverture.values().firstOrNull { it.cle == c } } ?: Ouverture.AUJOURDHUI

    fun setOuverture(context: Context, v: Ouverture) {
        prefs(context).edit().putString(KEY_OUVERTURE, v.cle).apply()
    }

    // --- Paliers d'objectifs (11/10) -------------------------------------------

    /** La pratique vue par les paliers : minutes des jours faits, série, mois hébreu en cours. */
    fun bilan(context: Context): Paliers.Bilan {
        val aujourdhui = LocalDate.now()
        val minutes = days(context).values.filter { it.faite }
            .mapNotNull { r -> dateValide(r.date)?.let { it to r.minutes } }.toMap()
        return Paliers.Bilan(aujourdhui, minutes, streak(context), JourAffiche.debutMoisHebreu(aujourdhui), dailyGoal(context))
    }

    /** null tant que les paliers n'ont jamais été regardés : le premier passage ne fête rien. */
    fun paliersVus(context: Context): Set<String>? =
        prefs(context).getStringSet(KEY_PALIERS_VUS, null)?.toSet()

    /** Seules restent les marques d'une période encore en cours ou sans période : la liste ne grossit pas. */
    fun setPaliersVus(context: Context, marques: Set<String>) {
        prefs(context).edit().putStringSet(KEY_PALIERS_VUS, marques.toSet()).apply()
    }

    /** Les paliers déjà annoncés par notification (null : jamais encore regardés). */
    fun paliersNotifies(context: Context): Set<String>? =
        prefs(context).getStringSet(KEY_PALIERS_NOTIFIES, null)?.toSet()

    fun setPaliersNotifies(context: Context, marques: Set<String>) {
        prefs(context).edit().putStringSet(KEY_PALIERS_NOTIFIES, marques.toSet()).apply()
    }

    // --- Trophées (11/10) ----------------------------------------------------

    fun pratique(context: Context): Trophees.Pratique {
        val tous = days(context).values
        val minutes = tous.filter { it.faite }.mapNotNull { r -> dateValide(r.date)?.let { it to r.minutes } }.toMap()
        return Trophees.Pratique(minutes, tous.count { it.note.isNotBlank() }, meilleureSerie(context), tikkunJournal(context)) { isExempt(context, it) }
    }

    /**
     * Le jour où chaque trophée gagné l'a été (16/10) : l'historique rejoué
     * (Trophees.datesGain), les jours exemptés ne cassant pas la série.
     */
    fun datesTrophees(context: Context): Map<String, LocalDate> {
        val tous = days(context).values
        val minutes = tous.filter { it.faite }.mapNotNull { r -> dateValide(r.date)?.let { it to r.minutes } }.toMap()
        val notes = tous.filter { it.note.isNotBlank() }.mapNotNull { dateValide(it.date) }.toSet()
        return Trophees.datesGain(minutes, notes, tikkunJournal(context)) { isExempt(context, it) }
    }

    /** Le dernier bilan de semaine montré : le dimanche de la semaine résumée (16/10). */
    fun bilanVu(context: Context): String? = prefs(context).getString("bilan_vu", null)

    fun setBilanVu(context: Context, iso: String) {
        prefs(context).edit().putString("bilan_vu", iso).apply()
    }

    /** Le rappel dit qu'un trophée est tout proche (16/10) ; activé par défaut, une fois par trophée. */
    fun rappelTropheeProche(context: Context): Boolean = prefs(context).getBoolean("rappel_trophee_proche", true)

    fun setRappelTropheeProche(context: Context, oui: Boolean) {
        prefs(context).edit().putBoolean("rappel_trophee_proche", oui).apply()
    }

    fun tropheesProchesSignales(context: Context): Set<String> =
        prefs(context).getStringSet("trophees_proches_signales", emptySet())!!.toSet()

    fun setTropheesProchesSignales(context: Context, cles: Set<String>) {
        prefs(context).edit().putStringSet("trophees_proches_signales", cles.toSet()).apply()
    }

    /** Les trophées déjà fêtés à l'écran (null : jamais encore regardés, le premier passage ne fête rien). */
    /** Le dernier grade fêté (15/10) : null la première fois, pour ne pas fêter un grade ancien. */
    fun gradeVu(context: Context): Int? = prefs(context).getInt("grade_vu", -1).takeIf { it >= 0 }

    fun setGradeVu(context: Context, g: Int) {
        prefs(context).edit().putInt("grade_vu", g).apply()
    }

    fun tropheesVus(context: Context): Set<String>? = prefs(context).getStringSet(KEY_TROPHEES_VUS, null)?.toSet()

    fun setTropheesVus(context: Context, cles: Set<String>) {
        prefs(context).edit().putStringSet(KEY_TROPHEES_VUS, cles.toSet()).apply()
    }

    fun tropheesNotifies(context: Context): Set<String>? = prefs(context).getStringSet(KEY_TROPHEES_NOTIFIES, null)?.toSet()

    fun setTropheesNotifies(context: Context, cles: Set<String>) {
        prefs(context).edit().putStringSet(KEY_TROPHEES_NOTIFIES, cles.toSet()).apply()
    }

    fun setDailyGoal(context: Context, minutes: Int) {
        prefs(context).edit().putInt(KEY_DAILY_GOAL, minutes.coerceAtLeast(0)).apply()
    }

    /** Les trois anneaux de l'accueil, ici et maintenant. */
    fun anneaux(context: Context): Anneaux.Etat = Anneaux.etat(
        minutesJour = record(context)?.minutes ?: 0,
        objectifJour = dailyGoal(context),
        semaine = JaugeSemaine.progression(currentWeek(context)),
        serie = streak(context)
    )

    fun isEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_ENABLED, false)

    fun setEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    // --- Rappel quotidien ---------------------------------------------------

    fun reminderEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_REMINDER_ON, false)

    fun setReminderEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_REMINDER_ON, enabled).apply()
    }

    /**
     * Les notifications ont été proposées au départ d'une séance (13/11, FACCUEIL-05) : une seule
     * fois, pour ne pas reposer la question à qui a répondu « plus tard ».
     */
    fun notificationsProposees(context: Context): Boolean = prefs(context).getBoolean("notifications_proposees", false)

    fun setNotificationsProposees(context: Context) {
        prefs(context).edit().putBoolean("notifications_proposees", true).apply()
    }

    fun reminderMinutes(context: Context): Int = prefs(context).getInt(KEY_REMINDER_MIN, DEFAULT_REMINDER)

    fun setReminderMinutes(context: Context, minutes: Int) {
        prefs(context).edit().putInt(KEY_REMINDER_MIN, minutes).apply()
    }

    /**
     * Les heures de rappel de la journee, en minutes depuis minuit, triees.
     *
     * Un seul rappel se rate facilement — on est au volant, en reunion, le
     * telephone est dans une poche. Plusieurs heures donnent plusieurs
     * chances sans rien changer a la regle : le rappel se tait des que la
     * seance est faite.
     *
     * L'ancien reglage a une seule heure est repris au premier acces, pour
     * que personne ne perde l'heure qu'il avait choisie.
     */
    fun reminderTimes(context: Context): List<Int> {
        val brut = prefs(context).getString(KEY_REMINDER_TIMES, null)
        if (brut == null) return listOf(reminderMinutes(context))
        return normaliseHeures(brut.split(',').mapNotNull { it.trim().toIntOrNull() })
    }

    fun setReminderTimes(context: Context, heures: List<Int>) {
        val propres = normaliseHeures(heures)
        prefs(context).edit()
            .putString(KEY_REMINDER_TIMES, propres.joinToString(","))
            // L'ancienne cle reste a jour : l'export et une version
            // precedente de l'application y lisent encore la premiere heure.
            .putInt(KEY_REMINDER_MIN, propres.firstOrNull() ?: DEFAULT_REMINDER)
            .apply()
    }

    /** Tri, deduplication, et rejet de ce qui ne tombe pas dans la journee. */
    private fun normaliseHeures(heures: List<Int>): List<Int> =
        heures.filter { it in 0 until 24 * 60 }.distinct().sorted()

    /** Un rappel reporte, qui doit sonner une fois a cette heure-la. */
    fun reminderSnoozedUntil(context: Context): Long =
        prefs(context).getLong(KEY_REMINDER_SNOOZE, 0L)

    fun setReminderSnoozedUntil(context: Context, millis: Long) {
        prefs(context).edit().putLong(KEY_REMINDER_SNOOZE, millis).apply()
    }

    // --- Séance en cours ----------------------------------------------------

    fun sessionEndsAt(context: Context): Long = prefs(context).getLong(KEY_SESSION_END, 0L)

    fun sessionStartedAt(context: Context): Long = prefs(context).getLong(KEY_SESSION_START, 0L)

    fun sessionTarget(context: Context): Int = prefs(context).getInt(KEY_SESSION_TARGET, 0)

    fun isSessionRunning(context: Context): Boolean = SessionRule.enCours(
        sessionStartedAt(context),
        sessionEndsAt(context),
        sessionTarget(context),
        maintenantSeance(context)
    )

    /** Le nombre de démarrages du téléphone ; -1 s'il ne se lit pas. */
    private fun demarrages(context: Context): Int =
        runCatching { android.provider.Settings.Global.getInt(context.contentResolver, android.provider.Settings.Global.BOOT_COUNT, -1) }.getOrDefault(-1)

    /**
     * « Maintenant » pour la séance en cours, à l'abri d'un changement d'heure du téléphone
     * (décision du 24/11, voir SessionRule.maintenant). Toutes les mesures de la séance passent par là.
     */
    fun maintenantSeance(context: Context): Long {
        val p = prefs(context)
        return SessionRule.maintenant(
            p.getLong(KEY_SESSION_START, 0L), p.getLong(KEY_SESSION_START_MONO, -1L), p.getInt(KEY_SESSION_BOOT, -1),
            System.currentTimeMillis(), android.os.SystemClock.elapsedRealtime(), demarrages(context),
        )
    }

    /** La fin de la séance sur l'horloge murale d'aujourd'hui, pour une alarme d'Android. */
    fun sessionFinMurale(context: Context): Long {
        val fin = sessionEndsAt(context)
        return if (fin <= 0L) 0L else System.currentTimeMillis() + (fin - maintenantSeance(context))
    }

    /** La durée choisie au départ de la séance : celle que « même durée » rajoute. */
    fun sessionPas(context: Context): Int = prefs(context).getInt(KEY_SESSION_PAS, sessionTarget(context))

    /** Proposer « Continuer ? » dix secondes avant la fin (24/11) ; allumé par défaut. */
    fun proposerSuite(context: Context): Boolean = prefs(context).getBoolean(KEY_PROPOSER_SUITE, true)

    fun setProposerSuite(context: Context, oui: Boolean) {
        prefs(context).edit().putBoolean(KEY_PROPOSER_SUITE, oui).apply()
    }

    /** La question « Continuer ? » de l'étape en cours : 0 pas encore posée, 1 posée et sans réponse, 2 répondue « non ». */
    fun suiteEtat(context: Context): Int = prefs(context).getInt(KEY_SESSION_SUITE, SUITE_AUCUNE)

    fun setSuiteEtat(context: Context, etat: Int) {
        prefs(context).edit().putInt(KEY_SESSION_SUITE, etat).apply()
    }

    const val SUITE_AUCUNE = 0
    const val SUITE_POSEE = 1
    const val SUITE_NON = 2

    /**
     * Prolonge la séance en cours (« Continuer ? », 24/11) : de [minutes] après la fin prévue,
     * ou sans fin si [minutes] vaut SessionRule.OUVERTE. La question revient avant la nouvelle fin.
     */
    fun prolongerSession(context: Context, minutes: Int) {
        if (!hasSessionRecord(context)) return
        val e = prefs(context).edit().putInt(KEY_SESSION_SUITE, SUITE_AUCUNE)
        if (minutes <= SessionRule.OUVERTE) {
            e.putLong(KEY_SESSION_END, 0L).putInt(KEY_SESSION_TARGET, SessionRule.OUVERTE)
        } else {
            val fin = SessionRule.finProlongee(sessionEndsAt(context), maintenantSeance(context), minutes)
            e.putLong(KEY_SESSION_END, fin)
                .putInt(KEY_SESSION_TARGET, ((fin - sessionStartedAt(context)) / 60_000L).toInt())
        }
        e.apply()
    }

    /** Une séance sans durée, que seul le geste de l'arrêter termine. */
    fun isSessionOpen(context: Context): Boolean =
        SessionRule.estOuverte(sessionStartedAt(context), sessionTarget(context))

    fun sessionElapsedMinutes(context: Context): Int =
        SessionRule.minutesEcoulees(sessionStartedAt(context), maintenantSeance(context))

    /**
     * Le sujet de la séance en cours, ou null — il est facultatif, et
     * l'absence de valeur est la façon dont « aucun » s'écrit.
     */
    fun sessionTheme(context: Context): Theme? =
        ThemeRules.parse(prefs(context).getString(KEY_SESSION_THEME, null))

    /**
     * Le sujet choisi pour la prochaine séance, ou pour celle en cours.
     * Il se change pendant la séance : on découvre parfois en parlant de
     * quoi on était venu parler.
     */
    fun setSessionTheme(context: Context, theme: Theme?) {
        prefs(context).edit().putString(KEY_SESSION_THEME, theme?.cle).apply()
    }

    /** Une durée nulle ouvre la séance : rien n'est inscrit comme fin. */
    fun beginSession(context: Context, minutes: Int) {
        val now = System.currentTimeMillis()
        val ouverte = minutes <= SessionRule.OUVERTE
        prefs(context).edit()
            .putLong(KEY_SESSION_START, now)
            .putLong(KEY_SESSION_END, if (ouverte) 0L else now + minutes * 60_000L)
            .putInt(KEY_SESSION_TARGET, if (ouverte) SessionRule.OUVERTE else minutes)
            .putLong(KEY_SESSION_START_MONO, android.os.SystemClock.elapsedRealtime())
            .putInt(KEY_SESSION_BOOT, demarrages(context))
            .putInt(KEY_SESSION_PAS, if (ouverte) SessionRule.OUVERTE else minutes)
            .putInt(KEY_SESSION_SUITE, SUITE_AUCUNE)
            .apply()
    }

    /**
     * Termine la séance : les minutes à inscrire, et le jour où elle a
     * commencé. Une séance minutée ne compte jamais plus que sa durée, même
     * si sa fin n'a été constatée que plus tard (écran éteint, application
     * tuée) ; voir SessionRule.minutesAInscrire.
     */
    fun endSession(context: Context): SeanceClose {
        val started = sessionStartedAt(context)
        val minutes = SessionRule.minutesAInscrire(
            started, sessionEndsAt(context), maintenantSeance(context)
        )
        // Jamais dans l'avenir : une horloge reculée après le début ne doit
        // pas inscrire une journée à venir.
        val date = if (started > 0L) minOf(dateOf(started), today()) else today()
        prefs(context).edit()
            .remove(KEY_SESSION_START)
            .remove(KEY_SESSION_END)
            .remove(KEY_SESSION_TARGET)
            .remove(KEY_SESSION_START_MONO)
            .remove(KEY_SESSION_BOOT)
            .remove(KEY_SESSION_PAS)
            .remove(KEY_SESSION_SUITE)
            .apply()
        return SeanceClose(minutes, date)
    }

    /** Une séance est inscrite comme commencée, que le service tourne ou non. */
    fun hasSessionRecord(context: Context): Boolean = sessionStartedAt(context) > 0L

    /**
     * Masquer le décompte pendant la séance.
     *
     * Regarder le temps qui reste est une façon de ne pas être là. L'option
     * retire le chiffre de partout — écran, notification, barrage — et ne
     * laisse qu'un son discret à la fin. Elle est éteinte par défaut : c'est
     * un choix, pas une opinion imposée.
     */
    /** Le journal ne s'ouvre qu'après le code ou l'empreinte du téléphone (audit du 12/11) ; éteint par défaut. */
    fun journalVerrou(context: Context): Boolean = prefs(context).getBoolean(KEY_JOURNAL_VERROU, false)

    fun setJournalVerrou(context: Context, verrou: Boolean) {
        prefs(context).edit().putBoolean(KEY_JOURNAL_VERROU, verrou).apply()
    }

    fun hideCountdown(context: Context): Boolean =
        prefs(context).getBoolean(KEY_HIDE_COUNTDOWN, false)

    fun setHideCountdown(context: Context, hidden: Boolean) {
        prefs(context).edit().putBoolean(KEY_HIDE_COUNTDOWN, hidden).apply()
    }

    /**
     * La hitbodedout guidée : les quatre temps de Likoutei Moharan II, 25
     * affichés pendant la séance.
     *
     * Éteinte par défaut. Celui qui sait quoi dire n'a pas besoin qu'on le
     * lui souffle, et une séance encadrée sans qu'on l'ait demandé serait
     * le contraire de ce que le mot veut dire.
     */
    fun guidedHitbodedut(context: Context): Boolean =
        prefs(context).getBoolean(KEY_GUIDED, false)

    fun setGuidedHitbodedut(context: Context, guided: Boolean) {
        prefs(context).edit().putBoolean(KEY_GUIDED, guided).apply()
    }

    /**
     * La présentation, dans sa version actuelle, a déjà été vue.
     *
     * On retient le numéro de version, pas un simple « vu » : quand la
     * présentation change, elle revient une fois, installation existante
     * comprise. La v1.96 la cachait à qui avait déjà servi l'application, et
     * le propriétaire, installant par-dessus, ne l'a jamais vue ; son choix
     * צדיק / צדקת ne se pose que là (demande du 28/09).
     */
    fun hasOnboarded(context: Context): Boolean =
        prefs(context).getInt(KEY_ONBOARDED, 0) >= Onboarding.VERSION

    fun setOnboarded(context: Context) {
        prefs(context).edit()
            .putInt(KEY_ONBOARDED, Onboarding.VERSION)
            .remove(KEY_ONBOARDED_ANCIEN)
            .apply()
    }

    /**
     * Le prénom, pour que l'accueil s'adresse à quelqu'un.
     *
     * Vide par défaut, et vide est une réponse : l'accueil se tait alors
     * plutôt que de saluer un blanc.
     *
     * L'écran promet qu'il ne quitte pas le téléphone : il vit donc avec le
     * journal, hors de la sauvegarde dans le nuage (audit 1.390 : il partait
     * avec les réglages sur Google Drive). Un prénom resté dans les réglages,
     * par une version antérieure ou une sauvegarde restaurée, y est déplacé
     * à la première lecture.
     */
    fun firstName(context: Context): String {
        val j = journalPrefs(context)
        val ancien = prefs(context).getString(KEY_NAME, null)
        if (ancien != null) {
            if (!j.contains(KEY_NAME)) j.edit().putString(KEY_NAME, ancien).commit()
            prefs(context).edit().remove(KEY_NAME).commit()
        }
        return j.getString(KEY_NAME, "").orEmpty().trim()
    }

    fun setFirstName(context: Context, name: String) {
        journalPrefs(context).edit().putString(KEY_NAME, name.trim().take(40)).apply()
        prefs(context).edit().remove(KEY_NAME).apply()
    }

    /** צדיק ou צדקת ; null tant que rien n'est choisi. */
    fun adresse(context: Context): Adresse? =
        Adresse.parse(prefs(context).getString(KEY_ADRESSE, null))

    /** L'icône de lancement suit ce choix, mais seulement quand l'application quitte l'écran (IconeLanceur, 13/11). */
    fun setAdresse(context: Context, adresse: Adresse?) {
        prefs(context).edit().apply {
            if (adresse == null) remove(KEY_ADRESSE) else putString(KEY_ADRESSE, adresse.cle)
        }.apply()
    }

    /** Copie du choix de langue d'AppCompat, pour les services (LangueApp). */
    fun langueApp(context: Context): String =
        prefs(context).getString(KEY_LANGUE_APP, "").orEmpty()

    fun setLangueApp(context: Context, etiquettes: String) {
        prefs(context).edit().putString(KEY_LANGUE_APP, etiquettes).apply()
    }

    /** Vrai si l'anglais a été posé par LangueApp.appliquerRepli, non choisi dans les réglages. */
    fun langueRepli(context: Context): Boolean = prefs(context).getBoolean(KEY_LANGUE_REPLI, false)

    fun setLangueRepli(context: Context, auto: Boolean) {
        prefs(context).edit().putBoolean(KEY_LANGUE_REPLI, auto).apply()
    }

    // --- Apparence -----------------------------------------------------------

    fun modeApparence(context: Context): Apparence.Mode =
        Apparence.Mode.parse(prefs(context).getString(KEY_MODE, null))

    fun setModeApparence(context: Context, mode: Apparence.Mode) {
        prefs(context).edit().putString(KEY_MODE, mode.cle).apply()
    }

    fun fond(context: Context): Apparence.Fond =
        Apparence.Fond.parse(prefs(context).getString(KEY_FOND, null))

    fun setFond(context: Context, fond: Apparence.Fond) {
        prefs(context).edit().putString(KEY_FOND, fond.cle).apply()
    }

    /** La photo de la carte-paysage (FondPhoto, 26/12) ; au hasard par défaut (27/12). */
    fun fondPhoto(context: Context): FondPhoto.Photo =
        FondPhoto.Photo.parse(prefs(context).getString(KEY_FOND_PHOTO, null))

    fun setFondPhoto(context: Context, photo: FondPhoto.Photo) {
        prefs(context).edit().putString(KEY_FOND_PHOTO, photo.cle).apply()
    }

    /** La version choisie, ou null tant que l'écran de choix n'a pas été passé. */
    fun versionApp(context: Context): VersionApp? = VersionApp.parse(prefs(context).getString(KEY_VERSION_APP, null))

    fun setVersionApp(context: Context, version: VersionApp) {
        prefs(context).edit().putString(KEY_VERSION_APP, version.cle).apply()
    }

    fun accent(context: Context): Apparence.Accent =
        Apparence.Accent.parse(prefs(context).getString(KEY_ACCENT, null))

    /** Comme [setAdresse] : l'icône de lancement suit à la sortie de l'application. */
    fun setAccent(context: Context, accent: Apparence.Accent) {
        prefs(context).edit().putString(KEY_ACCENT, accent.cle).apply()
    }

    /** Le bravo en attente, et le jour de la note qu'il proposera ensuite. */
    data class Celebration(val minutes: Int, val dateNote: String?)

    /**
     * Une séance vient de se clore : le bravo attend le prochain écran ouvert.
     * [dateNote] est le jour de la séance ; le bravo propose la note ensuite,
     * pour qu'elle ne s'ouvre plus sous lui (revue du 29/09).
     */
    fun setPendingCelebration(context: Context, minutes: Int, dateNote: String? = null) {
        prefs(context).edit()
            .putInt(KEY_CELEBRATION, minutes.coerceAtLeast(0))
            .apply { if (dateNote == null) remove(KEY_CELEBRATION_DATE) else putString(KEY_CELEBRATION_DATE, dateNote) }
            .apply()
    }

    fun hasPendingCelebration(context: Context): Boolean = prefs(context).contains(KEY_CELEBRATION)

    /** Rend le bravo en attente et le retire, ou null s'il n'y en a pas. */
    fun takePendingCelebration(context: Context): Celebration? {
        val p = prefs(context)
        if (!p.contains(KEY_CELEBRATION)) return null
        val celebration = Celebration(
            p.getInt(KEY_CELEBRATION, 0),
            p.getString(KEY_CELEBRATION_DATE, null)
        )
        p.edit().remove(KEY_CELEBRATION).remove(KEY_CELEBRATION_DATE).apply()
        return celebration
    }

    /** Ce que le compteur doit dire, ici et maintenant. */
    fun sessionCounter(context: Context): SessionRule.Compteur =
        SessionRule.compteur(isSessionOpen(context), hideCountdown(context))

    // --- Musique ------------------------------------------------------------

    // Active par défaut : éteinte, une séance restait muette sans que rien ne
    // dise pourquoi, et « la musique ne marche pas » était le seul constat
    // possible. Un choix explicite de l'utilisateur, lui, est conservé.
    fun musicEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_MUSIC_ON, true)

    fun setMusicEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_MUSIC_ON, enabled).apply()
    }

    fun musicTrackId(context: Context): String? = prefs(context).getString(KEY_MUSIC_TRACK, null)

    fun setMusicTrackId(context: Context, id: String?) {
        prefs(context).edit().putString(KEY_MUSIC_TRACK, id).apply()
    }

    /** Lecture aléatoire : un morceau au hasard, puis un autre (MelangeMusique). */
    fun musicShuffle(context: Context): Boolean = prefs(context).getBoolean(KEY_MUSIC_SHUFFLE, false)

    fun setMusicShuffle(context: Context, on: Boolean) {
        prefs(context).edit().putBoolean(KEY_MUSIC_SHUFFLE, on).apply()
    }

    /** Le morceau qui joue en ce moment, pour que l'écran de séance le nomme. */
    fun musicNow(context: Context): String? = prefs(context).getString(KEY_MUSIC_NOW, null)

    fun setMusicNow(context: Context, id: String?) {
        prefs(context).edit().apply {
            if (id == null) remove(KEY_MUSIC_NOW) else putString(KEY_MUSIC_NOW, id)
        }.apply()
    }

    fun musicVolume(context: Context): Int = prefs(context).getInt(KEY_MUSIC_VOLUME, DEFAULT_VOLUME)

    fun setMusicVolume(context: Context, percent: Int) {
        prefs(context).edit().putInt(KEY_MUSIC_VOLUME, percent.coerceIn(0, 100)).apply()
    }

    fun musicUserTracks(context: Context): String =
        prefs(context).getString(KEY_MUSIC_USER, "[]") ?: "[]"

    fun setMusicUserTracks(context: Context, json: String) {
        prefs(context).edit().putString(KEY_MUSIC_USER, json).apply()
    }

    fun musicNames(context: Context): String =
        prefs(context).getString(KEY_MUSIC_NAMES, "{}") ?: "{}"

    fun setMusicNames(context: Context, json: String) {
        prefs(context).edit().putString(KEY_MUSIC_NAMES, json).apply()
    }

    // --- Tikoun HaKlali -------------------------------------------------------

    /**
     * Les psaumes deja dits aujourd'hui.
     *
     * Le Tikoun se dit d'un trait, mais rarement sans interruption : la
     * progression est gardee pour qu'un appel ou un enfant ne renvoie pas au
     * premier psaume. Elle repart a zero chaque jour — c'est une pratique
     * quotidienne, pas un compteur qui s'accumule.
     */
    fun tikkunDone(context: Context): Set<Int> {
        val prefs = prefs(context)
        if (prefs.getString(KEY_TIKKUN_DAY, "") != jourTikkun()) return emptySet()
        return prefs.getString(KEY_TIKKUN_DONE, "").orEmpty()
            .split(',')
            .mapNotNull { it.trim().toIntOrNull() }
            .toSet()
    }

    fun setTikkunDone(context: Context, numero: Int, done: Boolean) {
        val courant = tikkunDone(context).toMutableSet()
        if (done) courant.add(numero) else courant.remove(numero)
        // Les dix psaumes dits : le jour entre au journal du Tikoun ; un psaume décoché l'en retire.
        val jour = LocalDate.parse(jourTikkun())
        val journal = tikkunJournal(context).toMutableSet()
        if (courant.containsAll(Tikkun.ORDRE)) journal += jour else journal -= jour
        prefs(context).edit()
            .putString(KEY_TIKKUN_DAY, jourTikkun())
            .putString(KEY_TIKKUN_DONE, courant.sorted().joinToString(","))
            .putString(KEY_TIKKUN_JOURNAL, journal.sorted().joinToString(","))
            .apply()
    }

    /** Les jours (du Tikoun, bascule à 4 h) où les dix psaumes ont été dits. */
    fun tikkunJournal(context: Context): Set<LocalDate> =
        prefs(context).getString(KEY_TIKKUN_JOURNAL, "").orEmpty().split(',')
            .mapNotNull { runCatching { LocalDate.parse(it.trim()) }.getOrNull() }.toSet()

    fun resetTikkun(context: Context) {
        prefs(context).edit()
            .putString(KEY_TIKKUN_DAY, jourTikkun())
            .putString(KEY_TIKKUN_DONE, "")
            .apply()
    }

    // --- Rotation des textes de 'hizouk --------------------------------------

    /**
     * Le sac mélangé d'un moment : les identifiants qui n'ont pas encore
     * servi dans le cycle en cours. Un identifiant ne contient ni espace ni
     * saut de ligne, la liste tient donc dans une chaîne.
     */
    fun chizukBag(context: Context, moment: Moment): List<String> =
        prefs(context).getString(KEY_CHIZUK_BAG + moment.key, "")
            .orEmpty()
            .split('\n')
            .filter { it.isNotBlank() }

    /** Le dernier texte sorti pour ce moment, pour ne pas le redonner aussitôt. */
    fun chizukLast(context: Context, moment: Moment): String? =
        prefs(context).getString(KEY_CHIZUK_LAST + moment.key, null)?.ifBlank { null }

    fun setChizukBag(context: Context, moment: Moment, bag: List<String>, last: String?) {
        prefs(context).edit()
            .putString(KEY_CHIZUK_BAG + moment.key, bag.joinToString("\n"))
            .putString(KEY_CHIZUK_LAST + moment.key, last)
            .apply()
    }

    // --- Sauvegarde ---------------------------------------------------------

    fun exportJson(context: Context): String {
        val root = JSONObject()
        root.put("format", "myhitbodedut")
        // Version 2 (audit du 12/11, FDONNEES-01) : le journal enrichi, le journal du Tikoun,
        // les favoris, les 'hizouk gardés, les marque-pages, le noussa'h et les réglages de lecture.
        root.put("version", 2)
        root.put("exported_at", java.time.Instant.now().toString())

        val daysJson = JSONObject()
        days(context).values.forEach { record -> daysJson.put(record.date, toJson(record)) }
        root.put("days", daysJson)

        val settings = JSONObject()
            .put("window_start", windowStart(context))
            .put("window_end", windowEnd(context))
            .put("snooze_minutes", snoozeMinutes(context))
            .put("target_minutes", targetMinutes(context))
            .put("daily_goal_minutes", prefs(context).getInt(KEY_DAILY_GOAL, 0))
            .put("pause_shabbat", shabbatMode(context))
            .put("in_israel", inIsrael(context))
            .put("in_israel_manuel", inIsraelManuel(context))
            .put("reminder_enabled", reminderEnabled(context))
            .put("reminder_minutes", reminderMinutes(context))
            // Toutes les heures : l'ancienne clé n'en porte qu'une, et une
            // sauvegarde restaurée perdait les autres (revue du 29/09).
            .put("reminder_times", org.json.JSONArray(reminderTimes(context)))
            .put("first_name", firstName(context))
            .put("hide_countdown", hideCountdown(context))
            .put("guided_hitbodedut", guidedHitbodedut(context))
            .put("music_enabled", musicEnabled(context))
            .put("music_volume", musicVolume(context))
            .put("music_shuffle", musicShuffle(context))
            .put("music_track", musicTrackId(context) ?: "")
            .put("adresse", adresse(context)?.cle ?: "")
            .put("apparence_mode", modeApparence(context).cle)
            .put("apparence_fond", fond(context).cle)
            .put("apparence_accent", accent(context).cle)
            .put("siddur_nusah", siddurNusah(context).cle)
            .put("lecture_echelle", lectureEchelle(context).toDouble())
            .put("lecture_police", lecturePolice(context).cle)
            .put("lecture_sombre", lectureSombre(context))
            .put("lecture_masquee", lectureMasquee(context))
            .put("lecture_ecran_allume", lectureEcranAllume(context))
        lectureLangues(context)?.let { settings.put("lecture_langues", it) }
        root.put("settings", settings)
        root.put("paused_dates", org.json.JSONArray(pausedDates(context).toList()))
        root.put("blocked_apps", org.json.JSONArray(blockedApps(context).toList()))
        // Le journal enrichi : humeurs, gratitude, chose à travailler (même forme que le site).
        root.put("journal_plus", runCatching { JSONObject(journalPlusBrut(context) ?: "{}") }.getOrDefault(JSONObject()))
        root.put("tikkun_journal", org.json.JSONArray(tikkunJournal(context).sorted().map { it.toString() }))
        root.put("favoris", org.json.JSONArray(favoris(context)))
        root.put("chizuk_favoris", org.json.JSONArray(chizukFavoris(context)))
        root.put("marques_pages", org.json.JSONArray(marques(context).map {
            JSONObject().put("cle", it.cle).put("nusah", it.nusah).put("section", it.section).put("bloc", it.bloc).put("apercu", it.apercu)
        }))
        return root.toString(2)
    }

    /** Au plus autant de jours du Tikoun qu'il y en a en dix ans et plus (revue du 15/11). */
    private const val IMPORT_DATES_MAX = 4000

    /** Les chaînes d'un tableau JSON, non vides, sans doublon. */
    private fun chaines(a: org.json.JSONArray?): List<String> =
        if (a == null) emptyList() else (0 until a.length()).mapNotNull { a.optString(it).takeIf(String::isNotBlank) }.distinct()

    /**
     * Ce que la version 2 a ajouté : réuni à ce que le téléphone a déjà, sans rien en retirer.
     * Un jour du journal enrichi déjà noté ici garde ce qu'il a (store.js fait de même).
     */
    private fun importerAjouts(context: Context, root: JSONObject, demain: LocalDate) {
        root.optJSONObject("journal_plus")?.let { entrant ->
            val ici = runCatching { JSONObject(journalPlusBrut(context) ?: "{}") }.getOrDefault(JSONObject())
            var change = false
            for (date in entrant.keys()) {
                val jour = dateValide(date) ?: continue
                if (!jour.isBefore(demain)) continue
                val e = entrant.optJSONObject(date) ?: continue
                val plus = JournalPlus.Plus(e.optInt("avant", 0).coerceIn(0, 5), e.optInt("apres", 0).coerceIn(0, 5),
                    e.optString("gratitude", "").take(JournalPlus.GRATITUDE_MAX), e.optString("travail", "").take(JournalPlus.GRATITUDE_MAX))
                val dejaNote = ici.optJSONObject(date)?.let { o ->
                    o.optInt("avant", 0) != 0 || o.optInt("apres", 0) != 0 || o.optString("gratitude").isNotBlank() || o.optString("travail").isNotBlank()
                } ?: false
                if (!plus.vide && !dejaNote) {
                    ici.put(date, JournalPlus.versJson(plus))
                    change = true
                }
            }
            // Une seule écriture (revue du 15/11) : une par jour relisait tout le journal à chaque fois,
            // sur le fil de l'interface.
            if (change) setJournalPlusBrut(context, ici.toString())
        }
        // Bornés (revue du 15/11) : un fichier fabriqué ne remplit plus les préférences, relues à chaque
        // écran, et un « | » ne coupe plus un favori en deux entrées.
        val tikkun = chaines(root.optJSONArray("tikkun_journal")).mapNotNull(::dateValide).filter { it.isBefore(demain) }
        if (tikkun.isNotEmpty()) {
            prefs(context).edit().putString(KEY_TIKKUN_JOURNAL, (tikkunJournal(context) + tikkun).distinct().sorted().takeLast(IMPORT_DATES_MAX).joinToString(",")).apply()
        }
        val favoris = chaines(root.optJSONArray("favoris")).filter { (it.startsWith("s:") || it.startsWith("l:")) && '|' !in it && it.length <= 100 }
        if (favoris.isNotEmpty()) prefs(context).edit().putString("favoris", (favoris(context) + favoris).distinct().take(200).joinToString("|")).apply()
        val chizuk = chaines(root.optJSONArray("chizuk_favoris")).filter { '|' !in it && it.length <= 40 }
        if (chizuk.isNotEmpty()) prefs(context).edit().putString("chizuk_favoris", (chizukFavoris(context) + chizuk).distinct().take(500).joinToString("|")).apply()
        root.optJSONArray("marques_pages")?.let { a ->
            val entrantes = (0 until a.length()).mapNotNull { i ->
                val o = a.optJSONObject(i) ?: return@mapNotNull null
                val m = MarquesPages.Marque(o.optString("cle"), o.optString("nusah"), o.optInt("section", -1), o.optInt("bloc", -1),
                    o.optString("apercu").replace('\t', ' ').replace('\n', ' ').take(200))
                m.takeIf {
                    it.cle.isNotBlank() && it.cle.length <= 100 && it.nusah.length <= 20 &&
                        it.cle.none { c -> c == '\t' || c == '\n' } && it.nusah.none { c -> c == '\t' || c == '\n' } &&
                        it.section >= 0 && it.bloc >= 0
                }
            }
            val ici = marques(context)
            val reunies = (ici + entrantes.filter { e -> ici.none { it.memePlace(e) } }).take(MarquesPages.MAX)
            prefs(context).edit().putString("marques_pages", MarquesPages.encoder(reunies)).apply()
        }
    }

    /** Fusionne une sauvegarde. Renvoie le nombre de journées importées, ou null si le fichier est invalide. */
    fun importJson(context: Context, text: String): Int? {
        val root = runCatching { JSONObject(text) }.getOrNull() ?: return null
        if (root.optString("format") != "myhitbodedut") return null

        val merged = days(context).toMutableMap()
        var imported = 0
        root.optJSONObject("days")?.let { daysJson ->
            val demain = LocalDate.now().plusDays(1)
            for (date in daysJson.keys()) {
                val entry = daysJson.optJSONObject(date) ?: continue
                // Une date mal formée faisait tomber l'écran Journal à chaque
                // ouverture ; une date à venir n'a rien à faire dans un journal.
                val jour = dateValide(date) ?: continue
                if (!jour.isBefore(demain)) continue
                val incoming = DayRecord(
                    date,
                    entry.optInt("minutes", 0).coerceIn(0, 24 * 60),
                    entry.optString("note", "").take(NOTE_MAX),
                    readThemes(entry),
                    entry.optBoolean("note_seule", false)
                )
                val existing = merged[date]
                val avant = existing
                merged[date] = when {
                    existing == null -> incoming
                    // En cas de conflit on garde la séance la plus longue et la
                    // note non vide. Les sujets, eux, se réunissent : deux
                    // sauvegardes du même jour ont pu voir deux séances
                    // différentes, et en perdre une serait perdre le passé.
                    else -> DayRecord(
                        date,
                        maxOf(existing.minutes, incoming.minutes),
                        existing.note.ifBlank { incoming.note },
                        (existing.themes + incoming.themes).distinct(),
                        existing.noteSeule && incoming.noteSeule
                    )
                }
                // Seules les journées ajoutées ou modifiées comptent : réimporter le même fichier
                // n'annonce plus tout le journal (FDONNEES-11).
                if (merged[date] != avant) imported++
            }
        }
        writeDays(context, merged)
        importerAjouts(context, root, LocalDate.now().plusDays(1))

        root.optJSONObject("settings")?.let { settings ->
            // Chaque valeur est ramenée dans ce que l'écran permet : un
            // fichier modifié à la main ne doit pas laisser une durée nulle
            // ou une heure qui n'existe pas.
            val jour = 0 until 24 * 60
            setWindow(
                context,
                settings.optInt("window_start", windowStart(context)).takeIf { it in jour } ?: windowStart(context),
                settings.optInt("window_end", windowEnd(context)).takeIf { it in jour } ?: windowEnd(context)
            )
            setSnoozeMinutes(context, settings.optInt("snooze_minutes", snoozeMinutes(context)).coerceIn(1, 240))
            setTargetMinutes(
                context,
                settings.optInt("target_minutes", targetMinutes(context)).coerceIn(DureeSeance.MIN, DureeSeance.MAX)
            )
            if (settings.has("daily_goal_minutes")) {
                setDailyGoal(context, settings.optInt("daily_goal_minutes", 0).coerceIn(0, DureeSeance.MAX))
            }
            setShabbatMode(context, settings.optBoolean("pause_shabbat", shabbatMode(context)))
            // La région et son drapeau « choisie à la main » voyagent ensemble (FCALENDRIER-06).
            setInIsrael(
                context, settings.optBoolean("in_israel", inIsrael(context)),
                manuel = settings.optBoolean("in_israel_manuel", inIsraelManuel(context)),
            )
            setReminderEnabled(context, settings.optBoolean("reminder_enabled", reminderEnabled(context)))
            // Les heures de rappel : la liste si le fichier l'a, sinon l'heure
            // unique des anciennes sauvegardes. Écrite par setReminderTimes,
            // qu'on n'ignore plus quand une liste existait déjà.
            val heures = settings.optJSONArray("reminder_times")?.let { a ->
                (0 until a.length()).mapNotNull { i -> a.optInt(i, -1).takeIf { it in jour } }
            } ?: settings.optInt("reminder_minutes", -1).takeIf { it in jour }?.let { listOf(it) }
            // Douze heures au plus, comme le web (revue du 15/11) : 1 440 heures donnaient un rappel par minute.
            if (!heures.isNullOrEmpty()) setReminderTimes(context, heures.distinct().take(12))
            // Un prénom vide dans le fichier (export du site sans prénom) n'efface pas celui du téléphone (FDONNEES-11).
            settings.optString("first_name").takeIf { it.isNotBlank() }?.let { setFirstName(context, it) }
            if (settings.has("hide_countdown")) setHideCountdown(context, settings.optBoolean("hide_countdown"))
            if (settings.has("guided_hitbodedut")) {
                setGuidedHitbodedut(context, settings.optBoolean("guided_hitbodedut"))
            }
            setMusicEnabled(context, settings.optBoolean("music_enabled", musicEnabled(context)))
            setMusicVolume(context, settings.optInt("music_volume", musicVolume(context)))
            setMusicShuffle(context, settings.optBoolean("music_shuffle", musicShuffle(context)))
            settings.optString("music_track").takeIf { it.isNotBlank() && it.length <= 100 }
                ?.let { setMusicTrackId(context, it) }
            Adresse.parse(settings.optString("adresse"))?.let { setAdresse(context, it) }
            // Une clé absente garde le choix présent ; parse() seul le ramènerait au vert.
            settings.optString("apparence_mode").takeIf { it.isNotBlank() }
                ?.let { setModeApparence(context, Apparence.Mode.parse(it)) }
            settings.optString("apparence_fond").takeIf { it.isNotBlank() }
                ?.let { setFond(context, Apparence.Fond.parse(it)) }
            settings.optString("apparence_accent").takeIf { it.isNotBlank() }
                ?.let { setAccent(context, Apparence.Accent.parse(it)) }
            Nusah.entries.firstOrNull { it.cle == settings.optString("siddur_nusah") }?.let { setSiddurNusah(context, it) }
            // « NaN » se lit comme un nombre dans org.json : écarté (revue du 15/11).
            settings.optDouble("lecture_echelle", Double.NaN).takeIf { it.isFinite() }?.let {
                setLectureEchelle(context, it.toFloat().coerceIn(ReglagesLecture.MIN, ReglagesLecture.MAX))
            }
            PoliceHebraique.Police.entries.firstOrNull { it.cle == settings.optString("lecture_police") }?.let { setLecturePolice(context, it) }
            LanguesTexte.Mode.entries.firstOrNull { it.cle == settings.optString("lecture_langues") }?.let { setLectureLangues(context, it.cle) }
            if (settings.has("lecture_sombre")) setLectureSombre(context, settings.optBoolean("lecture_sombre"))
            if (settings.has("lecture_masquee")) setLectureMasquee(context, settings.optBoolean("lecture_masquee"))
            if (settings.has("lecture_ecran_allume")) setLectureEcranAllume(context, settings.optBoolean("lecture_ecran_allume", true))
        }
        root.optJSONArray("paused_dates")?.let { array ->
            val dates = pausedDates(context).toMutableSet()
            for (i in 0 until array.length()) dates.add(array.optString(i))
            prefs(context).edit().putStringSet(KEY_PAUSED_DATES, HashSet(dates.filter { dateValide(it) != null }.take(4000))).apply()
        }
        root.optJSONArray("blocked_apps")?.let { array ->
            val apps = blockedApps(context).toMutableSet()
            for (i in 0 until array.length()) apps.add(array.optString(i))
            setBlockedApps(context, apps.filter { it.isNotBlank() && it.length <= 255 }.take(500).toSet())
        }
        return imported
    }

    // --- Format -------------------------------------------------------------

    fun formatMinutes(minutes: Int): String =
        String.format(Locale.US, "%02d:%02d", (minutes / 60) % 24, minutes % 60)

    /** L'heure comme le téléphone l'écrit (24 h ou 12 h), pour l'affichage et pour les sélecteurs (FACCUEIL-26). */
    fun formatHeure(context: Context, minutes: Int): String {
        // En UTC, sur un jour fixe : le jour du passage à l'heure d'été, 02:30 n'existe pas dans le
        // fuseau du téléphone, et un calendrier du jour l'aurait affiché 03:30.
        val utc = java.util.TimeZone.getTimeZone("UTC")
        val c = java.util.Calendar.getInstance(utc).apply {
            clear(); set(1970, java.util.Calendar.JANUARY, 1, (minutes / 60) % 24, minutes % 60)
        }
        return android.text.format.DateFormat.getTimeFormat(context).apply { timeZone = utc }.format(c.time)
    }

    /**
     * « 20 min », « 1 h 30 » : les unités viennent des chaînes, pour suivre
     * la langue de l'interface. Écrites en dur, elles restaient françaises en
     * anglais et en hébreu (audit des traductions, 28/09).
     */
    fun formatDuration(context: Context, minutes: Int): String = when {
        minutes < 60 -> context.getString(R.string.duration_minutes, minutes)
        minutes % 60 == 0 -> context.getString(R.string.duration_hours, minutes / 60)
        else -> context.getString(R.string.duration_hours_minutes, minutes / 60, minutes % 60)
    }
}
