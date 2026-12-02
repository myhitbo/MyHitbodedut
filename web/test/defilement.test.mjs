// Le défilement automatique des textes (16/11) : la règle commune à Android, Nokia, iOS et au site.
import assert from 'node:assert/strict';
import test from 'node:test';
import { NIVEAU_DEFAUT, REPOS_MS, SEUIL_GLISSE, aGlisse, borneNiveau, enAttente, pas, vitesse } from '../src/js/defilement.js';
import { readFileSync } from 'node:fs';
import { creeStore, memoire } from '../src/js/store.js';

test('les dix vitesses : 6 × 1,4^(n−1) px/s', () => {
  const attendu = [6, 8.4, 11.76, 16.46, 23.05, 32.27, 45.18, 63.25, 88.55, 123.97];
  for (let n = 1; n <= 10; n++) assert.ok(Math.abs(vitesse(n) - attendu[n - 1]) < 0.01, `niveau ${n} : ${vitesse(n)}`);
  // Hors bornes : ramené à 1 ou 10.
  assert.equal(vitesse(0), vitesse(1));
  assert.equal(vitesse(42), vitesse(10));
  assert.equal(vitesse('x'), vitesse(NIVEAU_DEFAUT));
});

test('la vitesse suit la taille du texte : autant de lignes par minute', () => {
  assert.ok(Math.abs(vitesse(3, 1.5) - vitesse(3) * 1.5) < 1e-9);
  assert.ok(Math.abs(vitesse(5, 0.8) - vitesse(5) * 0.8) < 1e-9);
  assert.equal(vitesse(3, 0), vitesse(3));
});

test('le niveau est entier, entre 1 et 10', () => {
  assert.equal(NIVEAU_DEFAUT, 3);
  assert.equal(borneNiveau(0), 1);
  assert.equal(borneNiveau(11), 10);
  assert.equal(borneNiveau(4.4), 4);
  assert.equal(borneNiveau(undefined), 3);
});

test('les fractions de pixel s’accumulent, les longs écarts sont bornés', () => {
  // 6 px/s à 60 images/s : 0,1 px par image, un pixel toutes les dix images.
  let r = 0;
  let total = 0;
  for (let i = 0; i < 600; i++) { const p = pas(r, 1000 / 60, 6); r = p.reste; total += p.pixels; }
  assert.ok(total >= 59 && total <= 60, String(total));
  assert.ok(r >= 0 && r < 1);
  // Retour de veille : 10 s d'écart ne valent que 100 ms.
  assert.equal(pas(0, 10000, 100).pixels, 10);
  assert.equal(pas(0.5, -5, 100).pixels, 0);
});

test('le niveau est gardé dans le store, borné, 3 par défaut', () => {
  const store = creeStore(memoire());
  assert.equal(store.lectureDefilementVitesse(), 3);
  store.setLectureDefilementVitesse(7);
  assert.equal(store.lectureDefilementVitesse(), 7);
  store.setLectureDefilementVitesse(15);
  assert.equal(store.lectureDefilementVitesse(), 10);
  store.setLectureDefilementVitesse(-2);
  assert.equal(store.lectureDefilementVitesse(), 1);
});

test('glisser le texte à la main ne l’arrête pas, il attend puis repart (02/12)', () => {
  // Le doigt qui glisse, vers le bas comme vers le haut ; celui qui touche à peine reste un toucher.
  assert.equal(aGlisse({ x: 100, y: 400 }, { x: 100, y: 380 }), true);
  assert.equal(aGlisse({ x: 100, y: 200 }, { x: 100, y: 260 }), true);
  assert.equal(aGlisse({ x: 100, y: 400 }, { x: 104, y: 406 }), false);
  assert.equal(SEUIL_GLISSE, 10);
  // Le doigt posé : il attend, aussi longtemps qu’il reste.
  assert.equal(enAttente({ glisse: false }, -Infinity, 1e9), true);
  // Levé après un glissé : il attend que le texte se pose (rien n’a bougé depuis REPOS_MS), puis repart.
  assert.equal(enAttente(null, 1000, 1000 + REPOS_MS - 1), true);
  assert.equal(enAttente(null, 1000, 1000 + REPOS_MS), false);
  // Sans main sur le texte, il avance.
  assert.equal(enAttente(null, -Infinity, 0), false);
});

test('la main sur le texte : le toucher arrête, le glissé met en attente (02/12)', () => {
  const app = readFileSync(new URL('../src/js/app.js', import.meta.url), 'utf8');
  const leve = app.slice(app.indexOf('function leveLaMain('), app.indexOf('\n}\n', app.indexOf('function leveLaMain(')));
  assert.match(leve, /if \(doigt\.glisse\) etat\.main = performance\.now\(\);\s*else arreteDefilement\(\);/);
  const avance = app.slice(app.indexOf('function avanceDefilement('), app.indexOf('\n}\n', app.indexOf('function avanceDefilement(')));
  assert.match(avance, /if \(enAttente\(etat\.doigt, etat\.main, t\)\) \{\s*etat\.dernier = null;/);
  // La molette et les flèches ne l’arrêtent plus : elles le mettent en attente.
  const main = app.slice(app.indexOf('function mainSurLeTexte('), app.indexOf('function leveLaMain('));
  assert.doesNotMatch(main.slice(main.indexOf("case 'wheel'")), /arreteDefilement/);
  for (const evt of ['touchstart', 'touchmove', 'touchend', 'pointerdown', 'pointerup', 'wheel', 'keydown', 'scroll']) {
    assert.match(app, new RegExp(`'${evt}'[^\\n]*\\]\\) \\{\\n  document\\.addEventListener\\(evt, mainSurLeTexte`), evt);
  }
});
