package org.mgd.lwjgl.affichage.tetehaute;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mgd.lwjgl.commun.Rectangle;

import java.util.List;
import java.util.stream.Stream;

class PlacementBulleTest {
    static Stream<Cas> positionsSelonLesBords() {
        return Stream.of(
                new Cas(new Rectangle(50, 50, 20, 20), 40, 20, 200, 100, new Rectangle(75, 50, 40, 20)),
                new Cas(new Rectangle(160, 50, 20, 20), 40, 20, 200, 100, new Rectangle(115, 50, 40, 20)),
                new Cas(new Rectangle(40, 50, 20, 20), 45, 25, 100, 120, new Rectangle(40, 75, 45, 25)),
                new Cas(new Rectangle(40, 50, 20, 20), 45, 25, 100, 95, new Rectangle(40, 20, 45, 25)));
    }

    static Stream<CasDecalage> decalagesSelonLaDirection() {
        return Stream.of(
                new CasDecalage(new Rectangle(50, 50, 20, 20), 20, 20, 200, 200,
                        new Rectangle(75, 54, 10, 20), new Rectangle(25, 50, 20, 20)),
                new CasDecalage(new Rectangle(70, 50, 20, 20), 20, 20, 100, 100,
                        new Rectangle(50, 54, 10, 20), new Rectangle(70, 75, 20, 20)),
                new CasDecalage(new Rectangle(40, 50, 20, 20), 45, 20, 100, 150,
                        new Rectangle(44, 78, 20, 10), new Rectangle(40, 25, 45, 20)),
                new CasDecalage(new Rectangle(40, 50, 20, 20), 45, 25, 100, 95,
                        new Rectangle(44, 30, 20, 10), new Rectangle(40, 0, 45, 25)));
    }

    @ParameterizedTest
    @MethodSource("positionsSelonLesBords")
    void choisitLePremierCoteDisponible(Cas cas) {
        Rectangle resultat = PlacementPanneau.calculer(cas.ancre, cas.largeur, cas.hauteur,
                cas.largeurEcran, cas.hauteurEcran, 5, List.of());
        Assertions.assertAll(
                () -> Assertions.assertEquals(cas.attendu, resultat),
                () -> Assertions.assertTrue(resultat.dans(cas.largeurEcran, cas.hauteurEcran)));
    }

    @Test
    void choisitUnCotePlusProcheQueLesObstaclesSuccessifs() {
        Rectangle resultat = PlacementPanneau.calculer(new Rectangle(10, 10, 20, 20), 20, 20, 200, 100, 5,
                List.of(new Rectangle(40, 10, 10, 20), new Rectangle(60, 10, 20, 20)));
        Assertions.assertEquals(new Rectangle(10, 35, 20, 20), resultat);
    }

    @Test
    void decaleAuDelaDesObstaclesSuccessifsQuandLesAutresCotesSontBloques() {
        Rectangle resultat = PlacementPanneau.calculer(new Rectangle(10, 10, 20, 20), 20, 20, 200, 45, 5,
                List.of(new Rectangle(40, 0, 10, 45), new Rectangle(60, 0, 20, 45)));
        Assertions.assertEquals(new Rectangle(85, 10, 20, 20), resultat);
    }

    @Test
    void essaieLaGaucheQuandUnObstacleBloqueLaDroite() {
        Rectangle resultat = PlacementPanneau.calculer(new Rectangle(60, 10, 20, 20), 30, 20, 120, 100, 5,
                List.of(new Rectangle(90, 10, 30, 20)));
        Assertions.assertEquals(new Rectangle(25, 10, 30, 20), resultat);
    }

    @Test
    void choisitLeCandidatDansLEcranSiAucunCoteNeConvient() {
        Rectangle resultat = PlacementPanneau.calculer(new Rectangle(40, 40, 20, 20), 90, 90, 100, 100, 5, List.of());
        Assertions.assertAll(
                () -> Assertions.assertEquals(new Rectangle(10, 10, 90, 90), resultat),
                () -> Assertions.assertTrue(resultat.dans(100, 100)));
    }

    @Test
    void choisitLeCandidatDansLEcranLePlusProcheSiLesObstaclesBloquentTout() {
        Rectangle ancre = new Rectangle(40, 40, 20, 20);
        Rectangle obstacle = new Rectangle(0, 0, 100, 100);
        Rectangle resultat = PlacementPanneau.calculer(ancre, 20, 20, 100, 100, 5, List.of(obstacle));
        Assertions.assertAll(
                () -> Assertions.assertEquals(new Rectangle(40, 40, 20, 20), resultat),
                () -> Assertions.assertTrue(resultat.dans(100, 100)),
                () -> Assertions.assertTrue(resultat.intersecte(obstacle, 5)));
    }

    @Test
    void conserveLePremierCandidatSiAucunNeTientDansLEcran() {
        Rectangle resultat = PlacementPanneau.calculer(new Rectangle(40, 40, 20, 20), 110, 110, 100, 100, 5, List.of());
        Assertions.assertAll(
                () -> Assertions.assertEquals(new Rectangle(-75, -75, 110, 110), resultat),
                () -> Assertions.assertFalse(resultat.dans(100, 100)));
    }

    @Test
    void autoriseLaDistanceExactementEgaleALaMarge() {
        Rectangle resultat = PlacementPanneau.calculer(new Rectangle(10, 10, 20, 20), 20, 20, 100, 100, 5,
                List.of(new Rectangle(60, 10, 10, 20)));
        Assertions.assertEquals(new Rectangle(35, 10, 20, 20), resultat);
    }

    @ParameterizedTest
    @MethodSource("decalagesSelonLaDirection")
    void respecteLaMargeEnChoisissantLeCoteLePlusProche(CasDecalage cas) {
        Rectangle resultat = PlacementPanneau.calculer(cas.ancre, cas.largeur, cas.hauteur,
                cas.largeurEcran, cas.hauteurEcran, 5, List.of(cas.obstacle));
        Assertions.assertAll(
                () -> Assertions.assertEquals(cas.attendu, resultat),
                () -> Assertions.assertFalse(resultat.intersecte(cas.obstacle, 5)));
    }

    @Test
    void changeDeCoteLorsqueLaDistanceEstInferieureALaMarge() {
        Rectangle resultat = PlacementPanneau.calculer(new Rectangle(10, 10, 20, 20), 20, 20, 100, 100, 5,
                List.of(new Rectangle(58, 10, 10, 20)));
        Assertions.assertEquals(new Rectangle(10, 35, 20, 20), resultat);
    }

    @Test
    void tientCompteDeLaMargePerpendiculaireAuDecalage() {
        Rectangle resultat = PlacementPanneau.calculer(new Rectangle(10, 10, 20, 20), 20, 20, 100, 100, 5,
                List.of(new Rectangle(40, 34, 10, 20)));
        Assertions.assertEquals(new Rectangle(35, 9, 20, 20), resultat);
    }

    @Test
    void placeLaBulleAuPlusPresHorsDuPanneauContenantSonAncre() {
        Rectangle panneau = new Rectangle(100, 100, 80, 400);
        Rectangle resultat = PlacementPanneau.calculer(new Rectangle(110, 120, 40, 40), 80, 60, 400, 600, 5,
                List.of(new Rectangle(0, 100, 100, 400), panneau));
        Assertions.assertAll(
                () -> Assertions.assertEquals(new Rectangle(110, 35, 80, 60), resultat),
                () -> Assertions.assertFalse(resultat.intersecte(panneau, 5)));
    }

    @Test
    void placeAuPlusPresDuPanneauQuandLaDroiteEstHorsEcran() {
        Rectangle panneau = new Rectangle(200, 100, 80, 400);
        Rectangle resultat = PlacementPanneau.calculer(new Rectangle(230, 120, 40, 40), 80, 60, 300, 600, 5,
                List.of(new Rectangle(280, 100, 20, 400), panneau));
        Assertions.assertAll(
                () -> Assertions.assertEquals(new Rectangle(220, 35, 80, 60), resultat),
                () -> Assertions.assertFalse(resultat.intersecte(panneau, 5)));
    }

    @Test
    void placeLaBulleDuneAutreBarreAuDelaDuPanneau() {
        Rectangle panneau = new Rectangle(110, 140, 70, 730);
        Rectangle resultat = PlacementPanneau.calculer(new Rectangle(120, 880, 100, 100), 200, 70, 1700, 980, 5,
                List.of(new Rectangle(120, 880, 1460, 100), panneau));
        Assertions.assertAll(
                () -> Assertions.assertEquals(new Rectangle(185, 805, 200, 70), resultat),
                () -> Assertions.assertFalse(resultat.intersecte(panneau, 5)));
    }

    @Test
    void placementIndependantDeLOrdreDesObstacles() {
        Rectangle ancre = new Rectangle(120, 880, 100, 100);
        Rectangle barre = new Rectangle(120, 880, 1460, 100);
        Rectangle panneau = new Rectangle(110, 140, 70, 730);
        Rectangle resultat = PlacementPanneau.calculer(ancre, 200, 70, 1700, 980, 5, List.of(barre, panneau));
        Rectangle resultatInverse = PlacementPanneau.calculer(ancre, 200, 70, 1700, 980, 5, List.of(panneau, barre));
        Assertions.assertAll(
                () -> Assertions.assertEquals(new Rectangle(185, 805, 200, 70), resultat),
                () -> Assertions.assertEquals(resultat, resultatInverse),
                () -> Assertions.assertTrue(resultat.dans(1700, 980)),
                () -> Assertions.assertFalse(resultat.intersecte(barre, 5)),
                () -> Assertions.assertFalse(resultat.intersecte(panneau, 5)));
    }

    private record Cas(Rectangle ancre, int largeur, int hauteur, int largeurEcran, int hauteurEcran,
                       Rectangle attendu) {
    }

    private record CasDecalage(Rectangle ancre, int largeur, int hauteur, int largeurEcran, int hauteurEcran,
                               Rectangle obstacle, Rectangle attendu) {
    }
}
