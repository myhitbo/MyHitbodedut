package com.myhitbodedut

import android.app.Activity
import android.os.SystemClock
import android.view.Choreographer
import android.view.View
import kotlin.math.hypot
import kotlin.math.pow

/**
 * Le défilement automatique des textes (16/11) : le texte monte tout seul, à la vitesse choisie,
 * pour lire un psaume ou une prière sans toucher l'écran.
 *
 * Dix vitesses, la troisième par défaut, gardées pour tous les écrans de lecture (Store). La
 * vitesse est en lignes plutôt qu'en pixels : elle suit la taille des lettres, pour qu'agrandir
 * le texte ne fasse pas lire plus vite. Les mêmes règles valent sur le site, le Nokia et l'iPhone.
 *
 * Il s'arrête de lui-même au bout du texte, quand on touche le texte, et quand l'écran s'en va.
 * Faire glisser le texte soi-même, vers le bas ou vers le haut, ne l'arrête pas (02/12) : il attend
 * sous le doigt, puis repart de là, à la même vitesse, dès que le texte s'est posé. Seul un toucher
 * sans glisser l'arrête ([GesteSurLeTexte]).
 *
 * L'écran reste allumé tant qu'il défile (vérification du 24/11) : par la vue qui défile elle-même
 * (keepScreenOn), sur tous les écrans de lecture. VeilleLecture ne suffisait pas : la halakha et les
 * hilloulot n'en ont pas, et elle ne fait rien quand « Garder l'écran allumé » est coupé ; le
 * téléphone s'éteignait alors au bout de trente secondes, en plein défilement. keepScreenOn s'ajoute
 * au drapeau de la fenêtre que pose VeilleLecture sans y toucher, et ne compte que pour une vue à
 * l'écran.
 */
class DefilementAuto(
    private val activite: Activity,
    private val defilement: View,
    /**
     * Où en est le texte, en pixels : ce qui change tant qu'il glisse (02/12). Une RecyclerView le donne par
     * computeVerticalScrollOffset (ReglagesLecture.installer) ; une vue qui défile, par scrollY.
     */
    private val position: () -> Int = { defilement.scrollY },
    /** Appelé quand il démarre ou s'arrête, quelle qu'en soit la raison. */
    private val surEtat: (actif: Boolean) -> Unit,
) {
    var actif = false
        private set

    private val densite = activite.resources.displayMetrics.density
    private val choreographe = Choreographer.getInstance()
    private var dernier = 0L
    private var reste = 0f
    private var dernierReveil = 0L

    /** Le doigt est sur le texte : le défilement attend qu'il se lève, sans avancer. */
    private var main = false
    /** Le doigt levé après un glissé : le texte file encore sur son élan ; le défilement attend qu'il se pose. */
    private val repos = Repos()

    private val image = Choreographer.FrameCallback { avancer() }
    private val attente = Runnable { avancer() }

    fun basculer() = if (actif) arreter() else demarrer()

    fun demarrer() {
        if (actif) return
        // Déjà au bout : rien à faire défiler.
        if (!defilement.canScrollVertically(1)) return
        actif = true
        dernier = 0L
        reste = 0f
        main = false
        repos.finir()
        dernierReveil = SystemClock.uptimeMillis()
        defilement.keepScreenOn = true
        surEtat(true)
        choreographe.postFrameCallback(image)
    }

    fun arreter() {
        if (!actif) return
        actif = false
        main = false
        repos.finir()
        choreographe.removeFrameCallback(image)
        defilement.removeCallbacks(attente)
        defilement.keepScreenOn = false
        surEtat(false)
    }

    /** Un doigt se pose sur le texte : le défilement attend qu'il se lève. */
    fun doigtPose() {
        if (!actif) return
        main = true
        repos.finir()
    }

    /**
     * Le doigt se lève. S'il a fait glisser le texte, le défilement reprend de là où le texte se pose ;
     * un simple toucher l'arrête.
     */
    fun doigtLeve(glisse: Boolean) {
        if (!actif || !main) return
        main = false
        if (glisse) repos.attendre(position()) else arreter()
    }

    private fun avancer() {
        if (!actif) return
        if (activite.isFinishing || activite.isDestroyed || !defilement.isAttachedToWindow) return arreter()
        val maintenant = SystemClock.uptimeMillis()
        // Écran parti, menu ouvert, autre fenêtre devant : en attente, sans avancer ni rattraper le temps.
        if (!activite.hasWindowFocus() || !defilement.isShown) {
            dernier = 0L
            defilement.postDelayed(attente, ATTENTE_MS)
            return
        }
        // Le doigt sur le texte, ou le texte encore lancé par lui : rien n'avance, le temps ne compte pas.
        if (main || repos.enCours && !repos.pose(position())) {
            dernier = 0L
            choreographe.postFrameCallback(image)
            return
        }
        if (dernier != 0L) {
            val ecoule = (maintenant - dernier).coerceAtMost(MAX_PAS_MS)
            val (pixels, nouveauReste) = pas(
                vitesse(Store.lectureDefilementVitesse(activite), Store.lectureEchelle(activite), densite), ecoule, reste,
            )
            reste = nouveauReste
            if (pixels > 0) defilement.scrollBy(0, pixels)
            if (!defilement.canScrollVertically(1)) return arreter()
        }
        dernier = maintenant
        // Défiler, c'est lire, même sans toucher l'écran : VeilleLecture repart pour dix minutes à chaque
        // minute de défilement, pour que l'écran reste allumé après l'arrêt, le temps de finir la page.
        if (maintenant - dernierReveil >= REVEIL_MS) {
            dernierReveil = maintenant
            activite.onUserInteraction()
        }
        choreographe.postFrameCallback(image)
    }

    companion object {
        const val MIN = 1
        const val MAX = 10
        const val DEFAUT = 3

        /** La première vitesse, en dp par seconde à la taille de base ; chaque vitesse va 1,4 fois plus vite. */
        const val BASE_DP = 6f
        const val RAISON = 1.4f

        private const val ATTENTE_MS = 250L
        private const val MAX_PAS_MS = 100L
        private const val REVEIL_MS = 60_000L

        /** Le texte n'a plus bougé depuis ce nombre d'images : l'élan du glissé est fini. */
        const val IMAGES_AU_REPOS = 6

        /** La vitesse [niveau] (1 à 10) en pixels par seconde, pour cette taille de lettres et cet écran. */
        fun vitesse(niveau: Int, echelle: Float, densite: Float): Float =
            BASE_DP * RAISON.pow(niveau.coerceIn(MIN, MAX) - 1) * echelle * densite

        /**
         * Les pixels entiers à défiler pour [ecouleMs] millisecondes, et la fraction gardée pour la fois
         * suivante : sans elle, les vitesses lentes (quelques pixels par seconde, 60 images par seconde)
         * ne bougeraient jamais.
         */
        fun pas(pixelsParSeconde: Float, ecouleMs: Long, reste: Float): Pair<Int, Float> {
            val total = reste + pixelsParSeconde * ecouleMs / 1000f
            val entiers = total.toInt()
            return entiers to (total - entiers)
        }
    }
}

/**
 * Un doigt sur le texte pendant le défilement automatique (02/12) : a-t-il fait glisser le texte, ou
 * seulement touché ? Au-delà du seuil du système (le « touch slop »), c'est un glissé : le défilement
 * reprend ensuite. En deçà, c'est un toucher : il s'arrête. Un deuxième doigt (écarter, pincer) ne
 * compte jamais pour un toucher.
 */
class GesteSurLeTexte(private val seuil: Float) {
    private var x0 = 0f
    private var y0 = 0f
    private var surLeTexte = false
    private var glisse = false

    /** Un nouveau geste commence : rien n'est encore sur le texte. */
    fun oublier() {
        surLeTexte = false
        glisse = false
    }

    /** Le doigt s'est posé sur le texte, ici. */
    fun pose(x: Float, y: Float) {
        x0 = x
        y0 = y
        surLeTexte = true
        glisse = false
    }

    fun bouge(x: Float, y: Float) {
        if (surLeTexte && !glisse && hypot(x - x0, y - y0) > seuil) glisse = true
    }

    fun autreDoigt() {
        if (surLeTexte) glisse = true
    }

    /** Le doigt se lève : vrai s'il a glissé, faux s'il a seulement touché, null s'il n'était pas sur le texte. */
    fun leve(): Boolean? {
        if (!surLeTexte) return null
        surLeTexte = false
        return glisse
    }
}

/**
 * L'élan d'un glissé (02/12) : le doigt levé, le texte file encore un moment. Il est posé quand sa
 * position n'a plus changé depuis [DefilementAuto.IMAGES_AU_REPOS] images.
 */
class Repos {
    var enCours = false
        private set
    private var derniere = 0
    private var images = 0

    fun attendre(position: Int) {
        enCours = true
        derniere = position
        images = 0
    }

    fun finir() {
        enCours = false
    }

    /** Une image de plus, le texte à [position] : vrai quand il s'est posé (l'attente est alors finie). */
    fun pose(position: Int): Boolean {
        if (!enCours) return true
        if (position != derniere) {
            derniere = position
            images = 0
            return false
        }
        images++
        if (images < DefilementAuto.IMAGES_AU_REPOS) return false
        enCours = false
        return true
    }
}
