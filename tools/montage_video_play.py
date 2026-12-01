#!/usr/bin/env python3
"""Montage de la video des services de premier plan (play/CONSOLE.md § 3.9).

  montage.py <dossier des films> <sortie.mp4>

Image verticale 1080 x 1920 : chapitre et legende en haut, l'ecran filme tel quel dans un cadre de
telephone, cartons avec l'icone, fondus entre les sequences. Demande Pillow et les polices Inter.

Lit journal.txt (les reperes « film <nom> t=… : … » poses par recette.py), pose chaque sequence
sous un bandeau de legendes en anglais, intercale trois cartons, et assemble le tout.
"""
import os
import re
import subprocess
import sys
import textwrap

POLICE = "/usr/share/fonts/opentype/inter/Inter-SemiBold.otf"
POLICE_TITRE = "/usr/share/fonts/opentype/inter/Inter-Bold.otf"
POLICE_LEGERE = "/usr/share/fonts/opentype/inter/Inter-Medium.otf"
ICONE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "play", "icone-512.png")
# Une image verticale 1080 x 1920 (9:16) : le chapitre et la legende en haut, le telephone dessous,
# l'ecran filme tel quel (rien n'est retouche dans l'image de l'application).
L, H = 1080, 1920
ECRAN_H = 1420
ECRAN_L = round(ECRAN_H * 720 / 1600 / 2) * 2
ECRAN_X, ECRAN_Y = (L - ECRAN_L) // 2, 440
RAYON = 46
FOND = "0x143d31"
FOND_HAUT, FOND_BAS = (24, 74, 58), (9, 31, 25)
ACCENT = "0x9fd8b8"
FONDU = 0.45
CARTON_ICONE = 220
CHAPITRES = {"video-seance": "1 · SESSION TIMER", "video-barriere": "2 · MORNING GATE"}

# Par film : (debut du repere, legende, avance). Le repere est note apres l'attente qui suit le
# geste ; l'avance (en secondes) ramene la legende au moment du geste.
LEGENDES = {
    "video-seance-1": [
        ("accueil", "1 · SESSION TIMER\nThe Today screen of the app.", 9),
        ("volet", "The user opens the start panel: length, topic, music.", 2.8),
        ("musique", "Music screen: the user picks the track that will play during the session.", 3.2),
        ("retour au volet", "Back to the start panel, with the chosen track.", 2.5),
        ("seance lancee", "The user taps Start. A foreground service runs the countdown and plays the chosen track.", 3.2),
        ("notification", "Its notification shows the time left.", 0.3),
    ],
    "video-seance-2": [
        ("ecran rallume", "The screen was turned off for 30 seconds, phone put down, and is turned on again.", 9),
        ("seance toujours en cours", "The session kept running with the screen off: the countdown has moved on.", 3.5),
        ("notification apres l'ecran eteint", "The notification is still there, with the time left.", 0.3),
    ],
    "video-barriere-1": [
        ("accueil", "2 · MORNING GATE\nA self-discipline tool the user sets up for themselves.", 9),
        ("reglages", "Settings. The card “Permissions” is at the bottom.", 3.2),
        ("carte des autorisations", "Card “Permissions”: the user taps Grant for “Display over other apps”.", 0.5),
        ("divulgation", "An in-app disclosure comes first: what is used, why, and how to turn it off.", 3.2),
        ("ecran d'Android", "Then the user allows it in the Android screen.", 3.2),
        ("retour dans l'application", "Back in the app: granted.", 1.5),
    ],
    "video-barriere-2": [
        ("carte des autorisations", "Same for “Usage access”: the user taps Grant.", 9),
        ("divulgation", "The in-app disclosure: only the app in the foreground is read; nothing is recorded or sent.", 3.2),
        ("ecran d'Android", "The user allows it in the Android screen.", 3.2),
        ("retour dans l'application", "Back in the app: both accesses are granted.", 1.5),
    ],
    "video-barriere-3": [
        ("cherche", "Up to the card “I am with Hashem”.", 9),
        ("carte du mode", "Card “I am with Hashem”: the user turns the gate on.", 0.5),
        ("mode allume", "The gate is on.", 2.7),
        ("liste des applications", "The user picks the apps the gate applies to.", 4.2),
        ("application choisie", "One app is picked: Chrome.", 2.7),
        ("etat", "Status card: the gate acts during the hours the user set, until the practice of the day is done.", 0.5),
        ("notification du mode", "Its service keeps a permanent notification while it runs.", 0.3),
    ],
    "video-barriere-4": [
        ("application ouverte", "The user opens the app they picked…", 9),
        ("ecran de garde", "…and the gate appears in front of it.", 6.5),
        ("fait sans le telephone", "“Done without the phone”: the gate goes away and the app is there.", 4.2),
        ("retour dans MyHitbodedut", "Back in MyHitbodedut, Settings.", 4.0),
        ("carte du mode, pour couper", "The user can switch the gate off at any time.", 0.5),
        ("mode coupe", "The gate is off.", 2.7),
        ("plus de notification", "Its service has stopped: the notification is gone.", 0.3),
    ],
}

CARTONS = {
    "debut": ("MyHitbodedut", "Foreground services demo\n\n1 · Session timer\n(special use + media playback)\n\n2 · Morning gate\n(special use)\n\nRecorded on an Android emulator,\nwithout sound."),
    "barriere": ("2 · Morning gate", "The user turns it on for themselves,\npicks the apps it applies to,\nand can switch it off at any time.\n\nBoth accesses are requested\nafter an in-app disclosure."),
    "fin": ("MyHitbodedut", "Both services start from a user action,\nshow a notification while they run,\nand stop when the user says so.\n\nNo usage data leaves the device."),
}


def reperes(journal, nom):
    sortie = []
    for ligne in open(journal, encoding="utf-8"):
        m = re.match(rf"\s+film {re.escape(nom)} t=([\d.]+) : (.*)", ligne)
        if m:
            sortie.append((float(m.group(1)), m.group(2).strip()))
    return sortie


def duree(fichier):
    r = subprocess.run(["ffprobe", "-v", "error", "-show_entries", "format=duration", "-of", "csv=p=0", fichier],
                       capture_output=True, text=True)
    return float(r.stdout.strip() or 0)


def echappe(chemin):
    return chemin.replace("\\", "\\\\").replace(":", "\\:").replace("'", "\\'")


COMPTEUR = [0]


def fondu_alpha(a, b, f=0.3):
    """Opacite d'un texte visible de a a b, avec un fondu de f secondes a chaque bout."""
    return (f"'if(lt(t,{a:.2f}),0,if(lt(t,{a + f:.2f}),(t-{a:.2f})/{f},"
            f"if(lt(t,{b - f:.2f}),1,if(lt(t,{b:.2f}),({b:.2f}-t)/{f},0))))'")


def lignes_centrees(lignes, y0, taille, pas, police, couleur, travail, quand=None, ombre=True):
    """Un filtre drawtext par ligne, chacune centree (drawtext aligne a gauche un bloc de lignes)."""
    filtres = []
    for i, ligne in enumerate(lignes):
        if not ligne.strip():
            continue
        COMPTEUR[0] += 1
        fichier = os.path.join(travail, f"texte-{COMPTEUR[0]:04d}.txt")
        with open(fichier, "w", encoding="utf-8") as f:
            f.write(ligne)
        filtre = (f"drawtext=fontfile={echappe(police)}:textfile={echappe(fichier)}:fontcolor={couleur}:"
                  f"fontsize={taille}:x=(w-text_w)/2:y={y0 + i * pas}")
        if ombre:
            filtre += ":shadowcolor=black@0.35:shadowx=0:shadowy=3"
        if quand:
            filtre += f":alpha={fondu_alpha(*quand)}"
        filtres.append(filtre)
    return filtres


def decor(travail):
    """Le fond (degrade, halo, cadre du telephone et son ombre) et le masque aux coins arrondis de l'ecran."""
    from PIL import Image, ImageDraw, ImageFilter
    fond_png, masque_png = os.path.join(travail, "fond.png"), os.path.join(travail, "masque.png")
    if os.path.exists(fond_png) and os.path.exists(masque_png):
        return fond_png, masque_png
    fond = Image.new("RGB", (L, H))
    d = ImageDraw.Draw(fond)
    for y in range(H):
        k = y / (H - 1)
        d.line([(0, y), (L, y)], fill=tuple(round(a + (b - a) * k) for a, b in zip(FOND_HAUT, FOND_BAS)))
    halo = Image.new("L", (L, H), 0)
    ImageDraw.Draw(halo).ellipse((L // 2 - 520, ECRAN_Y + 200, L // 2 + 520, ECRAN_Y + 1200), fill=70)
    fond.paste(Image.new("RGB", (L, H), (120, 200, 160)), (0, 0), halo.filter(ImageFilter.GaussianBlur(160)))
    fond.save(os.path.join(travail, "fond-carton.png"))
    icone = Image.open(ICONE).convert("RGBA").resize((CARTON_ICONE * 4, CARTON_ICONE * 4), Image.LANCZOS)
    coins = Image.new("L", icone.size, 0)
    ImageDraw.Draw(coins).rounded_rectangle((0, 0, icone.width - 1, icone.height - 1), icone.width * 22 // 100, fill=255)
    icone.putalpha(coins)
    icone.resize((CARTON_ICONE, CARTON_ICONE), Image.LANCZOS).save(os.path.join(travail, "icone.png"))
    bord = 16
    cadre = (ECRAN_X - bord, ECRAN_Y - bord, ECRAN_X + ECRAN_L + bord, ECRAN_Y + ECRAN_H + bord)
    ombre = Image.new("L", (L, H), 0)
    ImageDraw.Draw(ombre).rounded_rectangle((cadre[0] + 6, cadre[1] + 28, cadre[2] - 6, cadre[3] + 28), RAYON + bord, fill=150)
    fond.paste(Image.new("RGB", (L, H), (0, 0, 0)), (0, 0), ombre.filter(ImageFilter.GaussianBlur(34)))
    d = ImageDraw.Draw(fond)
    d.rounded_rectangle(cadre, RAYON + bord, fill=(14, 16, 18), outline=(70, 86, 80), width=3)
    fond.save(fond_png)
    masque = Image.new("L", (ECRAN_L * 4, ECRAN_H * 4), 0)
    ImageDraw.Draw(masque).rounded_rectangle((0, 0, ECRAN_L * 4 - 1, ECRAN_H * 4 - 1), RAYON * 4, fill=255)
    masque.resize((ECRAN_L, ECRAN_H), Image.LANCZOS).save(masque_png)
    return fond_png, masque_png


def pastille(texte, x, y, taille, travail, couleur_fond, couleur_texte, quand=None, droite=False):
    """Un texte dans une pastille (drawtext avec boite)."""
    COMPTEUR[0] += 1
    fichier = os.path.join(travail, f"texte-{COMPTEUR[0]:04d}.txt")
    open(fichier, "w", encoding="utf-8").write(texte)
    px = f"{x}-text_w" if droite else ("(w-text_w)/2" if x is None else str(x))
    filtre = (f"drawtext=fontfile={echappe(POLICE_TITRE)}:textfile={echappe(fichier)}:fontcolor={couleur_texte}:"
              f"fontsize={taille}:x={px}:y={y}:box=1:boxcolor={couleur_fond}:boxborderw={taille // 2}|{taille}")
    if quand:
        filtre += f":alpha={fondu_alpha(*quand)}"
    return filtre


VITE = 4.0


def encode(commande_debut, sortie, crf=18):
    return commande_debut + ["-r", "30", "-an", "-c:v", "libx264", "-preset", "slow", "-crf", str(crf),
                             "-profile:v", "high", "-pix_fmt", "yuv420p", sortie]


def sequence(dossier, nom, travail, decalage=-0.8):
    """Une sequence dans son decor. decalage : screenrecord demarre un peu apres le repere « debut ».
    Les recherches dans la page (reperes « cherche » … « trouve ») passent en accelere."""
    source = os.path.join(dossier, nom + ".mp4")
    if not os.path.exists(source) or os.path.getsize(source) < 20000:
        print("  absente :", nom)
        return None
    total = duree(source)
    marques = [(max(0.0, t + decalage), texte) for t, texte in reperes(os.path.join(dossier, "journal.txt"), nom)]
    fin_film = min(total, next((t for t, texte in marques if texte == "fin"), total) + 0.5)
    # Les plages a accelerer : une recherche de plus de 5 s, moins une seconde a chaque bout.
    rapides, depuis = [], None
    for t, texte in marques:
        if texte == "cherche" and depuis is None:
            depuis = t
        elif texte == "trouve" and depuis is not None:
            if t - depuis > 5.0 and t < fin_film:
                rapides.append((depuis + 1.0, t - 1.0))
            depuis = None
    # Les morceaux : (debut, fin, vitesse), et la conversion du temps du film en temps du montage.
    morceaux, curseur = [], 0.0
    for a, b in rapides:
        if a > curseur:
            morceaux.append((curseur, a, 1.0))
        morceaux.append((a, b, VITE))
        curseur = b
    if fin_film > curseur:
        morceaux.append((curseur, fin_film, 1.0))

    def monte(t):
        sortie = 0.0
        for a, b, v in morceaux:
            if t >= b:
                sortie += (b - a) / v
            elif t > a:
                sortie += (t - a) / v
        return sortie

    longueur = monte(fin_film) + 1.0
    chaines = []
    for i, (a, b, v) in enumerate(morceaux):
        chaines.append(f"[0:v]trim=start={a:.3f}:end={b:.3f},setpts=(PTS-STARTPTS)/{v:.1f},fps=30[m{i}]")
    # Une seconde de plus sur la derniere image, pour lire la derniere legende.
    chaines.append("".join(f"[m{i}]" for i in range(len(morceaux))) + f"concat=n={len(morceaux)}:v=1:a=0,"
                   f"tpad=stop_mode=clone:stop_duration=1[film]")
    chaines.append(f"[film]scale={ECRAN_L}:{ECRAN_H}:flags=lanczos,format=rgba[f]")
    chaines.append("[2:v]format=gray[masque]")
    chaines.append("[f][masque]alphamerge[ecran]")
    chaines.append(f"[1:v][ecran]overlay={ECRAN_X}:{ECRAN_Y}:shortest=1,format=yuv420p[scene]")

    chapitre = next((v for k, v in CHAPITRES.items() if nom.startswith(k)), "")
    plages = []
    for cle, legende, avance in LEGENDES.get(nom, []):
        t = next((t for t, texte in marques if texte.startswith(cle)), None)
        if t is not None:
            plages.append([max(0.0, t - avance), legende])
    plages.sort()
    filtres = []
    if chapitre:
        filtres.append(pastille(chapitre, None, 92, 30, travail, "0x0b2a21@0.9", ACCENT))
    for i, (debut, legende) in enumerate(plages):
        fin = monte(plages[i + 1][0]) if i + 1 < len(plages) else longueur
        debut = 0.0 if i == 0 else monte(debut)
        lignes = []
        for bloc in legende.split("\n"):
            if chapitre and bloc.strip().upper() == chapitre:
                continue
            lignes += textwrap.wrap(bloc, 34) or [""]
        y = 190 + (210 - len(lignes) * 62) // 2
        filtres += lignes_centrees(lignes, y, 46, 62, POLICE, "white", travail,
                                   quand=(debut, fin + (0.3 if i + 1 < len(plages) else 0)))
    for a, b in rapides:
        filtres.append(pastille(f"▶▶  ×{VITE:.0f}", ECRAN_X + ECRAN_L - 28, ECRAN_Y + 30, 30, travail,
                                "black@0.6", "white", quand=(monte(a), monte(b)), droite=True))
    filtres.append(f"fade=t=in:st=0:d={FONDU}:color={FOND}")
    filtres.append(f"fade=t=out:st={longueur - FONDU:.2f}:d={FONDU}:color={FOND}")
    chaines.append("[scene]" + ",".join(filtres) + "[sortie]")
    sortie = os.path.join(travail, nom + ".mp4")
    script = os.path.join(travail, nom + "-filtres.txt")
    open(script, "w", encoding="utf-8").write(";\n".join(chaines))
    fond_png, masque_png = decor(travail)
    commande = encode(["ffmpeg", "-y", "-v", "error", "-i", source, "-loop", "1", "-framerate", "30", "-i", fond_png,
                       "-loop", "1", "-framerate", "30", "-i", masque_png,
                       "-filter_complex_script", script, "-map", "[sortie]", "-t", f"{longueur:.2f}"], sortie)
    r = subprocess.run(commande, capture_output=True, text=True)
    if r.returncode != 0:
        print("  ffmpeg :", r.stderr[-900:])
        return None
    print(f"  {nom} : {duree(source):.0f} s -> {duree(sortie):.1f} s, {len(plages)} legendes, {len(rapides)} accelerees")
    return sortie


def carton(cle, travail, secondes=5.0):
    titre, corps = CARTONS[cle]
    sortie = os.path.join(travail, f"carton-{cle}.mp4")
    lignes = corps.split("\n")
    icone = CARTON_ICONE
    haut = (H - (icone + 60 + 110 + len(lignes) * 60)) // 2
    filtres = lignes_centrees([titre], haut + icone + 60, 76, 0, POLICE_TITRE, "white", travail)
    filtres += lignes_centrees(lignes, haut + icone + 60 + 130, 42, 60, POLICE_LEGERE, "0xdff3e6", travail)
    decor(travail)
    fond_png, icone_png = os.path.join(travail, "fond-carton.png"), os.path.join(travail, "icone.png")
    graphe = (f"[0:v]format=rgba[f];[2:v]format=rgba[i];"
              f"[f][i]overlay=(W-w)/2:{haut}:shortest=1,format=yuv420p," + ",".join(filtres) +
              f",fade=t=in:st=0:d={FONDU}:color={FOND},fade=t=out:st={secondes - FONDU:.2f}:d={FONDU}:color={FOND}[sortie]")
    commande = encode(["ffmpeg", "-y", "-v", "error", "-loop", "1", "-framerate", "30", "-i", fond_png,
                       "-f", "lavfi", "-i", "anullsrc", "-loop", "1", "-framerate", "30", "-i", icone_png,
                       "-filter_complex", graphe, "-map", "[sortie]", "-t", f"{secondes:.2f}"], sortie)
    r = subprocess.run(commande, capture_output=True, text=True)
    if r.returncode != 0:
        print("  ffmpeg carton :", r.stderr[-600:])
        return None
    return sortie


def assembler(morceaux, sortie, travail):
    liste = os.path.join(travail, "liste.txt")
    with open(liste, "w", encoding="utf-8") as f:
        for m in morceaux:
            f.write(f"file '{m}'\n")
    r = subprocess.run(["ffmpeg", "-y", "-v", "error", "-f", "concat", "-safe", "0", "-i", liste, "-c", "copy",
                        "-movflags", "+faststart", sortie], capture_output=True, text=True)
    if r.returncode != 0:
        print("  ffmpeg assemblage :", r.stderr[-800:])
        return False
    print(f"{sortie} : {duree(sortie):.1f} s, {os.path.getsize(sortie) / 1e6:.1f} Mo")
    return True


def main():
    dossier, sortie = sys.argv[1], sys.argv[2]
    parties = sys.argv[3:] or ["seance", "barriere"]
    travail = os.path.join(os.path.dirname(os.path.abspath(sortie)), "montage-" + os.path.splitext(os.path.basename(sortie))[0])
    os.makedirs(travail, exist_ok=True)
    morceaux = [carton("debut", travail, 6.0)] if len(parties) > 1 else []
    if "seance" in parties:
        morceaux += [sequence(dossier, n, travail) for n in ("video-seance-1", "video-seance-2")]
    if "barriere" in parties:
        if len(parties) > 1:
            morceaux.append(carton("barriere", travail, 5.0))
        morceaux += [sequence(dossier, n, travail) for n in ("video-barriere-1", "video-barriere-2", "video-barriere-3", "video-barriere-4")]
    if len(parties) > 1:
        morceaux.append(carton("fin", travail, 5.0))
    morceaux = [m for m in morceaux if m]
    assembler(morceaux, sortie, travail)


if __name__ == "__main__":
    main()
