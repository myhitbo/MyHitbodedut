"""Diagnostic de la musique (13/12) : la version Play n'en joue aucune chez le proprietaire.

Sur l'application installee (depuis l'AAB par bundletool, ou depuis l'APK), ouvre l'ecran
Musique, lance l'ecoute d'essai de plusieurs morceaux, puis une seance avec musique, et releve
a chaque fois ce qu'Android en dit : lecteurs audio actifs (dumpsys audio), journal du lecteur
(MusicPlayer, MediaPlayer, focus), messages a l'ecran. Ecrit tout dans out/musique-<nom>.txt.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import captures as c  # noqa: E402

NOM = os.environ.get("MUSIQUE_NOM", "essai")


def releve(titre):
    c.log(f"--- {titre}")
    lecteurs = c.sh("dumpsys audio | grep -iE 'AudioPlaybackConfiguration|state:' | grep -i myhitbodedut -A0 | head -8")
    actifs = c.sh("dumpsys audio | grep -E 'state:started' | head -8")
    c.log("  lecteurs de l'app :", lecteurs.strip().replace("\n", " | ")[:900] or "aucun")
    c.log("  lecteurs demarres :", actifs.strip().replace("\n", " | ")[:900] or "aucun")
    focus = c.sh("dumpsys audio | grep -A6 'Audio Focus stack entries' | head -8")
    c.log("  focus :", focus.strip().replace("\n", " | ")[:600])
    journal = c.sh("logcat -d -v time | grep -iE 'MusicPlayer|MediaPlayer|NuPlayer|MPEG4Extractor|AudioTrack|AudioFocus|Toast|openRawResourceFd|FileNotFound|myhitbodedut.*(Exception|Error)' | tail -25")
    c.log("  journal :\n    " + journal.strip().replace("\n", "\n    "))
    c.sh("logcat -c")
    r = c.dump()
    if r is not None:
        c.log("  ecran :", c.ecran_texte(r)[:400])


def main():
    c.racine_adb()
    c.log("Android", c.sh("getprop ro.build.version.release").strip(), "API", c.sh("getprop ro.build.version.sdk").strip())
    c.log("paquet installe :", c.sh(f"dumpsys package {c.PKG} | grep -E 'versionCode|versionName|splits|codePath' | head -6").strip())
    c.log("fichiers :", c.sh(f"ls -la $(dirname $(pm path {c.PKG} | head -1 | cut -d: -f2))").strip())
    c.initialiser("fr")
    c.sh("media volume --stream 3 --set 10 || cmd media_session volume --stream 3 --set 10")
    c.sh("logcat -c")

    # 1. L'ecoute d'essai dans l'ecran Musique.
    if not c.activite("MusicActivity"):
        c.log("pas de root : ecran Musique inaccessible")
        return
    c.capture(f"{NOM}-musique")
    for i in (0, 1, 2):
        if not c.toucher(rid="track_play", index=i, attente=4.0):
            c.log(f"  bouton lecture {i} introuvable")
            continue
        c.capture(f"{NOM}-essai-{i}")
        releve(f"essai du morceau {i}")
        c.toucher(rid="track_play", index=i, attente=1.0)

    # 2. Une seance avec musique, comme la recette.
    c.lancer()
    c.toucher(rid="depart_regler", attente=2.5)
    c.toucher(rid="music_button", attente=3.0)
    r = c.dump()
    if r is not None:
        for n in r.iter("node"):
            if n.get("resource-id", "").endswith("/music_switch") and n.get("checked") != "true":
                c.toucher(rid="music_switch", attente=1.5)
    c.toucher(rid="track_title", index=1, attente=2.0)
    c.retour()
    c.pause(2.0)
    if c.trouver(rid="start_session") is None:
        c.toucher(rid="depart_regler", attente=1.5)
    c.toucher(rid="start_session", attente=8.0)
    c.capture(f"{NOM}-seance")
    releve("seance lancee")
    c.log("services :", c.sh(f"dumpsys activity services {c.PKG} | grep -E 'ServiceRecord|isForeground|types=' | head -6").strip())
    c.log("preferences :", c.lire_prefs().replace("\n", " ")[:800])


if __name__ == "__main__":
    os.makedirs(c.OUT, exist_ok=True)
    main()
