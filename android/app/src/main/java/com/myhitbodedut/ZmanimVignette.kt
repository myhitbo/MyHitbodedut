package com.myhitbodedut

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

/**
 * Les trois vignettes des zmanim (demande du 28/10 : « trois différentes, trois
 * tailles, très classe ») sur un même fond de nuit verte :
 * - petite (2 × 2) : la prière du moment, l'heure où elle se ferme, une jauge ;
 * - moyenne (4 × 2) : la même, le temps qui reste, la série, les trois zmanim à venir ;
 * - grande (4 × 4) : la même et la journée entière, le prochain zman en évidence.
 * La date hébraïque et la fête du jour, ou la paracha de la semaine, en tête ; elles changent à la
 * sortie des étoiles du lieu, comme le jour hébreu (02/11).
 */
object ZmanimVignette {

    enum class Taille(val layout: Int) { PETITE(R.layout.widget_zmanim_petit), MOYENNE(R.layout.widget_zmanim), GRANDE(R.layout.widget_zmanim_grand) }

    /** La journée telle que la grande vignette la montre, dans l'ordre. */
    val JOURNEE = listOf("alot", "netz", "szks_gra", "szt_gra", "chatsot", "minha_gedola", "plag", "chkia", "tset")

    private val NOMS = mapOf(
        "alot" to R.string.zman_alot, "netz" to R.string.zman_netz, "szks_gra" to R.string.zman_szks_gra,
        "szt_gra" to R.string.zman_szt_gra, "chatsot" to R.string.zman_chatsot, "minha_gedola" to R.string.zman_minha_gedola,
        "plag" to R.string.zman_plag, "chkia" to R.string.zman_chkia, "tset" to R.string.zman_tset,
    )
    private val LIGNES = listOf(R.id.wv_r0, R.id.wv_r1, R.id.wv_r2, R.id.wv_r3, R.id.wv_r4, R.id.wv_r5, R.id.wv_r6, R.id.wv_r7, R.id.wv_r8)
    private val LIBELLES = listOf(R.id.wv_l0, R.id.wv_l1, R.id.wv_l2, R.id.wv_l3, R.id.wv_l4, R.id.wv_l5, R.id.wv_l6, R.id.wv_l7, R.id.wv_l8)
    private val HEURES = listOf(R.id.wv_t0, R.id.wv_t1, R.id.wv_t2, R.id.wv_t3, R.id.wv_t4, R.id.wv_t5, R.id.wv_t6, R.id.wv_t7, R.id.wv_t8)
    private val PROCHAINS = listOf(R.id.wv_pl0 to R.id.wv_pt0, R.id.wv_pl1 to R.id.wv_pt1, R.id.wv_pl2 to R.id.wv_pt2)

    private val FORT = 0xF2FFFFFF.toInt()
    private const val PASSE = 0x59FFFFFF
    private val MENTHE = 0xFF9FE3CC.toInt()
    private val HEURE = DateTimeFormatter.ofPattern("HH:mm")

    /**
     * Où commence la fenêtre de la prière du moment, pour la jauge : l'aube, min'ha guedola (13/11,
     * FVOL-05 : la fin de Cha'harit avant, quand Min'ha s'affichait dès ce moment), la chki'a.
     */
    fun debut(priere: String, horaires: Map<String, ZonedDateTime?>): ZonedDateTime? = when (priere) {
        // Sans aube (Londres, Berlin, Moscou autour du solstice, FCALENDRIER-08) : comme ZmanimWidget.prochaine.
        "chaharit" -> horaires["alot"] ?: horaires["misheyakir"] ?: horaires["netz"]
        "minha" -> horaires["minha_gedola"] ?: horaires["szt_gra"]
        else -> horaires["chkia"]
    }

    /**
     * La date civile dont la vignette montre le jour hébreu : celle du lieu, ou le lendemain une fois
     * la sortie des étoiles passée — le jour hébreu commence le soir (02/11).
     */
    fun jourHebreuAffiche(maintenant: ZonedDateTime, tset: ZonedDateTime?): LocalDate =
        if (tset != null && !maintenant.isBefore(tset)) maintenant.toLocalDate().plusDays(1) else maintenant.toLocalDate()

    /**
     * Le libellé de la fête du jour pour la pastille, ou null un jour ordinaire. Les clés du
     * calendrier sont nues (« hanouka ») et celles de la table préfixées (« fete_hanouka ») :
     * sans le préfixe, la pastille n'affichait jamais la fête (13/11, TMECA-01).
     */
    fun libelleFete(jour: CalendrierJuif.Jour): Int? = jour.fetes.firstNotNullOfOrNull { Libelles.res("fete_$it") }

    /** La part écoulée de la fenêtre, de 0 à 1000 ; 0 sans bornes. */
    fun ecoule(debut: ZonedDateTime?, fin: ZonedDateTime?, maintenant: ZonedDateTime): Int {
        if (debut == null || fin == null || !fin.isAfter(debut)) return 0
        val total = Duration.between(debut, fin).seconds.toDouble()
        return (Duration.between(debut, maintenant).seconds / total * 1000).toInt().coerceIn(0, 1000)
    }

    fun vues(context: Context, taille: Taille): RemoteViews {
        val v = RemoteViews(context.packageName, taille.layout)
        v.setOnClickPendingIntent(R.id.wv_corps, PendingIntent.getActivity(context, 160 + taille.ordinal,
            Intent(context, ZmanimActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
        val israel = Store.inIsrael(context)
        // Le jour hébreu commence à la sortie des étoiles du lieu (02/11), pas à minuit : le vendredi
        // soir, la vignette dit déjà Chabbat. Sans lieu, pas de tsét connu : minuit.
        val lieuDate = Store.lieuZmanim(context)
        val maintenantLieu = ZonedDateTime.now(lieuDate?.fuseau?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: ZoneId.systemDefault())
        val tset = lieuDate?.let { l -> Zmanim.jour(l, maintenantLieu.toLocalDate(), Store.siddurNusah(context).cle).firstOrNull { it.cle == "tset" }?.local }
        val aujourdhui = jourHebreuAffiche(maintenantLieu, tset)
        // À Jérusalem, Pourim est le 15 Adar : la pastille nomme la fête comme le calendrier (13/11).
        val jour = CalendrierJuif.jour(aujourdhui, israel, Store.mukafChoma(context))
        v.setTextViewText(R.id.wv_date, jour.dateHebraique)
        // La fête du jour, sinon la paracha de la semaine.
        val fete = libelleFete(jour)?.let { context.getString(it) }
        val paracha = CalendrierJuif.jour(aujourdhui.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY)), israel).paracha
            ?.let { context.getString(R.string.widget_paracha, it) }
        val pastille = fete ?: paracha
        v.setViewVisibility(R.id.wv_pastille, if (pastille != null) View.VISIBLE else View.GONE)
        v.setTextViewText(R.id.wv_pastille, pastille ?: "")
        if (taille != Taille.PETITE) {
            val serie = Store.streak(context)
            v.setTextViewText(R.id.wv_serie, context.resources.getQuantityString(R.plurals.widget_zmanim_serie, serie, serie))
        }

        val lieu = Store.lieuZmanim(context)
        if (lieu == null) {
            v.setTextViewText(R.id.wv_priere, context.getString(R.string.zmanim_choisir_lieu))
            v.setTextViewText(R.id.wv_limite, "")
            v.setTextViewText(R.id.wv_reste, "")
            v.setViewVisibility(R.id.wv_jauge, View.GONE)
            return v
        }
        val zone = runCatching { ZoneId.of(lieu.fuseau) }.getOrDefault(ZoneId.systemDefault())
        val maintenant = ZonedDateTime.now(zone)
        val horaires = Zmanim.jour(lieu, maintenant.toLocalDate(), Store.siddurNusah(context).cle).associate { it.cle to it.local }
        val moment = ZmanimWidget.prochaine(horaires, maintenant)
        val priere = moment.priere
        // Pas encore ouverte (13/11, FVOL-05) : « dès 12:05 », sans jauge ni temps restant.
        val limite = moment.limite.takeIf { moment.debut == null }
        v.setTextViewText(R.id.wv_priere, context.getString(when (priere) {
            "chaharit" -> R.string.widget_zmanim_chaharit; "minha" -> R.string.widget_zmanim_minha; else -> R.string.widget_zmanim_arvit
        }))
        v.setTextViewText(R.id.wv_limite, moment.debut?.let { context.getString(R.string.widget_des, it.format(HEURE)) }
            ?: limite?.let { context.getString(R.string.widget_jusqua, it.format(HEURE)) } ?: "")
        // La journée : aujourd'hui, ou demain une fois la nuit tombée.
        var journee = JOURNEE.mapNotNull { k -> horaires[k]?.let { k to it } }
        if (journee.none { it.second.isAfter(maintenant) }) {
            val demain = Zmanim.jour(lieu, maintenant.toLocalDate().plusDays(1), Store.siddurNusah(context).cle).associate { it.cle to it.local }
            journee = JOURNEE.mapNotNull { k -> demain[k]?.let { k to it } }
        }
        val prochain = journee.indexOfFirst { it.second.isAfter(maintenant) }

        // Moyenne et grande : la jauge et « il reste » vont au prochain zman, en évidence dessous (01/12) :
        // à 8:22, jusqu'au sof zman Chema de 8:54, plus jusqu'à la fin de Cha'harit à 9:45. La jauge part
        // du zman d'avant (la nuit : la sortie des étoiles). La petite, sans liste, garde la prière.
        // La petite, quand la prière n'a pas de limite (Arvit après 'hatsot layla) : jauge, heure et
        // « il reste » allaient vides, seul « Arvit » restait (version Play du 01/12). Elle suit alors
        // le prochain zman, comme les deux autres.
        val sansLimite = taille == Taille.PETITE && limite == null && moment.debut == null
        val versZman = taille != Taille.PETITE || sansLimite
        val cible = if (versZman) journee.getOrNull(prochain)?.second else limite
        val depart = if (!versZman) debut(priere, horaires) else journee.getOrNull(prochain - 1)?.second
            ?: JOURNEE.mapNotNull { horaires[it] }.filter { !it.isAfter(maintenant) }.maxOrNull()
            ?: horaires["tset"]?.minusDays(1)
        v.setViewVisibility(R.id.wv_jauge, if (cible != null) View.VISIBLE else View.GONE)
        v.setProgressBar(R.id.wv_jauge, 1000, ecoule(depart, cible, maintenant), false)
        // Vers un zman, « il reste » le nomme (01/12) : « Arvit » puis « il reste 4:26 » se lisait comme
        // le temps restant pour Arvit, alors qu'il comptait jusqu'à l'aube.
        val nomCible = if (versZman) journee.getOrNull(prochain)?.first?.let { context.getString(NOMS.getValue(it)) + " · " } else null
        v.setTextViewText(R.id.wv_reste, cible?.let {
            val m = Duration.between(maintenant, it).toMinutes().coerceAtLeast(0)
            nomCible.orEmpty() + context.getString(R.string.widget_reste, String.format(java.util.Locale.ROOT, "%d:%02d", m / 60, m % 60))
        } ?: "")
        if (sansLimite) journee.getOrNull(prochain)?.let { v.setTextViewText(R.id.wv_limite, it.second.format(HEURE)) }
        when (taille) {
            Taille.MOYENNE -> PROCHAINS.forEachIndexed { k, (l, t) ->
                val z = journee.getOrNull(prochain + k)
                v.setTextViewText(l, z?.let { context.getString(NOMS.getValue(it.first)) } ?: "")
                v.setTextViewText(t, z?.second?.format(HEURE) ?: "")
                v.setTextColor(t, if (k == 0) MENTHE else FORT)
            }
            Taille.GRANDE -> LIGNES.indices.forEach { k ->
                val z = journee.getOrNull(k)
                v.setViewVisibility(LIGNES[k], if (z != null) View.VISIBLE else View.INVISIBLE)
                if (z == null) return@forEach
                v.setTextViewText(LIBELLES[k], context.getString(NOMS.getValue(z.first)))
                v.setTextViewText(HEURES[k], z.second.format(HEURE))
                val passe = !z.second.isAfter(maintenant)
                v.setTextColor(LIBELLES[k], if (k == prochain) MENTHE else if (passe) PASSE else 0xA6FFFFFF.toInt())
                v.setTextColor(HEURES[k], if (k == prochain) MENTHE else if (passe) PASSE else FORT)
                v.setInt(LIGNES[k], "setBackgroundResource", if (k == prochain) R.drawable.bg_widget_ligne_active else 0)
            }
            Taille.PETITE -> Unit
        }
        return v
    }

    /**
     * Étirée, une vignette garde sa disposition (01/12 : la petite agrandie restait une petite, avec un
     * grand vide). Depuis Android 12, chacune suit sa taille réelle : petite, puis moyenne dès 250 dp
     * de large, puis grande dès 250 dp de haut. Avant, la disposition de la vignette posée.
     */
    fun adaptees(context: Context, taille: Taille): RemoteViews =
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) RemoteViews(mapOf(
            android.util.SizeF(110f, 110f) to vues(context, Taille.PETITE),
            android.util.SizeF(250f, 110f) to vues(context, Taille.MOYENNE),
            android.util.SizeF(250f, 250f) to vues(context, Taille.GRANDE),
        )) else vues(context, taille)

    /** Toutes les vignettes posées, des trois tailles ; puis le prochain changement programmé. */
    fun rafraichir(context: Context) {
        // Null sur un appareil sans vignettes (Chromebook, Android Go) : l'accueil, qui appelle ceci à
        // chaque retour, tombait. StreakWidget et BoussoleWidget s'en gardaient déjà (relecture du 23/11).
        val manager = AppWidgetManager.getInstance(context) ?: return
        val c = LangueApp.envelopper(context)
        var posees = 0
        for ((classe, taille) in listOf(ZmanimPetitWidget::class.java to Taille.PETITE, ZmanimWidget::class.java to Taille.MOYENNE,
            ZmanimGrandWidget::class.java to Taille.GRANDE)) {
            val ids = manager.getAppWidgetIds(ComponentName(context, classe))
            posees += ids.size
            if (ids.isEmpty()) continue
            val rv = adaptees(c, taille)
            ids.forEach { manager.updateAppWidget(it, rv) }
        }
        programmer(context, posees > 0)
    }

    /** Au plus tard, la vignette se redessine toutes les dix minutes : le temps qui reste et la jauge. */
    private const val PAS_MAX_MINUTES = 10L

    /**
     * Le prochain instant où la vignette change (02/11) : un zman d'aujourd'hui ou de demain — la
     * fin de Cha'harit, la chki'a, minuit de la nuit… —, minuit (la date en tête), et au plus tard
     * dans dix minutes. Avant, seule la mise à jour d'Android toutes les demi-heures la redessinait :
     * « Cha'harit jusqu'à 9:12 » restait affiché à 9:40.
     */
    fun prochainChangement(
        horaires: Collection<ZonedDateTime?>,
        maintenant: ZonedDateTime,
        minuitTelephone: ZonedDateTime? = null,
    ): ZonedDateTime {
        val minuitLieu = maintenant.toLocalDate().plusDays(1).atStartOfDay(maintenant.zone)
        return (horaires.filterNotNull() + listOfNotNull(minuitLieu, minuitTelephone, maintenant.plusMinutes(PAS_MAX_MINUTES)))
            .filter { it.isAfter(maintenant) }
            .minByOrNull { it.toInstant() }!!
    }

    private fun tic(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context, 165, Intent(context, ZmanimTic::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    /**
     * Une alarme non réveillante : écran éteint, rien ne se passe ; au rallumage, la vignette est
     * redessinée aussitôt. Sans l'autorisation des alarmes exactes, qu'on ne demande pas pour une
     * vignette, Android 14 ne promet l'alarme qu'à dix minutes près : c'est le retard maximal.
     */
    private fun programmer(context: Context, posees: Boolean) {
        val alarmes = context.getSystemService(Context.ALARM_SERVICE) as? android.app.AlarmManager ?: return
        val pending = tic(context)
        alarmes.cancel(pending)
        if (!posees) return
        val lieu = Store.lieuZmanim(context)
        val zone = lieu?.fuseau?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: ZoneId.systemDefault()
        val maintenant = ZonedDateTime.now(zone)
        val horaires = lieu?.let { l ->
            (Zmanim.jour(l, maintenant.toLocalDate(), Store.siddurNusah(context).cle) + Zmanim.jour(l, maintenant.toLocalDate().plusDays(1), Store.siddurNusah(context).cle)).map { it.local }
        }.orEmpty()
        val minuitTelephone = LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault())
        val quand = prochainChangement(horaires, maintenant, minuitTelephone)
        runCatching { alarmes.setWindow(android.app.AlarmManager.RTC, quand.toInstant().toEpochMilli(), 60_000L, pending) }
    }
}

/**
 * Le prochain changement des vignettes des zmanim est arrivé (ZmanimVignette.programmer). Toutes
 * les dix minutes au plus : les zmanim de deux jours et l'image de la boussole se calculent hors
 * du fil principal (15/11, EnFond), pour ne pas retarder l'écran ouvert.
 */
class ZmanimTic : android.content.BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = EnFond.recevoir(this) { ZmanimWidget.refresh(context) }
}

class ZmanimPetitWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        // Toutes les tailles, et le prochain changement reprogrammé (02/11) ; hors du fil principal (15/11).
        EnFond.recevoir(this) { ZmanimVignette.rafraichir(context) }
    }
}

class ZmanimGrandWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        // Toutes les tailles, et le prochain changement reprogrammé (02/11) ; hors du fil principal (15/11).
        EnFond.recevoir(this) { ZmanimVignette.rafraichir(context) }
    }
}
