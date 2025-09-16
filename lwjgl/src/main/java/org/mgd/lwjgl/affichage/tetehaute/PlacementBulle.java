package org.mgd.lwjgl.affichage.tetehaute;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Calcule le placement d'une bulle en coordonnées d'écran, à proximité de son ancre et à distance des obstacles.
 */
final class PlacementBulle {
    private PlacementBulle() {
    }

    /**
     * Recherche l'emplacement libre le plus proche de l'ancre, à partir de ses bords, de ceux des obstacles
     * et de l'écran. La distance est mesurée entre les points les plus proches des deux rectangles.
     * À distance égale, privilégie la droite, la gauche, le bas puis le haut, puis le plus faible décalage
     * par rapport à la position initiale de ce côté.
     * Un espacement exactement égal à la marge est accepté.
     *
     * @param ancre        rectangle entourant les objets liés à la bulle
     * @param largeur      largeur de la bulle en pixels
     * @param hauteur      hauteur de la bulle en pixels
     * @param largeurEcran largeur de l'écran en pixels
     * @param hauteurEcran hauteur de l'écran en pixels
     * @param marge        distance minimale en pixels autour de l'ancre et des obstacles
     * @param obstacles    rectangles à éviter, exprimés en coordonnées d'écran
     *                     Si aucun candidat ne respecte toutes les contraintes, le candidat dans l'écran le plus proche est retenu,
     *                     même s'il chevauche l'ancre ou un obstacle. Si aucun candidat ne tient dans l'écran, le premier candidat
     *                     examiné est renvoyé.
     * @return rectangle retenu, éventuellement hors écran ou chevauchant l'ancre ou un obstacle
     */
    static Rectangle calculer(Rectangle ancre,
                              int largeur,
                              int hauteur,
                              int largeurEcran,
                              int hauteurEcran,
                              int marge,
                              List<Rectangle> obstacles) {
        Set<Integer> abscisses = new TreeSet<>(List.of(0, largeurEcran - largeur, ancre.abscisse, ancre.abscisse + ancre.largeur - largeur, ancre.abscisse - largeur - marge, ancre.abscisse + ancre.largeur + marge));
        Set<Integer> ordonnees = new TreeSet<>(List.of(0, hauteurEcran - hauteur, ancre.ordonnee, ancre.ordonnee + ancre.hauteur - hauteur, ancre.ordonnee - hauteur - marge, ancre.ordonnee + ancre.hauteur + marge));
        for (Rectangle obstacle : obstacles) {
            abscisses.add(obstacle.abscisse - largeur - marge);
            abscisses.add(obstacle.abscisse + obstacle.largeur + marge);
            ordonnees.add(obstacle.ordonnee - hauteur - marge);
            ordonnees.add(obstacle.ordonnee + obstacle.hauteur + marge);
        }

        Candidat meilleur = null;
        Candidat repli = null;
        Rectangle premier = null;
        List<Position> positions = List.of(Position.DROITE, Position.GAUCHE, Position.BAS, Position.HAUT);
        Rectangle origineAncre = new Rectangle(ancre.abscisse, ancre.ordonnee, largeur, hauteur);
        for (Integer abscisse : abscisses) {
            for (Integer ordonnee : ordonnees) {
                Rectangle rectangle = new Rectangle(abscisse, ordonnee, largeur, hauteur);
                if (premier == null) {
                    premier = rectangle;
                }
                if (!rectangle.dans(largeurEcran, hauteurEcran)) {
                    continue;
                }
                int priorite = 0;
                while (priorite < positions.size() && !duCoteDe(rectangle, ancre, positions.get(priorite), marge)) {
                    priorite++;
                }
                Rectangle origine = priorite < positions.size() ? placerAuDela(ancre, origineAncre, positions.get(priorite), marge) : origineAncre;
                double decalage = Math.pow((double) abscisse - origine.abscisse, 2) + Math.pow((double) ordonnee - origine.ordonnee, 2);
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
            case DROITE -> candidat.abscisse >= (long) ancre.abscisse + ancre.largeur + marge;
            case GAUCHE -> (long) candidat.abscisse + candidat.largeur + marge <= ancre.abscisse;
            case BAS -> candidat.ordonnee >= (long) ancre.ordonnee + ancre.hauteur + marge;
            case HAUT -> (long) candidat.ordonnee + candidat.hauteur + marge <= ancre.ordonnee;
        };
    }

    private static double distanceCarree(Rectangle candidat, Rectangle ancre) {
        long ecartHorizontal = Math.max(0L, Math.max((long) candidat.abscisse - ancre.abscisse - ancre.largeur, (long) ancre.abscisse - candidat.abscisse - candidat.largeur));
        long ecartVertical = Math.max(0L, Math.max((long) candidat.ordonnee - ancre.ordonnee - ancre.hauteur, (long) ancre.ordonnee - candidat.ordonnee - candidat.hauteur));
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
                    new Rectangle(reference.abscisse + reference.largeur + marge, candidat.ordonnee, candidat.largeur, candidat.hauteur);
            case GAUCHE ->
                    new Rectangle(reference.abscisse - candidat.largeur - marge, candidat.ordonnee, candidat.largeur, candidat.hauteur);
            case BAS ->
                    new Rectangle(candidat.abscisse, reference.ordonnee + reference.hauteur + marge, candidat.largeur, candidat.hauteur);
            case HAUT ->
                    new Rectangle(candidat.abscisse, reference.ordonnee - candidat.hauteur - marge, candidat.largeur, candidat.hauteur);
        };
    }

    private record Candidat(Rectangle rectangle, double distance, int priorite, double decalage) {
        private boolean meilleurQue(Candidat autre) {
            return autre == null || distance < autre.distance || distance == autre.distance && priorite < autre.priorite || distance == autre.distance && priorite == autre.priorite && decalage < autre.decalage;
        }
    }

    /**
     * Rectangle exprimé en pixels dans le repère de l'écran.
     *
     * @param abscisse position du bord gauche
     * @param ordonnee position du bord supérieur
     * @param largeur  largeur du rectangle
     * @param hauteur  hauteur du rectangle
     */
    record Rectangle(int abscisse, int ordonnee, int largeur, int hauteur) {
        /**
         * Indique si ce rectangle pénètre dans la zone de marge autour de l'autre rectangle.
         *
         * @param autre obstacle à examiner
         * @param marge distance minimale autour de l'obstacle
         * @return {@code true} si les rectangles se chevauchent ou sont séparés de moins que la marge
         */
        boolean intersecte(Rectangle autre, int marge) {
            return abscisse < (long) autre.abscisse + autre.largeur + marge
                    && (long) autre.abscisse - marge < (long) abscisse + largeur
                    && ordonnee < (long) autre.ordonnee + autre.hauteur + marge
                    && (long) autre.ordonnee - marge < (long) ordonnee + hauteur;
        }

        /**
         * Vérifie que le rectangle est entièrement contenu dans l'écran, bords inclus.
         *
         * @param largeurEcran largeur de l'écran en pixels
         * @param hauteurEcran hauteur de l'écran en pixels
         * @return {@code true} si le rectangle est contenu dans l'écran
         */
        boolean dans(int largeurEcran, int hauteurEcran) {
            return abscisse >= 0
                    && ordonnee >= 0
                    && (long) abscisse + largeur <= largeurEcran
                    && (long) ordonnee + hauteur <= hauteurEcran;
        }
    }
}
