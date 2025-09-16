package org.mgd.lwjgl.affichage.tetehaute.composant;

import org.mgd.lwjgl.Fenetre;
import org.mgd.lwjgl.affichage.tetehaute.AffichageTeteHaute;

public abstract class Action<T> extends Entite {
    protected final T objet;

    protected Action(Fenetre parent, AffichageTeteHaute affichage, T objet) {
        super(parent, affichage);
        this.objet = objet;
    }

    protected Action(Fenetre parent, AffichageTeteHaute affichage, T objet, int largeur, int hauteur) {
        super(parent, affichage, largeur, hauteur);
        this.objet = objet;
    }

    public T objet() {
        return objet;
    }
}
