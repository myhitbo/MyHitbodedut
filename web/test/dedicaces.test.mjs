// Les dédicaces fixes (01/12) : une par écran, dans chaque langue, les noms tels que donnés.
import { test } from 'node:test';
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { litChaines } from '../tools/chaines.mjs';

const lire = (chemin) => readFileSync(new URL(`../../${chemin}`, import.meta.url), 'utf8');
const RES = 'android/app/src/main/res/';
const LANGUES = { fr: 'values', en: 'values-en', he: 'values-iw', es: 'values-es', ar: 'values-ar-rTN' };
const chaines = Object.fromEntries(Object.entries(LANGUES).map(([l, d]) => [l, litChaines(lire(`${RES}${d}/strings.xml`)).chaines]));
const CLES = ['dedicace_accueil', 'dedicace_leilouy_nichmat', 'dedicace_philippe', 'dedicace_diane', 'dedicace_famille', 'dedicace_avraham_leah'];
const texte = (l, cle) => { const v = chaines[l][cle]; return typeof v === 'string' ? v : v?.texte ?? String(v); };

test('chaque dédicace existe dans chaque langue', () => {
  for (const l of Object.keys(LANGUES)) for (const cle of CLES) assert.ok(chaines[l][cle] && texte(l, cle).trim(), `${cle} manque en ${l}`);
});

test('les noms ne sont ni traduits ni altérés', () => {
  for (const l of ['fr', 'en', 'es']) {
    assert.match(texte(l, 'dedicace_leilouy_nichmat'), /Patricia bat Moshe ve Feigele/);
    assert.match(texte(l, 'dedicace_accueil'), /Alexandre/);
    assert.match(texte(l, 'dedicace_philippe'), /Philippe/);
    assert.match(texte(l, 'dedicace_avraham_leah'), /Avraham ben Avigail Suzanne Sultana\n.*Leah Shayna bat Véronique Sarah/);
    assert.match(texte(l, 'dedicace_diane'), /Diane bat Patricia.*Jonathan.*Ruben, Raphaël .* Elsa/);
  }
  assert.match(texte('he', 'dedicace_leilouy_nichmat'), /לעילוי נשמת\nפטרישיה בת משה ופייגלה/);
  assert.match(texte('he', 'dedicace_accueil'), /אלכסנדר/);
  // ת.נ.צ.ב.ה sous le Léïlouy Nichmat, dans toutes les langues.
  for (const l of Object.keys(LANGUES)) assert.match(texte(l, 'dedicace_leilouy_nichmat'), /ת\.נ\.צ\.ב\.ה$/);
});

test('chaque dédicace a son écran, sur Android comme sur le site', () => {
  const app = lire('web/src/js/app.js');
  const layouts = ['activity_main', 'activity_library', 'activity_zmanim', 'activity_journal', 'activity_settings', 'activity_parcours']
    .map((f) => lire(`${RES}layout/${f}.xml`)).join('\n');
  for (const cle of CLES) {
    assert.ok(app.includes(`dedicace('${cle}')`), `${cle} absente du site`);
    assert.ok(layouts.includes(`@string/${cle}`), `${cle} absente d'Android`);
  }
});
