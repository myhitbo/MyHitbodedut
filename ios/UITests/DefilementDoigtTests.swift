import XCTest

/// Le défilement automatique sous le doigt (02/12). Le propriétaire : « en cas de scroll down le défilement
/// automatique s'arrête ». Faire glisser le texte soi-même, vers le bas puis vers le haut, ne l'arrête plus : il
/// attend, puis repart d'où le texte s'est posé. Un toucher sans glisser l'arrête toujours (DefilementAutoVue.swift :
/// `ToucherDuTexte`, la phase de la liste ; le modèle, DefilementAutoTests).
///
/// Sur un texte du siddour (Cha'harit), la barre de lecture dépliée (« -capture lecteur-barre », App/Captures.swift).
/// Le défilement est en marche tant que la commande « Arrêter le défilement » est là, et le texte bouge : deux
/// photographies de l'écran à une seconde et demie d'écart diffèrent.
final class DefilementDoigtTests: XCTestCase {

    override func setUp() {
        continueAfterFailure = false
    }

    func testGlisserLeTexteNeLArretePasUnToucherLArrete() throws {
        // Un lancement à blanc : le tout premier, juste après l'installation, ne recevait pas ses arguments
        // (LibellesTests, AuditAccessibiliteTests). Sans lui, l'app s'ouvrait sur la présentation, en anglais, sans la
        // démonstration, et le bouton du défilement ne venait jamais (CI du 02/12 après-midi, sur main comme ici).
        let premier = XCUIApplication()
        premier.launchArguments = ["-capture", "jour", "-captureDemo"]
        premier.launch()
        Thread.sleep(forTimeInterval: 3)
        premier.terminate()

        let app = XCUIApplication()
        app.launchArguments = ["-capture", "lecteur-barre", "-captureDemo", "-AppleLanguages", "(fr)", "-AppleLocale", "fr_FR"]
        app.launch()

        let lancer = app.buttons["Défilement automatique"].firstMatch
        if !lancer.waitForExistence(timeout: 60) {
            // Ce qui est à l'écran à la place, dans le journal de la CI (doigt.log) : les boutons, puis l'arbre.
            for bouton in app.buttons.allElementsBoundByIndex {
                print("BOUTON\t\(bouton.label)\t\(bouton.identifier)\t\(bouton.frame)")
            }
            print("ARBRE\n\(app.debugDescription)")
            XCTFail("le bouton du défilement automatique n'est pas venu")
            return
        }
        lancer.tap()
        let arreter = app.buttons["Arrêter le défilement"].firstMatch
        XCTAssertTrue(arreter.waitForExistence(timeout: 10), "le défilement n'a pas démarré")
        XCTAssertTrue(bouge(app), "le texte ne défile pas au départ")

        let fenetre = app.windows.firstMatch
        let point = { (y: Double) in fenetre.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: y)) }
        // Vers le bas du texte (le doigt monte), puis vers le haut (le doigt descend), d'un geste vif : l'élan aussi.
        for (sens, depart, arrivee) in [("vers le bas", 0.70, 0.40), ("vers le haut", 0.40, 0.60)] {
            point(depart).press(forDuration: 0.05, thenDragTo: point(arrivee), withVelocity: .fast, thenHoldForDuration: 0)
            // L'élan fini, le texte posé, il repart.
            sleep(3)
            print("GLISSE\t\(sens)\t\(arreter.exists ? "en marche" : "arrêté")")
            XCTAssertTrue(arreter.exists, "glisser le texte \(sens) arrête le défilement")
            XCTAssertTrue(bouge(app), "après un glissé \(sens), le texte ne repart pas")
        }

        // Un toucher sans glisser l'arrête.
        point(0.5).tap()
        let parti = expectation(for: NSPredicate(format: "exists == false"), evaluatedWith: arreter)
        wait(for: [parti], timeout: 5)
        print("TOUCHER\tarrêté")
    }

    /// Le texte bouge : deux photographies de l'écran, à une seconde et demie d'écart, diffèrent.
    private func bouge(_ app: XCUIApplication) -> Bool {
        let avant = app.screenshot().pngRepresentation
        Thread.sleep(forTimeInterval: 1.5)
        return app.screenshot().pngRepresentation != avant
    }
}
