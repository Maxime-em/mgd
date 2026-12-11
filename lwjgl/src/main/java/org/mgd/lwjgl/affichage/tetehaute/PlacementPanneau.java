package org.mgd.lwjgl.affichage.tetehaute;

import org.mgd.lwjgl.commun.Rectangle;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Calcule le placement d'un panneau en coordonnées d'écran, à proximité de son ancre et à distance des obstacles.
 */
public final class PlacementPanneau {
    private PlacementPanneau() {
    }

    /**
     * Recherche l'emplacement libre le plus proche de l'ancre, à partir de ses bords, de ceux des obstacles
     * et de l'écran. La distance est mesurée entre les points les plus proches des deux rectangles.
     * À distance égale, privilégie la droite, la gauche, le bas puis le haut, puis le plus faible décalage
     * par rapport à la position initiale de ce côté.
     * Un espacement exactement égal à la marge est accepté.
     *
     * @param ancre        rectangle entourant les objets liés au panneau
     * @param largeur      largeur du panneau en pixels
     * @param hauteur      hauteur du panneau en pixels
     * @param largeurEcran largeur de l'écran en pixels
     * @param hauteurEcran hauteur de l'écran en pixels
     * @param marge        distance minimale en pixels autour de l'ancre et des obstacles
     * @param obstacles    rectangles à éviter, exprimés en coordonnées d'écran
     *                     Si aucun candidat ne respecte toutes les contraintes, le candidat dans l'écran le plus proche est retenu,
     *                     même s'il chevauche l'ancre ou un obstacle. Si aucun candidat ne tient dans l'écran, le premier candidat
     *                     examiné est renvoyé.
     * @return rectangle retenu, éventuellement hors écran ou chevauchant l'ancre ou un obstacle
     */
    public static Rectangle calculer(Rectangle ancre,
                                     int largeur,
                                     int hauteur,
                                     int largeurEcran,
                                     int hauteurEcran,
                                     int marge,
                                     List<Rectangle> obstacles) {
        return calculer(ancre, largeur, hauteur, largeurEcran, hauteurEcran, marge, 0, obstacles,
                List.of(Position.DROITE, Position.GAUCHE, Position.BAS, Position.HAUT));
    }

    /**
     * Calcule un placement en respectant une marge d'écran et un ordre de préférence des côtés.
     * La distance à l'ancre reste prioritaire sur cet ordre. Si aucun emplacement ne respecte
     * les obstacles, un emplacement dans l'écran est préféré ; si aucun ne tient, le premier
     * candidat est renvoyé.
     *
     * @param marge      distance minimale autour de l'ancre et des obstacles
     * @param margeEcran espace minimal entre le panneau et les bords de l'écran
     * @param positions  côtés à examiner, dans l'ordre de préférence
     */
    public static Rectangle calculer(Rectangle ancre, int largeur, int hauteur, int largeurEcran, int hauteurEcran,
                                     int marge, int margeEcran, List<Rectangle> obstacles, List<Position> positions) {
        Set<Integer> abscisses = new TreeSet<>(List.of(margeEcran, largeurEcran - largeur - margeEcran, ancre.abscisse(), ancre.abscisse() + ancre.largeur() - largeur, ancre.abscisse() - largeur - marge, ancre.abscisse() + ancre.largeur() + marge));
        Set<Integer> ordonnees = new TreeSet<>(List.of(margeEcran, hauteurEcran - hauteur - margeEcran, ancre.ordonnee(), ancre.ordonnee() + ancre.hauteur() - hauteur, ancre.ordonnee() - hauteur - marge, ancre.ordonnee() + ancre.hauteur() + marge));
        for (Rectangle obstacle : obstacles) {
            abscisses.add(obstacle.abscisse() - largeur - marge);
            abscisses.add(obstacle.abscisse() + obstacle.largeur() + marge);
            ordonnees.add(obstacle.ordonnee() - hauteur - marge);
            ordonnees.add(obstacle.ordonnee() + obstacle.hauteur() + marge);
        }

        Candidat meilleur = null;
        Candidat repli = null;
        Rectangle premier = null;
        Rectangle origineAncre = new Rectangle(ancre.abscisse(), ancre.ordonnee(), largeur, hauteur);
        for (Integer abscisse : abscisses) {
            for (Integer ordonnee : ordonnees) {
                Rectangle rectangle = new Rectangle(abscisse, ordonnee, largeur, hauteur);
                if (premier == null) {
                    premier = rectangle;
                }
                if (abscisse < margeEcran || ordonnee < margeEcran
                        || (long) abscisse + largeur > (long) largeurEcran - margeEcran
                        || (long) ordonnee + hauteur > (long) hauteurEcran - margeEcran) {
                    continue;
                }
                int priorite = 0;
                while (priorite < positions.size() && !duCoteDe(rectangle, ancre, positions.get(priorite), marge)) {
                    priorite++;
                }
                Rectangle origine = priorite < positions.size() ? placerAuDela(ancre, origineAncre, positions.get(priorite), marge) : origineAncre;
                double decalage = Math.pow((double) abscisse - origine.abscisse(), 2) + Math.pow((double) ordonnee - origine.ordonnee(), 2);
                Candidat candidat = new Candidat(rectangle, distanceCarree(rectangle, ancre), priorite, decalage);
                if (candidat.meilleurQue(repli)) {
                    repli = candidat;
                }
                if (priorite < positions.size() && obstacles.stream().noneMatch(obstacle -> rectangle.intersecte(obstacle, marge)) && candidat.meilleurQue(meilleur)) {
                    meilleur = candidat;
                }
            }
        }
        if (meilleur != null) {
            return meilleur.rectangle;
        }
        if (repli != null) {
            return repli.rectangle;
        }
        return premier;
    }

    private static boolean duCoteDe(Rectangle candidat, Rectangle ancre, Position position, int marge) {
        return switch (position) {
            case DROITE -> candidat.abscisse() >= (long) ancre.abscisse() + ancre.largeur() + marge;
            case GAUCHE -> (long) candidat.abscisse() + candidat.largeur() + marge <= ancre.abscisse();
            case BAS -> candidat.ordonnee() >= (long) ancre.ordonnee() + ancre.hauteur() + marge;
            case HAUT -> (long) candidat.ordonnee() + candidat.hauteur() + marge <= ancre.ordonnee();
        };
    }

    private static double distanceCarree(Rectangle candidat, Rectangle ancre) {
        long ecartHorizontal = Math.max(0L, Math.max((long) candidat.abscisse() - ancre.abscisse() - ancre.largeur(), (long) ancre.abscisse() - candidat.abscisse() - candidat.largeur()));
        long ecartVertical = Math.max(0L, Math.max((long) candidat.ordonnee() - ancre.ordonnee() - ancre.hauteur(), (long) ancre.ordonnee() - candidat.ordonnee() - candidat.hauteur()));
        return (double) ecartHorizontal * ecartHorizontal + (double) ecartVertical * ecartVertical;
    }

    /**
     * Place le candidat au-delà de la référence, en conservant sa coordonnée perpendiculaire au déplacement.
     *
     * @param reference ancre ou obstacle à dépasser
     * @param candidat  rectangle à déplacer
     * @param position  direction du déplacement
     * @param marge     distance à respecter par rapport à la référence
     * @return rectangle déplacé, de mêmes dimensions que le candidat
     */
    private static Rectangle placerAuDela(Rectangle reference, Rectangle candidat, Position position, int marge) {
        return switch (position) {
            case DROITE ->
                    new Rectangle(reference.abscisse() + reference.largeur() + marge, candidat.ordonnee(), candidat.largeur(), candidat.hauteur());
            case GAUCHE ->
                    new Rectangle(reference.abscisse() - candidat.largeur() - marge, candidat.ordonnee(), candidat.largeur(), candidat.hauteur());
            case BAS ->
                    new Rectangle(candidat.abscisse(), reference.ordonnee() + reference.hauteur() + marge, candidat.largeur(), candidat.hauteur());
            case HAUT ->
                    new Rectangle(candidat.abscisse(), reference.ordonnee() - candidat.hauteur() - marge, candidat.largeur(), candidat.hauteur());
        };
    }

    private record Candidat(Rectangle rectangle, double distance, int priorite, double decalage) {
        private boolean meilleurQue(Candidat autre) {
            return autre == null || distance < autre.distance || distance == autre.distance && priorite < autre.priorite || distance == autre.distance && priorite == autre.priorite && decalage < autre.decalage;
        }
    }

}
