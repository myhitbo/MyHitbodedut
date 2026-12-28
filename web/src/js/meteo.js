// La météo du lieu dans le ciel du Jour (18/12, Meteo.kt) : derrière son interrupteur des
// Réglages, éteint par défaut, et seulement quand un lieu des zmanim est choisi. La position,
// arrondie au dixième de degré (une dizaine de kilomètres), part vers api.open-meteo.com,
// gratuit, sans compte ni clé ; rien d'autre, une fois par heure au plus. Le temps devient un
// effet sur le ciel (app.js, poserCiel) : nuages, ciel gris, astre voilé, pluie, neige, brume.

export const OPEN_METEO = 'https://api.open-meteo.com/v1/forecast';
export const DUREE_MS = 60 * 60 * 1000;
export const PERIMEE_MS = 3 * 60 * 60 * 1000;

/** L'adresse demandée : la position arrondie au dixième, le temps présent seulement (Meteo.adresse). */
export function adresse(latitude, longitude) {
  return `${OPEN_METEO}?latitude=${latitude.toFixed(1)}&longitude=${longitude.toFixed(1)}&current=weather_code,cloud_cover`;
}

const CODES = new Map([
  [0, ['clair', 0]], [1, ['clair', 0]], [2, ['nuageux', 0]], [3, ['couvert', 0]],
  [45, ['brouillard', 1]], [48, ['brouillard', 1]],
  [51, ['bruine', 0.3]], [56, ['bruine', 0.3]], [53, ['bruine', 0.5]], [55, ['bruine', 0.7]], [57, ['bruine', 0.7]],
  [61, ['pluie', 0.4]], [66, ['pluie', 0.4]], [63, ['pluie', 0.7]], [65, ['pluie', 1]], [67, ['pluie', 1]],
  [80, ['averse', 0.5]], [81, ['averse', 0.8]], [82, ['averse', 1]],
  [71, ['neige', 0.4]], [77, ['neige', 0.4]], [85, ['neige', 0.4]], [73, ['neige', 0.7]], [75, ['neige', 1]], [86, ['neige', 1]],
  [95, ['orage', 0.8]], [96, ['orage', 1]], [99, ['orage', 1]],
]);

/** Le code WMO et la part couverte (%) → { temps, couverture, intensite, lu } ; null si le code est inconnu (Meteo.releve). */
export function releve(code, couverturePct, lu) {
  const x = CODES.get(code);
  if (!x) return null;
  const [temps, intensite] = x;
  const c = Math.min(1, Math.max(0, couverturePct / 100));
  const couverture = temps === 'clair' ? Math.min(c, 0.3) : temps === 'nuageux' ? Math.min(0.8, Math.max(0.3, c)) : Math.max(c, 0.85);
  return { temps, couverture, intensite, lu };
}

/** La réponse d'Open-Meteo ; null si illisible. */
export function lire(json, lu) {
  const c = json?.current;
  if (!c || typeof c.weather_code !== 'number') return null;
  return releve(c.weather_code, typeof c.cloud_cover === 'number' ? c.cloud_cover : 0, lu);
}

/** Sans météo : le ciel tel qu'il était. */
export const AUCUN = Object.freeze({ nuages: null, gris: 0, astre: 1, etoiles: 1, pluie: 0, neige: 0, brume: 0, orage: false });

/** Le relevé → ce qu'il fait au ciel (Meteo.effet). */
export function effet(r) {
  if (!r) return AUCUN;
  const k = r.intensite, c = r.couverture;
  const e = (nuages, gris, astre, etoiles, pluie, neige, brume, orage = false) => ({ nuages, gris, astre, etoiles, pluie, neige, brume, orage });
  switch (r.temps) {
    case 'clair': case 'nuageux': return e(c, 0.15 * c, 1 - 0.4 * c, 1 - 0.6 * c, 0, 0, 0);
    case 'couvert': return e(1, 0.6, 0.15, 0, 0, 0, 0);
    case 'brouillard': return e(0.5, 0.55, 0.25, 0, 0, 0, 1);
    case 'bruine': return e(1, 0.6, 0.1, 0, 0.25 + 0.25 * k, 0, 0.3);
    case 'pluie': case 'averse': return e(1, 0.6 + 0.2 * k, 0.05, 0, 0.4 + 0.6 * k, 0, 0);
    case 'neige': return e(1, 0.55, 0.1, 0, 0, 0.4 + 0.6 * k, 0.2);
    case 'orage': return e(1, 0.85, 0, 0, 1, 0, 0, true);
    default: return AUCUN;
  }
}

export const valable = (r, maintenant) => !!r && maintenant - r.lu >= 0 && maintenant - r.lu < PERIMEE_MS;
export const aRedemander = (r, maintenant) => !r || !(maintenant - r.lu >= 0 && maintenant - r.lu < DUREE_MS);

/** Demande la météo de la position ; null en cas d'échec. */
export async function demander(latitude, longitude, maintenant, lecteur = fetch) {
  try {
    const reponse = await lecteur(adresse(latitude, longitude), { redirect: 'error', credentials: 'omit', referrerPolicy: 'no-referrer' });
    if (!reponse.ok) return null;
    return lire(await reponse.json(), maintenant);
  } catch {
    return null;
  }
}
