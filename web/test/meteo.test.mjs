// La météo du lieu dans le ciel du Jour (18/12) : les mêmes règles qu'Android (MeteoTest.kt).
import { test } from 'node:test';
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import * as Meteo from '../src/js/meteo.js';
import * as Ciel from '../src/js/ciel.js';

test('Open-Meteo ne reçoit que la position arrondie au dixième', async () => {
  assert.equal(Meteo.adresse(31.7781, 35.2354), 'https://api.open-meteo.com/v1/forecast?latitude=31.8&longitude=35.2&current=weather_code,cloud_cover');
  const demandees = [];
  const r = await Meteo.demander(-33.86881, 151.20929, 5, async (adresse) => { demandees.push(adresse); return { ok: true, json: async () => ({ current: { weather_code: 61, cloud_cover: 90 } }) }; });
  assert.deepEqual(demandees, ['https://api.open-meteo.com/v1/forecast?latitude=-33.9&longitude=151.2&current=weather_code,cloud_cover']);
  assert.equal(r.temps, 'pluie');
  assert.equal(await Meteo.demander(0, 0, 0, async () => { throw new Error('hors ligne'); }), null);
});

test('les codes, la péremption et les effets, comme Meteo.kt', () => {
  assert.equal(Meteo.releve(0, 5, 0).temps, 'clair');
  assert.equal(Meteo.releve(3, 100, 0).temps, 'couvert');
  assert.equal(Meteo.releve(75, 100, 0).temps, 'neige');
  assert.equal(Meteo.releve(42, 0, 0), null);
  assert.ok(Meteo.releve(61, 40, 0).couverture >= 0.85);
  const r = Meteo.releve(73, 100, 1_000_000);
  assert.equal(Meteo.aRedemander(r, r.lu + 30 * 60_000), false);
  assert.equal(Meteo.aRedemander(r, r.lu + 61 * 60_000), true);
  assert.equal(Meteo.valable(r, r.lu + 4 * 3600_000), false);
  assert.equal(Ciel.nuagesVisibles(Meteo.effet(Meteo.releve(0, 0, 0)).nuages), 0);
  assert.equal(Ciel.nuagesVisibles(null), 3);
  assert.equal(Ciel.nuagesVisibles(Meteo.effet(Meteo.releve(65, 100, 0)).nuages), Ciel.NUAGES.length);
  // Les mêmes effets et les mêmes constantes que Kotlin.
  const kt = readFileSync(new URL('../../android/app/src/main/java/com/myhitbodedut/Meteo.kt', import.meta.url), 'utf8');
  assert.ok(kt.includes('Temps.COUVERT -> Effet(1.0, 0.6, 0.15, 0.0, 0.0, 0.0, 0.0, false)'));
  assert.deepEqual(Meteo.effet(Meteo.releve(3, 100, 0)), { nuages: 1, gris: 0.6, astre: 0.15, etoiles: 0, pluie: 0, neige: 0, brume: 0, orage: false });
  const page = readFileSync(new URL('../../android/app/src/main/java/com/myhitbodedut/CielPage.kt', import.meta.url), 'utf8');
  assert.ok(page.includes(`const val GOUTTES = ${Ciel.GOUTTES}`) && page.includes(`const val PENTE_PLUIE = ${Ciel.PENTE_PLUIE}f`));
  const vivant = readFileSync(new URL('../../android/app/src/main/java/com/myhitbodedut/CielVivant.kt', import.meta.url), 'utf8');
  assert.ok(vivant.includes(`const val PLUIE_DP_S = ${Ciel.PLUIE_VITESSE}f`) && vivant.includes(`const val NEIGE_DP_S = ${Ciel.NEIGE_VITESSE}f`) && vivant.includes(`const val DANSE_NEIGE_DP = ${Ciel.DANSE_NEIGE}f`));
});

test('chaque texte reste lisible par tous les temps', () => {
  const encres = {
    sombre: [['#E6EFE9', 7], ['#9CB0A6', 4.5], ['#6CD3A8', 4.5], ['#6FB7E8', 4.5], ['#E8B45C', 4.5]],
    clair: [['#172B27', 7], ['#5E706A', 4.5], ['#16775A', 4.5], ['#256A9A', 4.5], ['#8A5A00', 4.5]],
  };
  for (const sombre of [true, false]) for (const code of [3, 45, 65, 75, 99]) for (let e = -20; e <= 50; e += 5) {
    const enc = encres[sombre ? 'sombre' : 'clair'].map(([couleur, seuil]) => ({ couleur, seuil }));
    const t = Ciel.teintesCiel(e, 1, sombre, enc, sombre ? '#101A16' : '#F4F7F2', Meteo.effet(Meteo.releve(code, 100, 0)).gris);
    for (let u = 0; u <= 48; u++) {
      const f = Ciel.degrade(t, u / 48), sn = Ciel.melange(Ciel.melange(f, t.bord, t.bordAlpha), t.corps, t.corpsAlpha);
      for (const c of [f, sn, Ciel.melange(f, t.pluie, t.pluieAlpha), Ciel.melange(sn, t.pluie, t.pluieAlpha), Ciel.melange(f, t.neige, t.neigeAlpha), Ciel.melange(sn, t.neige, t.neigeAlpha)]) {
        assert.ok(Ciel.lisible(c, enc), `code ${code} à ${e}° ${sombre ? 'sombre' : 'clair'} : ${Ciel.hex(c)}`);
      }
    }
  }
});

test('rien ne part sans l\'interrupteur, éteint par défaut ; la CSP l\'autorise', () => {
  const app = readFileSync(new URL('../src/js/app.js', import.meta.url), 'utf8');
  const actualiser = app.slice(app.indexOf('async function actualiserMeteo() {'), app.indexOf('function poserCiel() {'));
  assert.ok(actualiser.includes('if (!store.meteo() || meteoEnCours) return;') && actualiser.includes('if (!lieu) return;'));
  assert.equal(app.split('Meteo.demander(').length - 1, 1);
  const store = readFileSync(new URL('../src/js/store.js', import.meta.url), 'utf8');
  assert.ok(store.includes("meteo: () => get('ciel_meteo', false) === true"));
  const index = readFileSync(new URL('../src/index.html', import.meta.url), 'utf8');
  assert.ok(index.includes('https://api.open-meteo.com'));
  const conf = readFileSync(new URL('../src/confidentialite.html', import.meta.url), 'utf8');
  assert.equal(conf.split('api.open-meteo.com').length - 1, 6);
});
