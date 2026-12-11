package org.mgd.lwjgl.commun;

/**
 * Rectangle exprimé en pixels dans le repère de l'écran.
 *
 * @param abscisse position du bord gauche
 * @param ordonnee position du bord supérieur
 * @param largeur  largeur du rectangle
 * @param hauteur  hauteur du rectangle
 */
public record Rectangle(int abscisse, int ordonnee, int largeur, int hauteur) {
    /**
     * Indique si ce rectangle pénètre dans la zone de marge autour de l'autre rectangle.
     *
     * @param autre obstacle à examiner
     * @param marge distance minimale autour de l'obstacle
     * @return {@code true} si les rectangles se chevauchent ou sont séparés de moins que la marge
     */
    public boolean intersecte(Rectangle autre, int marge) {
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
    public boolean dans(int largeurEcran, int hauteurEcran) {
        return abscisse >= 0
                && ordonnee >= 0
                && (long) abscisse + largeur <= largeurEcran
                && (long) ordonnee + hauteur <= hauteurEcran;
    }
}
