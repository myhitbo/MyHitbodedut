// Captures d'écran du site construit, dans un navigateur, à la taille d'un
// iPhone. Échoue sur toute erreur de la page (console, exception, requête
// hors du site) : l'application promet que rien ne quitte le téléphone.
//
//   node web/test/captures.mjs [chromium|webkit] [dossier de sortie]
//
// Le site doit être construit (node web/build.mjs).

import { mkdirSync } from 'node:fs';
import { createRequire } from 'node:module';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { demarreServeur } from '../tools/serveur.mjs';

const ICI = dirname(fileURLToPath(import.meta.url));
const moteur = process.argv[2] || 'chromium';
const SORTIE = process.argv[3] || join(ICI, '..', 'captures');
// LARGEUR=320 : le plus petit téléphone courant (iPhone SE 1re génération), 15/10.
const LARGEUR = Number(process.env.LARGEUR) || 390;
const HAUTEUR = LARGEUR < 390 ? 568 : 844;
mkdirSync(SORTIE, { recursive: true });

const require = createRequire(import.meta.url);
const pw = require(process.env.PLAYWRIGHT_MODULE || 'playwright');

const serveur = await demarreServeur();
const base = `http://127.0.0.1:${serveur.address().port}/`;

const options = moteur === 'chromium' && process.env.CHROMIUM_PATH ? { executablePath: process.env.CHROMIUM_PATH } : {};
const navigateur = await pw[moteur].launch(options);
const erreurs = [];

// Une semaine connue : deux séances faites, dimanche 27 et lundi 28/09/2026.
const DONNEES = {
  'myhitbodedut-journal': JSON.stringify({ days: { '2026-09-27': { minutes: 20, note: '' }, '2026-09-28': { minutes: 60, note: '' } } }),
};
const MAINTENANT = new Date('2026-09-29T09:00:00').getTime();

async function capture(nom, { langue, mode = 'clair', fond = 'vert', accent = 'vert', prenom = '', ecran = '', onglet = null, adresse = null, actions = null, calme = false, extra = {}, heure = null }) {
  if (process.env.SEUL && !nom.startsWith(process.env.SEUL)) return;
  const contexte = await navigateur.newContext({
    viewport: { width: LARGEUR, height: HAUTEUR }, deviceScaleFactor: 2, colorScheme: mode === 'sombre' ? 'dark' : 'light',
    serviceWorkers: 'block',
    // « calme » : le téléphone demande moins d'animations. La danse du bravo
    // s'arrête alors, comme sur Android ; sous WebKit, la capture d'un écran
    // qui danse n'aboutit pas.
    reducedMotion: calme ? 'reduce' : 'no-preference',
  });
  const page = await contexte.newPage();
  page.on('console', (m) => { if (m.type() === 'error') erreurs.push(`${nom} : ${m.text()}`); });
  page.on('pageerror', (e) => erreurs.push(`${nom} : ${e.message}`));
  page.on('dialog', (d) => { erreurs.push(`${nom} : boîte « ${d.message()} »`); d.dismiss().catch(() => {}); });
  page.on('request', (r) => { if (!r.url().startsWith(base)) erreurs.push(`${nom} : requête hors du site ${r.url()}`); });
  const prefs = JSON.stringify({
    // La présentation du premier lancement (16/10) est capturée à part ; ailleurs, déjà vue.
    onboarded_version: 2,
    langue_app: langue, apparence_mode: mode, apparence_fond: fond, apparence_accent: accent, first_name: prenom,
    ...(adresse ? { adresse } : {}),
    ...extra,
  });
  await page.addInitScript(({ donnees, prefs, maintenant }) => {
    // Sans l'écran d'ouverture (13/10), qui couvrirait la capture trois secondes.
    try { sessionStorage.setItem('ouverture-vue', '1'); } catch { /* rien */ }
    // L'horloge figée : la même semaine à chaque capture.
    const Vrai = Date;
    const decalage = maintenant - Vrai.now();
    globalThis.Date = class extends Vrai {
      constructor(...a) { super(...(a.length ? a : [Vrai.now() + decalage])); }
      static now() { return Vrai.now() + decalage; }
    };
    for (const [k, v] of Object.entries(donnees)) localStorage.setItem(k, v);
    // Le bilan de la semaine (16/10) déjà vu : il s'ouvrirait par-dessus l'accueil.
    const d = new Date(); d.setDate(d.getDate() - d.getDay() - 7);
    const vu = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
    localStorage.setItem('myhitbodedut', JSON.stringify({ bilan_vu: vu, ...JSON.parse(prefs) }));
  }, { donnees: DONNEES, prefs, maintenant: heure ? new Date(`2026-09-29T${heure}:00`).getTime() : MAINTENANT });
  if (moteur === 'webkit') {
    // WebKit sous Linux lit l'audio par GStreamer, que ni Safari ni l'iPhone
    // n'emploient, et la page s'y fige par moments à l'arrêt d'un morceau.
    // Le son est donc remplacé ici par une doublure qui émet les mêmes
    // événements qu'une lecture (play, timeupdate, pause). Le chargement réel
    // d'un morceau est vérifié dans Safari sur Mac (web-mac.yml) ; la lecture
    // elle-même, sur l'iPhone. Le volume est en lecture seule, comme sur iPhone.
    await page.addInitScript(() => {
      const proto = HTMLMediaElement.prototype;
      Object.defineProperty(proto, 'volume', { get: () => 1, set: () => {}, configurable: true });
      Object.defineProperty(proto, 'paused', { get() { return this.__joue !== true; }, configurable: true });
      proto.play = function play() {
        this.__joue = true;
        clearInterval(this.__horloge);
        this.__horloge = setInterval(() => this.dispatchEvent(new Event('timeupdate')), 250);
        this.dispatchEvent(new Event('play'));
        return Promise.resolve();
      };
      proto.pause = function pause() {
        if (this.__joue !== true) return;
        this.__joue = false;
        clearInterval(this.__horloge);
        this.dispatchEvent(new Event('pause'));
      };
      proto.load = function load() {};
    });
  }
  await page.goto(base + (ecran ? `#${ecran}` : ''));
  await page.waitForSelector('#app > *', { timeout: 8000 }).catch((e) => { console.error(erreurs.join('\n')); throw e; });
  if (onglet) await page.click(`[data-onglet="${onglet}"]`);
  if (actions) await actions(page);
  await page.waitForTimeout(900);
  await page.screenshot({ path: join(SORTIE, `${moteur}-${nom}.png`), animations: 'disabled', timeout: 15000 })
    .catch(async (e) => {
      const etat = await Promise.race([
        page.evaluate(() => ({ hash: location.hash, ecran: document.getElementById('app').dataset.ecran })),
        new Promise((r) => setTimeout(() => r('la page ne répond plus'), 3000)),
      ]);
      console.error(`Capture impossible (${nom}) :`, JSON.stringify(etat), '\n', erreurs.join('\n'));
      throw e;
    });
  // Aucun débordement horizontal, en aucune langue.
  const deborde = await page.evaluate(() => document.documentElement.scrollWidth > window.innerWidth);
  if (deborde) erreurs.push(`${nom} : la page déborde en largeur`);
  // Ni élément qui sort de l'écran, ni texte rogné dans sa boîte (15/10).
  const sortis = await page.evaluate(() => {
    const l = window.innerWidth;
    const fautes = [];
    for (const e of document.querySelectorAll('#app *')) {
      const r = e.getBoundingClientRect();
      if (!r.width || !r.height || getComputedStyle(e).visibility === 'hidden') continue;
      // Le décor du ciel du Jour (24/11) : rogné par construction au bord de la page, sans texte ni bouton.
      if (e.closest('.ciel-decor')) continue;
      // Une rangée qui défile de côté (les pastilles de l'accueil) déborde par construction.
      let defile = false;
      for (let a = e.parentElement; a && !defile; a = a.parentElement) defile = ['auto', 'scroll'].includes(getComputedStyle(a).overflowX);
      if (defile) continue;
      const style = getComputedStyle(e);
      const texte = [...e.childNodes].some((n) => n.nodeType === 3 && n.textContent.trim());
      if (r.right > l + 1 || r.left < -1) fautes.push(`sort de l'écran : <${e.tagName.toLowerCase()} class="${e.className}"> ${Math.round(r.left)}–${Math.round(r.right)}`);
      // Un texte SVG n'a pas de boîte CSS (WebKit lui donne clientWidth = 0) : il doit tenir dans
      // son dessin, faute de quoi le cadre le coupe (boussole, 03/11).
      else if (e instanceof SVGTextElement) {
        const cadre = e.ownerSVGElement?.getBoundingClientRect();
        if (cadre && (r.left < cadre.left - 1 || r.right > cadre.right + 1 || r.top < cadre.top - 1 || r.bottom > cadre.bottom + 1))
          fautes.push(`texte SVG hors du dessin : « ${e.textContent.trim().slice(0, 30)} » ${Math.round(r.left)}–${Math.round(r.right)} dans ${Math.round(cadre.left)}–${Math.round(cadre.right)}`);
      } else if (texte && !(e instanceof SVGElement) && style.overflowX !== 'auto' && style.overflowX !== 'scroll' && e.scrollWidth > e.clientWidth + 1 && style.textOverflow !== 'ellipsis')
        fautes.push(`texte rogné : <${e.tagName.toLowerCase()} class="${e.className}"> « ${e.textContent.trim().slice(0, 30)} »`);
    }
    return [...new Set(fautes)].slice(0, 8);
  });
  for (const f of sortis) erreurs.push(`${nom} (${LARGEUR}px) : ${f}`);
  // L'accueil, sans défiler : « Commencer » entier au-dessus des onglets (comme sur Android).
  if (nom.startsWith('accueil') && !actions) {
    const cache = await page.evaluate(() => {
      const b = document.querySelector('.depart .principal')?.getBoundingClientRect();
      const o = document.querySelector('nav.onglets')?.getBoundingClientRect();
      return !b || b.bottom > (o ? o.top : window.innerHeight) - 2;
    });
    if (cache) erreurs.push(`${nom} (${LARGEUR}px) : « Commencer » caché sous les onglets`);
  }
  await contexte.close();
}

await capture('accueil-fr', { langue: 'fr' });
// La présentation du premier lancement (16/10) : le premier écran, puis celui de la durée.
await capture('presentation-fr', { langue: 'fr', extra: { onboarded_version: 0 } });
await capture('presentation-he-duree', { langue: 'he', extra: { onboarded_version: 0 }, actions: (p) => p.click('.presentation .principal') });
await capture('accueil-he', { langue: 'he', prenom: 'אברהם' });
await capture('accueil-en-sombre', { langue: 'en', mode: 'sombre' });
// L'espagnol et l'arabe tunisien (17/11) : l'interface traduite, l'arabe de droite à gauche.
await capture('accueil-es', { langue: 'es', prenom: 'Abraham' });
await capture('accueil-ar', { langue: 'ar' });
await capture('reglages-es', { langue: 'es', ecran: 'reglages' });
await capture('reglages-ar', { langue: 'ar', ecran: 'reglages' });
await capture('textes-ar', { langue: 'ar', onglet: 'textes' });
await capture('chemin-es', { langue: 'es', onglet: 'chemin' });
// Un jour fait touché : sa durée à la place du ✓ (14/10).
// Un jour fait touché ouvre sa feuille (16/10) ; « Montrer la durée » la met sur la bande.
await capture('accueil-fr-durees', { langue: 'fr', actions: async (p) => { const n = await p.locator('button.jour.fait').count(); for (let i = 0; i < n; i++) { await p.locator('button.jour.fait').nth(i).click(); await p.locator('.feuille .actions button').first().click(); } } });
// Un jour passé sans rien : la feuille pour y ajouter du temps fait hors du téléphone (16/10).
await capture('accueil-fr-ajout-temps', { langue: 'fr', actions: (p) => p.locator('button.jour:not(.fait)').first().click() });
await capture('accueil-fr-sable-violet', { langue: 'fr', fond: 'sable', accent: 'violet', prenom: 'Hillel' });
await capture('textes-he', { langue: 'he', onglet: 'textes' });
// Le Jour suit le ciel (14/11), sur toute la page (24/11) : sans lieu, l'heure du téléphone choisit l'aube, le jour, le coucher ou la nuit.
for (const [nom, heure, ciel, options] of [['accueil-aube-fr', '06:40', 'aube', {}], ['accueil-coucher-he', '18:30', 'coucher', { langue: 'he' }],
  ['accueil-nuit-fr-sombre', '21:30', 'nuit', { mode: 'sombre' }], ['accueil-nuit-en', '23:10', 'nuit', { langue: 'en' }]]) {
  await capture(nom, { langue: 'fr', heure, ...options, actions: async (p) => {
    // Le décor est posé à l'image suivante (requestAnimationFrame(poserCiel) après le rendu) : sous
    // WebKit, la vérification passait parfois avant lui (PR 56, 01/12). Faute de décor, elle échoue.
    await p.waitForSelector('.ecran.avec-ciel-page .ciel-decor', { state: 'attached', timeout: 5000 }).catch(() => {});
    const vu = await p.evaluate(() => ({ ecran: document.querySelector('.ecran[data-ciel]')?.dataset.ciel,
      // Le ciel sur toute la page (24/11), plus dans la plaque.
      page: document.querySelector('.ecran.avec-ciel-page .ciel-decor') !== null, plaque: document.querySelector('.plaque svg') === null,
      lanternes: document.querySelectorAll('.semaine .lanterne').length }));
    if (vu.ecran !== ciel || !vu.page || !vu.plaque || vu.lanternes !== 7) erreurs.push(`${nom} : ${JSON.stringify(vu)}, attendu ${ciel}`);
  } });
}
// La refonte du 13/11 : les rayons des Livres, Le Chemin, et le volet de la barre de départ.
await capture('textes-fr', { langue: 'fr', onglet: 'textes' });
await capture('chemin-fr', { langue: 'fr', onglet: 'chemin' });
await capture('chemin-he-sombre', { langue: 'he', mode: 'sombre', onglet: 'chemin' });
await capture('volet-fr', { langue: 'fr', actions: async (p) => {
  await p.click('.depart-regler');
  const lignes = await p.locator('.volet-depart .ligne').count();
  if (lignes !== 3) erreurs.push(`volet de la séance : ${lignes} lignes au lieu de 3`);
} });
await capture('musique-fr', { langue: 'fr', ecran: 'musique' });
await capture('reglages-en', { langue: 'en', ecran: 'reglages' });

// Les écrans du 10 au 14/10 : zmanim (allégé), calendrier, halakha (livre au choix),
// hilloulot, livres, siddour, réglages. Lieu : Jérusalem, sans le dialogue.
const JERUSALEM = { lieu_zmanim: { nom: 'ירושלים', latitude: 31.76904, longitude: 35.21633, altitude: 754, fuseau: 'Asia/Jerusalem', ville: 281184 }, in_israel: true };
const bas = (n) => async (p) => { await p.waitForTimeout(1200); await p.evaluate((y) => { const d = document.querySelector('.defile'); if (d) d.scrollTop = y; }, n); };
await capture('zmanim-he', { langue: 'he', ecran: 'zmanim', extra: JERUSALEM, actions: bas(0) });
await capture('zmanim-he-suite', { langue: 'he', ecran: 'zmanim', extra: JERUSALEM, actions: bas(700) });
await capture('zmanim-fr', { langue: 'fr', ecran: 'zmanim', extra: JERUSALEM, actions: bas(0) });
// Les accès en tuiles (29/10), en hébreu et pour צדקת, en sombre.
// L'écran Zmanim dans les quatre combinaisons צדיק/צדקת × clair/sombre.
await capture('zmanim-boutons-fr', { langue: 'fr', ecran: 'zmanim', extra: JERUSALEM, actions: bas(440) });
for (const adresse of ['m', 'f']) {
  for (const mode of ['clair', 'sombre']) {
    await capture(`zmanim-boutons-he-${adresse}-${mode}`, { langue: 'he', mode, adresse, ecran: 'zmanim', extra: JERUSALEM, actions: bas(440) });
  }
}
await capture('calendrier-he', { langue: 'he', ecran: 'calendrier', extra: JERUSALEM, actions: bas(0) });
await capture('halakha-he', { langue: 'he', ecran: 'halakha', extra: JERUSALEM, actions: bas(0) });
await capture('halakha-he-ben-ish-hai', { langue: 'he', ecran: 'halakha', extra: { ...JERUSALEM, halakha_source: 'ben_ish_hai' }, actions: bas(0) });
await capture('hilloulot-he', { langue: 'he', ecran: 'hilloulot', extra: JERUSALEM, actions: bas(0) });
await capture('livres-he', { langue: 'he', ecran: 'livres', actions: bas(0) });
// Le 28/10 : les marque-pages en une ligne, puis la feuille filtrée par recueil et par texte.
const MARQUES = { marques_pages: [
  { cle: 's:chaharit', nusah: 'edot', section: 2, bloc: 3, apercu: 'אביי הוה מסדר סדר המערכה' },
  { cle: 's:minha', nusah: 'edot', section: 0, bloc: 1, apercu: 'אשרי יושבי ביתך עוד יהללוך' },
  { cle: 'l:likoutei_etsot', nusah: '', section: 1, bloc: 0, apercu: 'עיקר ההתבודדות הוא בלילה' },
  { cle: 's:chaharit', nusah: 'edot', section: 5, bloc: 0, apercu: 'ברוך שאמר והיה העולם' },
  { cle: 's:birkat_hamazon', nusah: 'edot', section: 0, bloc: 0, apercu: 'שיר המעלות בשוב ה׳ את שיבת ציון' },
  { cle: 't:tehilim', nusah: '', section: 121, bloc: 1, apercu: 'קכ״א, א׳ · שיר למעלות אשא עיני אל' },
  { cle: 't:tehilim', nusah: '', section: 23, bloc: 4, apercu: 'כ״ג, ד׳ · גם כי אלך בגיא צלמות' },
] };
const feuilleSignets = (filtre) => async (p) => {
  await p.waitForSelector('.ligne .nom-marque');
  await p.click('.ligne:has(.nom-marque)');
  await p.waitForSelector('.puces-signets');
  if (filtre) await p.evaluate((f) => [...document.querySelectorAll('.puces-signets .puce-choix')].find((b) => b.textContent.includes(f)).click(), filtre);
};
await capture('signets-he', { langue: 'he', onglet: 'textes', extra: MARQUES });
await capture('signets-he-feuille', { langue: 'he', onglet: 'textes', extra: MARQUES, actions: feuilleSignets('') });
await capture('signets-he-livres', { langue: 'he', ecran: 'livres', extra: MARQUES, actions: bas(0) });
await capture('signets-he-siddour', { langue: 'he', ecran: 'siddur', extra: MARQUES, actions: bas(0) });
await capture('signets-he-tehilim', { langue: 'he', ecran: 'tehilim', extra: MARQUES });
await capture('signets-he-psaume', { langue: 'he', ecran: 'tehilim', extra: MARQUES, actions: async (p) => {
  await p.waitForSelector('.ligne .nom-marque');
  await p.click('.ligne:has(.nom-marque)');
  await p.waitForSelector('.signet-choix');
  await p.click('.signet-choix >> nth=0');
  await p.waitForSelector('.verset.marque-page');
  await p.waitForTimeout(300);
} });
await capture('signets-he-chaharit', { langue: 'he', onglet: 'textes', extra: MARQUES, actions: feuilleSignets('שַׁחֲרִית') });
await capture('siddour-he', { langue: 'he', ecran: 'siddur', actions: bas(0) });
await capture('siddour-he-occasions', { langue: 'he', ecran: 'siddur', actions: bas(100000) });
// Le 28/10 : paragraphes aérés (premier mot agrandi), Chéva bérakhot repliées en fin de Birkat
// haMazon, boussole de la tefila.
const ouvrirTexte = (titre, y) => async (p) => {
  // Les titres sont vocalisés : comparés sans voyelles.
  await p.evaluate((t) => [...document.querySelectorAll('.ligne-he')]
    .find((b) => b.querySelector('.nom-he').textContent.replace(/[\u0591-\u05C7]/g, '') .includes(t)).click(), titre);
  await p.waitForSelector('.siddour .priere >> visible=true');
  await p.evaluate((y) => { const d = document.querySelector('.defile'); d.scrollTop = y < 0 ? d.scrollHeight : y; }, y);
};
await capture('priere-aeree-he', { langue: 'he', ecran: 'siddur', actions: ouvrirTexte('תפלת שחרית', 1400) });
await capture('birkat-cheva-he', { langue: 'he', ecran: 'siddur', actions: ouvrirTexte('ברכת המזון', -1) });
await capture('birkat-zimun-fr', { langue: 'fr', ecran: 'siddur', actions: ouvrirTexte('ברכת המזון', 560) });
// Le 03/11 : ce qui n'est pas obligatoire, replié (psaumes d'avant, הרחמן et fin).
await capture('birkat-facultatif-he', { langue: 'he', ecran: 'siddur', actions: ouvrirTexte('ברכת המזון', 0) });
await capture('birkat-facultatif-fin-he', { langue: 'he', ecran: 'siddur', actions: ouvrirTexte('ברכת המזון', -1) });
// Le 29/10 : Méèn chaloch, les ajouts de fêtes repliés (le 29/09 est 'Hol hamoed Soukkot :
// Soukkot du jour, le reste replié) ; le meteg masqué dans la police par défaut (עָלֶֽיהָ).
for (const nusah of ['edot', 'sefard', 'ashkenaz']) {
  await capture(`meen-chaloch-${nusah}`, { langue: 'he', ecran: 'siddur', extra: { siddur_nusah: nusah }, actions: ouvrirTexte('מעין שלש', 250) });
}
// Le capteur simulé : quarante lectures au même cap, pour que le lissage s'y pose.
const cap = (nord) => async (p) => {
  await p.waitForSelector('.boussole-scene svg');
  // Là où le navigateur demande l'autorisation (iPhone, Chromium récent), le toucher d'abord.
  // Le harnais répond oui à la place de l'utilisateur.
  if (await p.$('.boussole-activer')) {
    await p.evaluate(() => { DeviceOrientationEvent.requestPermission = async () => 'granted'; });
    await p.click('.boussole-activer');
    await p.waitForSelector('.boussole-activer', { state: 'detached' });
  }
  // Chromium : deviceorientationabsolute ; WebKit (iPhone) : deviceorientation et webkitCompassHeading.
  // Sans le second, WebKit restait en mode sans boussole, et la rose n'y était jamais vue (03/11).
  await p.evaluate((n) => {
    for (let i = 0; i < 40; i++) {
      window.dispatchEvent(Object.assign(new Event('deviceorientationabsolute'), { alpha: (360 - n) % 360, absolute: true }));
      window.dispatchEvent(Object.assign(new Event('deviceorientation'), { webkitCompassHeading: n, webkitCompassAccuracy: 10 }));
    }
  }, nord);
  await p.waitForTimeout(700);
};
const PARIS = { lieu_zmanim: { nom: 'Paris', latitude: 48.8566, longitude: 2.3522, altitude: 35, fuseau: 'Europe/Paris', ville: 2988507 }, in_israel: false };
await capture('boussole-fr', { langue: 'fr', ecran: 'boussole', extra: PARIS, actions: cap(80) });
await capture('boussole-fr-aligne', { langue: 'fr', ecran: 'boussole', mode: 'sombre', extra: PARIS, actions: cap(112) });
await capture('boussole-he', { langue: 'he', ecran: 'boussole', extra: JERUSALEM, actions: cap(150) });
await capture('boussole-fr-rose', { langue: 'fr', ecran: 'boussole', extra: { ...PARIS, boussole_rose: true }, actions: cap(80) });
await capture('boussole-fr-rose-aligne', { langue: 'fr', ecran: 'boussole', extra: { ...PARIS, boussole_rose: true }, actions: cap(112) });
// La direction suivie au choix (03/11) : depuis New York, le grand cercle (~54°) ou la carte de
// Mercator (~96°) ; le hassid face à celle qu'on a choisie (le capteur donne le nord magnétique :
// +13°, la déclinaison de New York vers l'ouest), puis la page descendue jusqu'au choix.
const NEW_YORK = { lieu_zmanim: { nom: 'New York', latitude: 40.7128, longitude: -74.006, altitude: 10, fuseau: 'America/New_York', ville: 5128581 }, in_israel: false };
const descendre = async (p) => { await p.evaluate(() => { document.querySelector('.defile').scrollTop = 99999; }); await p.waitForTimeout(300); };
for (const [nom, carte, n] of [['reelle', false, 67], ['carte', true, 109]]) {
  await capture(`boussole-ny-${nom}`, { langue: 'fr', ecran: 'boussole', extra: { ...NEW_YORK, boussole_carte: carte }, actions: cap(n) });
  await capture(`boussole-ny-${nom}-choix`, { langue: 'fr', ecran: 'boussole', extra: { ...NEW_YORK, boussole_carte: carte }, actions: async (p) => { await cap(n)(p); await descendre(p); } });
  await capture(`boussole-ny-${nom}-choix-he`, { langue: 'he', ecran: 'boussole', extra: { ...NEW_YORK, boussole_carte: carte }, actions: async (p) => { await cap(n)(p); await descendre(p); } });
}
await capture('bibliotheque-he', { langue: 'he', ecran: 'bibliotheque', actions: bas(0) });
await capture('reglages-fr-personnalisation', { langue: 'fr', ecran: 'reglages', actions: bas(400) });
await capture('reglages-he', { langue: 'he', ecran: 'reglages', mode: 'sombre', actions: bas(400) });
// La dédicace (04/11) : la carte des réglages, puis la feuille, le nom manquant signalé.
const dedicace = async (p) => {
  await p.click('.carte button.principal >> text=/Dédicacer|Dedicate|הקדשה/');
  await p.waitForSelector('.feuille .dedicace-choix');
  await p.click('.feuille .fort');
};
await capture('dedicace-fr', { langue: 'fr', ecran: 'reglages', actions: dedicace });
await capture('dedicace-he', { langue: 'he', ecran: 'reglages', mode: 'sombre', actions: dedicace });

// La séance : avant, pendant, le bravo, l'abandon.
const finDeSeance = async (page) => {
  // Cinq minutes passent d'un coup : le décompte doit clore la séance seul.
  await page.evaluate(() => {
    const p = JSON.parse(localStorage.getItem('myhitbodedut'));
    p.session_started_at -= 5 * 60000 + 1000;
    p.session_ends_at = Date.now() - 1000;
    localStorage.setItem('myhitbodedut', JSON.stringify(p));
  });
  await page.waitForSelector('.bravo', { timeout: 5000 }).catch(async (e) => {
    const etat = await page.evaluate(() => ({
      hash: location.hash, ecran: document.getElementById('app').dataset.ecran,
      prefs: localStorage.getItem('myhitbodedut'), maintenant: Date.now(),
    }));
    console.error('Bravo absent :', JSON.stringify(etat), '\n', erreurs.join('\n'));
    throw e;
  });
};
await capture('seance-fr', { langue: 'fr', ecran: 'seance' });
await capture('seance-en-cours-he', { langue: 'he', ecran: 'seance', actions: (p) => p.click('.duree') });
// « המילים לא באות לי » et la carte question (28/10).
await capture('seance-question-he', {
  langue: 'he', ecran: 'seance', calme: true,
  actions: async (p) => { await p.click('.duree'); await p.click('.blocage'); await p.click('.question-suivante');
    await p.evaluate(() => document.querySelector('.question-seance')?.scrollIntoView({ block: 'center' })); },
});
await capture('seance-en-cours-en-sombre', { langue: 'en', mode: 'sombre', ecran: 'seance', actions: (p) => p.click('.duree') });
await capture('bravo-fr', {
  langue: 'fr', ecran: 'seance', adresse: 'm', calme: true,
  actions: async (p) => { await p.click('.duree'); await finDeSeance(p); },
});
// La danse elle-même : le danseur bouge, et des notes montent.
await capture('bravo-danse-fr', {
  langue: 'fr', ecran: 'seance',
  actions: async (p) => {
    await p.click('.duree');
    await finDeSeance(p);
    // La danse démarre à la première image d'animation : attendre qu'elle ait posé un mouvement,
    // sinon le premier relevé est vide et le contrôle échoue au hasard (CI du 16/10).
    if (moteur === 'chromium') await p.waitForFunction(() => document.querySelector('.danseur')?.style.transform, null, { timeout: 3000 }).catch(() => {});
    const a = await p.evaluate(() => document.querySelector('.danseur').style.transform);
    await p.waitForTimeout(250);
    const b = await p.evaluate(() => document.querySelector('.danseur').style.transform);
    const notes = await p.evaluate(() => document.querySelectorAll('.note').length);
    // Sous WebKit sans écran, les images d'animation ne sont pas rafraîchies :
    // le mouvement ne se vérifie que sous Chromium.
    if (moteur === 'chromium' && (!a || a === b)) erreurs.push(`la danse ne bouge pas : « ${a} » puis « ${b} »`);
    if (notes === 0) erreurs.push('aucune note ne monte de la scène');
    // Pour la capture, la danse s'arrête sur une pose.
    await p.emulateMedia({ reducedMotion: 'reduce' });
    await p.evaluate(() => window.dispatchEvent(new Event('popstate')));
  },
});
await capture('hazak-he', {
  langue: 'he', ecran: 'seance', adresse: 'm', calme: true,
  actions: async (p) => {
    await p.click('.duree');
    await p.click('.seance .principal + .texte-clair');
    await p.click('.feuille .actions button:last-child');
    await p.waitForSelector('.bravo');
  },
});
// La fin de séance sur un seul écran (13/11) : une humeur ouvre le carnet ; « Enregistrer » l'inscrit.
await capture('bravo-carnet-fr', {
  langue: 'fr', ecran: 'seance', calme: true,
  actions: async (p) => {
    await p.click('.duree');
    await finDeSeance(p);
    if (await p.locator('.carnet-champ').count()) erreurs.push('le carnet doit attendre une humeur pour s\'ouvrir');
    await p.locator('.carnet .humeur').nth(3).click();
    await p.fill('#carnet-gratitude', 'Le calme du matin');
    await p.fill('#carnet-note', 'J\'ai parlé de la semaine qui vient.');
    const libelle = await p.textContent('.bravo .principal');
    if (libelle !== 'Enregistrer') erreurs.push(`bouton du carnet : « ${libelle} »`);
    await p.screenshot({ path: join(SORTIE, `${moteur}-bravo-carnet-fr-ouvert.png`), animations: 'disabled' });
    await p.click('.bravo .principal');
    const s = await p.evaluate(() => ({ j: JSON.parse(localStorage.getItem('myhitbodedut-journal')), tout: JSON.stringify(localStorage) }));
    if (s.j.days['2026-09-29']?.note !== 'J\'ai parlé de la semaine qui vient.') erreurs.push(`note du carnet non inscrite : ${JSON.stringify(s.j.days['2026-09-29'])}`);
    if (!s.tout.includes('Le calme du matin')) erreurs.push('gratitude du carnet non inscrite');
  },
});
// Le journal a reçu la séance, et l'accueil la montre.
await capture('accueil-apres-seance-fr', {
  langue: 'fr', ecran: 'seance', calme: true,
  actions: async (p) => {
    await p.click('.duree');
    await finDeSeance(p);
    // Après une séance arrivée à son terme, la note est proposée (14/11, FWEBLIVE-02) : depuis la
    // refonte du 13/11, sur l'écran du bravo lui-même (le carnet : humeurs et « Écrire une note »).
    // « Continuer » sans rien remplir n'inscrit rien de plus que la séance.
    if (!(await p.locator('.bravo .carnet .humeur').count()) || !(await p.locator('.bravo .carnet .texte-bouton').count())) {
      erreurs.push('la note n\'est pas proposée après la séance');
    }
    await p.click('.bravo .principal');
    if (await p.locator('.voile').count()) erreurs.push('une fenêtre s\'ouvre encore après « Continuer »');
    await p.click('.retour');
    const jour = await p.evaluate(() => JSON.parse(localStorage.getItem('myhitbodedut-journal')).days['2026-09-29']);
    if (!jour || jour.minutes !== 5) erreurs.push(`séance non inscrite : ${JSON.stringify(jour)}`);
  },
});

// Le calendrier hébraïque du navigateur lui-même : sous WebKit, c'est celui
// de Safari. Les mêmes jours que HolidaysTest.kt.
{
  const page = await navigateur.newPage();
  await page.goto(`${base}version.txt`);
  const verdicts = await page.evaluate(async (url) => {
    const { estJourChome } = await import(url);
    return {
      '2026-09-12 Roch Hachana': estJourChome('2026-09-12', true),
      '2026-09-21 Kippour': estJourChome('2026-09-21', true),
      '2026-09-27 Souccot 2 diaspora': estJourChome('2026-09-27', false),
      '2026-09-27 Souccot 2 en Israël (faux)': !estJourChome('2026-09-27', true),
      '2026-09-28 Hol Hamoed (faux)': !estJourChome('2026-09-28', false),
      '2026-10-03 Chemini Atseret': estJourChome('2026-10-03', true),
      '2027-04-22 Pessa’h': estJourChome('2027-04-22', true),
      '2027-06-11 Chavouot': estJourChome('2027-06-11', true),
    };
  }, `${base}js/calendrier.js`);
  for (const [cas, ok] of Object.entries(verdicts)) if (!ok) erreurs.push(`calendrier ${moteur} : ${cas}`);
  await page.close();
}

// Le défilement automatique sous le doigt (02/12, « en cas de scroll down le défilement automatique
// s'arrête ») : glisser le texte, vers le bas puis vers le haut, le met seulement en attente, il repart
// ensuite ; un toucher sans glisser l'arrête. De vrais touchers (Chrome DevTools Protocol) : Chromium seul.
if (moteur === 'chromium' && (!process.env.SEUL || process.env.SEUL === 'defilement-doigt')) {
  const contexte = await navigateur.newContext({ viewport: { width: LARGEUR, height: HAUTEUR }, hasTouch: true, isMobile: true, serviceWorkers: 'block' });
  const page = await contexte.newPage();
  page.on('pageerror', (e) => erreurs.push(`défilement au doigt : ${e.message}`));
  await page.addInitScript(() => {
    try { sessionStorage.setItem('ouverture-vue', '1'); } catch { /* rien */ }
    localStorage.setItem('myhitbodedut', JSON.stringify({ onboarded_version: 2, langue_app: 'fr', lecture_defilement_vitesse: 6 }));
  });
  await page.goto(`${base}#tehilim`);
  await page.waitForSelector('.ligne');
  await page.locator('.ligne').first().click();
  await page.waitForSelector('.lu-zone > .defile');
  // La barre de lecture repliée en pastille : on la déplie.
  if (await page.locator('.lecture-pastille').count()) await page.click('.lecture-pastille');
  await page.click('.lecture-defiler');
  const position = () => page.evaluate(() => document.querySelector('.lu-zone > .defile').scrollTop);
  const defile = () => page.evaluate(() => document.querySelector('.defil-pause') !== null);
  const avance = async () => { const a = await position(); await page.waitForTimeout(1200); return (await position()) - a; };
  const cdp = await contexte.newCDPSession(page);
  const glisser = async (dy) => {
    const y = Math.round(HAUTEUR / 2);
    await cdp.send('Input.dispatchTouchEvent', { type: 'touchStart', touchPoints: [{ x: LARGEUR / 2, y }] });
    for (let i = 1; i <= 15; i++) {
      await cdp.send('Input.dispatchTouchEvent', { type: 'touchMove', touchPoints: [{ x: LARGEUR / 2, y: y + (dy * i) / 15 }] });
      await page.waitForTimeout(16);
    }
    await cdp.send('Input.dispatchTouchEvent', { type: 'touchEnd', touchPoints: [] });
    await page.waitForTimeout(700);
  };
  if (await avance() <= 0) erreurs.push('défilement au doigt : le texte ne défile pas au départ');
  for (const [sens, dy] of [['vers le bas', -250], ['vers le haut', 150]]) {
    const avant = await position();
    await glisser(dy);
    if (Math.abs((await position()) - avant) < 50) erreurs.push(`défilement au doigt : le glissé ${sens} n'a pas fait bouger le texte`);
    else if (!(await defile()) || await avance() <= 0) erreurs.push(`défilement au doigt : glisser le texte ${sens} l'arrête`);
  }
  await page.touchscreen.tap(LARGEUR / 2, Math.round(HAUTEUR / 2));
  await page.waitForTimeout(300);
  if (await defile() || await avance() !== 0) erreurs.push('défilement au doigt : un toucher sur le texte ne l\'arrête pas');
  await contexte.close();
}

await navigateur.close();
serveur.close();
if (erreurs.length) {
  console.error(erreurs.join('\n'));
  process.exit(1);
}
console.log(`Captures ${moteur} dans ${SORTIE}`);
