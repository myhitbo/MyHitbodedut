package com.myhitbodedut

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.time.LocalDate

/**
 * L'onglet Zmanim (demande du 10/10) : la date hébraïque du jour, ce qu'elle
 * change aux prières, les boutons halakha, hilloulot et calendrier, l'accès
 * aux zmanim en vol (28/10, VolActivity) et à la boussole de Jérusalem
 * (BoussoleActivity), puis tous les horaires de la
 * journée, chacun avec sa méthode (ZMANIM.md) ; ensuite
 * Birkat haLevana, la hilloula et la halakha du jour (14/10). Le lieu se choisit sur le
 * bandeau ; l'allumage des bougies, en bas de page.
 */
class ZmanimActivity : AppCompatActivity() {

    private val choixLieu = ChoixLieu(this) { afficher() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_zmanim)
        findViewById<TextView>(R.id.zmanim_lieu).setOnClickListener { choixLieu.montrer() }
    }

    override fun onResume() {
        super.onResume()
        // Le jour a pu changer, et le lieu avec les réglages ; la position du téléphone se reprend
        // sans bruit (28/10 ; approximative depuis le 31/10, ChoixLieu).
        afficher()
        choixLieu.rafraichir()
        // Installation neuve, aucun lieu (version Play du 01/12) : la position est demandée une fois,
        // à la première ouverture ; refusée, le bouton et la liste des villes restent.
        if (Store.lieuZmanim(this) == null && !Store.positionProposee(this)) {
            Store.setPositionProposee(this)
            choixLieu.maPosition()
        }
    }

    private fun afficher() {
        val israel = Store.inIsrael(this)
        val lieu = Store.lieuZmanim(this)
        // Sans lieu, la grande carte « Choisir le lieu » suffit : pas de seconde pastille dans le bandeau (29/10).
        findViewById<TextView>(R.id.zmanim_lieu).apply {
            visibility = if (lieu == null) View.GONE else View.VISIBLE
            if (lieu != null) text = getString(R.string.zmanim_lieu_detail, lieu.nom, getString(if (israel) R.string.region_israel else R.string.region_diaspora))
        }
        val aujourdhui = LocalDate.now()
        val contenu = findViewById<LinearLayout>(R.id.zmanim_contenu)
        contenu.removeAllViews()
        // Le jour seul, puis trois boutons, puis les horaires (14/10, « trop de choses avant les זמנים ») :
        // Levana, hilloula et halakha viennent après, chacune masquable dans les réglages.
        contenu.addView(VueJour.carteJour(this, aujourdhui, israel, complet = false))
        // Audit du 16/11 : le statut Israël ou diaspora suit la résidence. Un lieu de l'autre région
        // ne le change pas : il pose la question, et le Yom tov chéni d'un voyageur a sa note.
        Store.regionProposee(this)?.let { proposee -> contenu.addView(questionRegion(proposee)) }
        if (lieu != null) {
            JourAffiche.noteYomTovCheni(aujourdhui, israel, TerritoireIsrael.contient(lieu.latitude, lieu.longitude), Store.siddurNusah(this).cle)
                ?.let { noteYtc(it) }
                ?.let { contenu.addView(VueJour.texte(this, getString(it), 13f, R.color.brand, haut = 8).apply { setPadding(dp(16), 0, dp(16), 0) }) }
            // Japon, Nouvelle-Zélande, Australie orientale, Hawaï… : la ligne de date halakhique est discutée.
            if (JourAffiche.ligneDateDiscutee(lieu.longitude)) {
                contenu.addView(VueJour.texte(this, getString(R.string.ligne_date_discutee), 13f, R.color.muted, haut = 8).apply { setPadding(dp(16), 0, dp(16), 0) })
            }
        }
        // Après la sortie des étoiles du lieu, le jour hébreu a déjà changé (la vignette le dit) : la ligne aussi (FCALENDRIER-13).
        if (lieu != null) {
            val maintenantLieu = java.time.ZonedDateTime.now(runCatching { java.time.ZoneId.of(lieu.fuseau) }.getOrDefault(java.time.ZoneId.systemDefault()))
            val tset = Zmanim.jour(lieu, maintenantLieu.toLocalDate(), Store.siddurNusah(this).cle).firstOrNull { it.cle == "tset" }?.local
            val affiche = ZmanimVignette.jourHebreuAffiche(maintenantLieu, tset)
            // Comparée au jour de la carte (celui du téléphone) : rien quand la carte dit déjà ce jour-là.
            if (affiche.isAfter(aujourdhui)) {
                val suivant = CalendrierJuif.jour(affiche, israel, Store.mukafChoma(this)).dateHebraique
                contenu.addView(VueJour.texte(this, getString(R.string.zmanim_depuis_tset, suivant), 14f, R.color.brand, gras = true, haut = 8)
                    .apply { setPadding(dp(16), 0, dp(16), 0) })
            }
        }
        contenu.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                .apply { setMargins(dp(16), dp(12), dp(16), 0) }
            addView(bouton(R.string.zmanim_bouton_halakha, 0) { VueJour.ouvrirHalakha(this@ZmanimActivity, aujourdhui) })
            addView(bouton(R.string.zmanim_bouton_hilloulot, 8) {
                startActivity(Intent(this@ZmanimActivity, HilloulotActivity::class.java).putExtra(HilloulotActivity.EXTRA_DATE, aujourdhui.toString()))
            })
            addView(bouton(R.string.zmanim_calendrier, 8) { startActivity(Intent(this@ZmanimActivity, CalendrierActivity::class.java)) })
        })
        // Le vol et la boussole rejoignent les boutons (29/10) : les horaires du jour passent avant.
        contenu.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                .apply { setMargins(dp(16), dp(8), dp(16), 0) }
            addView(bouton(R.string.zmanim_bouton_vol, 0, "✈") { startActivity(Intent(this@ZmanimActivity, VolActivity::class.java)) })
            addView(bouton(R.string.zmanim_bouton_boussole, 8, "🧭") { startActivity(Intent(this@ZmanimActivity, BoussoleActivity::class.java)) })
        })
        contenu.addView(VueJour.horaires(this, aujourdhui, israel, maPosition = { choixLieu.maPosition() }) { choixLieu.montrer() })
        VueJour.sousHoraires(this, aujourdhui, israel).forEach { contenu.addView(it) }
        contenu.addView(VueJour.carte(this).apply {
            addView(VueJour.texte(this@ZmanimActivity, getString(R.string.reglage_allumage), 15f, R.color.ink))
            addView(VueJour.texte(this@ZmanimActivity, libelleAllumage(Store.allumage(this@ZmanimActivity)),
                13f, R.color.muted, haut = 2))
            // À Jérusalem, l'usage du rite est proposé, jamais imposé : 40 min hors Edot, 20 min
            // pour les Edot (audit du 16/11, JourAffiche.propositionAllumage).
            JourAffiche.propositionAllumage(Store.siddurNusah(this@ZmanimActivity).cle, Store.mukafChoma(this@ZmanimActivity),
                Store.allumage(this@ZmanimActivity))?.let { cle ->
                val res = if (cle == "reglage_allumage_proposition_edot") R.string.reglage_allumage_proposition_edot else R.string.reglage_allumage_proposition
                addView(VueJour.texte(this@ZmanimActivity, getString(res), 13f, R.color.brand, haut = 2))
            }
            foreground = Apparence.effetToucher(this@ZmanimActivity)
            setOnClickListener { choisirAllumage() }
        })
        // Ta'hanoun en fin de Tichri : au choix en Sfard seulement.
        if (Store.siddurNusah(this).cle == "sefard") {
            contenu.addView(VueJour.carte(this).apply {
                addView(VueJour.texte(this@ZmanimActivity, getString(R.string.reglage_tahanoun_tichri), 15f, R.color.ink))
                addView(VueJour.texte(this@ZmanimActivity, getString(if (Store.sansTahanounFinTichri(this@ZmanimActivity))
                    R.string.reglage_tahanoun_tichri_sans else R.string.reglage_tahanoun_tichri_dit), 13f, R.color.muted, haut = 2))
                foreground = Apparence.effetToucher(this@ZmanimActivity)
                setOnClickListener { choisirTahanounTichri() }
            })
        }
        // « Pas de Ta'hanoun aujourd'hui » (audit du 16/11 ; Choul'han Aroukh O.H. 131:4) : maison en deuil, brit
        // mila, 'hatan. Un interrupteur pour ce jour seulement ; le lendemain, il est de nouveau éteint.
        contenu.addView(VueJour.carte(this).apply {
            val sans = Store.sansTahanounLe(this@ZmanimActivity, aujourdhui)
            addView(VueJour.texte(this@ZmanimActivity, getString(R.string.reglage_sans_tahanoun_jour), 15f, R.color.ink))
            addView(VueJour.texte(this@ZmanimActivity, getString(if (sans) R.string.reglage_sans_tahanoun_jour_oui
                else R.string.reglage_sans_tahanoun_jour_non), 13f, R.color.muted, haut = 2))
            foreground = Apparence.effetToucher(this@ZmanimActivity)
            setOnClickListener {
                Store.setSansTahanounLe(this@ZmanimActivity, aujourdhui, !sans)
                afficher()
            }
        })
        contenu.addView(VueJour.pied(this))
    }

    private fun choisirAllumage() {
        val options = Zmanim.ALLUMAGES
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.reglage_allumage)
            .setSingleChoiceItems(options.map { libelleAllumage(it) }.toTypedArray(),
                options.indexOf(Store.allumage(this))) { d, i ->
                Store.setAllumage(this, options[i])
                d.dismiss()
                afficher()
            }
            .show()
    }

    /** « 40 min avant la chki'a · coutume de Jérusalem », quand Jérusalem est choisie. */
    private fun libelleAllumage(minutes: Int): String =
        if (JourAffiche.coutumeJerusalem(Store.siddurNusah(this).cle, Store.mukafChoma(this), minutes)) getString(R.string.reglage_allumage_jerusalem, minutes)
        else getString(R.string.reglage_allumage_valeur, minutes)

    private fun choisirTahanounTichri() {
        val sans = Store.sansTahanounFinTichri(this)
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.reglage_tahanoun_tichri)
            .setSingleChoiceItems(arrayOf(getString(R.string.reglage_tahanoun_tichri_dit), getString(R.string.reglage_tahanoun_tichri_sans)),
                if (sans) 1 else 0) { d, i ->
                Store.setSansTahanounFinTichriSfard(this, i == 1)
                d.dismiss()
                afficher()
            }
            .show()
    }

    /** Un des boutons sous la carte du jour : même largeur, texte sur deux lignes au besoin ; une icône devant, au choix. */
    private fun bouton(texte: Int, marge: Int, icone: String? = null, action: () -> Unit) =
        MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
            text = icone?.let { "$it  ${getString(texte)}" } ?: getString(texte)
            // Un mot seul (« Calendrier ») tient sur une ligne, réduit s'il le faut, plutôt
            // que d'être coupé en deux (petit écran, texte agrandi ; 15/10).
            maxLines = if (icone != null) 1 else text.trim().split(" ").size.coerceAtMost(2)
            letterSpacing = 0f
            androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                this, 9, 14, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
            setPadding(dp(4), paddingTop, dp(4), paddingBottom)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(marge) }
            setOnClickListener { action() }
        }

    private fun noteYtc(cle: String): Int = when (cle) {
        "note_ytc_ben_israel" -> R.string.note_ytc_ben_israel
        "note_ytc_ben_houl_ashkenaz" -> R.string.note_ytc_ben_houl_ashkenaz
        else -> R.string.note_ytc_ben_houl
    }

    /** La question du statut (audit du 16/11) : le lieu dit l'autre région ; seule la réponse change le statut. */
    private fun questionRegion(proposee: Boolean): View = VueJour.carte(this).apply {
        addView(VueJour.texte(this@ZmanimActivity, getString(if (proposee) R.string.region_proposee_israel else R.string.region_proposee_diaspora),
            14f, R.color.ink))
        addView(LinearLayout(this@ZmanimActivity).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                .apply { topMargin = dp(8) }
            addView(bouton(if (proposee) R.string.region_proposee_israel_oui else R.string.region_proposee_diaspora_oui, 0) {
                Store.setInIsrael(this@ZmanimActivity, proposee, manuel = true)
                afficher()
            })
            addView(bouton(R.string.region_proposee_garder, 8) {
                Store.setInIsrael(this@ZmanimActivity, Store.inIsrael(this@ZmanimActivity), manuel = true)
                afficher()
            })
        })
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
