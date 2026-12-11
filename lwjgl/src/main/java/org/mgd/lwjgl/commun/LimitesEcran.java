package org.mgd.lwjgl.commun;

/**
 * Limites d'un contour projeté en pixels, sans découpage aux bords de l'écran.
 *
 * @param gauche abscisse minimale
 * @param haut   ordonnée minimale
 * @param droite abscisse maximale
 * @param bas    ordonnée maximale
 */
public record LimitesEcran(float gauche, float haut, float droite, float bas) {
    public float largeur() {
        return droite - gauche;
    }

    public float hauteur() {
        return bas - haut;
    }
}
