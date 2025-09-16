package org.mgd.lwjgl.affichage.tetehaute;

import org.mgd.lwjgl.Fenetre;
import org.mgd.lwjgl.Fenetre.EvenementSouris;
import org.mgd.lwjgl.Vue;
import org.mgd.lwjgl.affichage.tetehaute.composant.Entite;
import org.mgd.lwjgl.affichage.tetehaute.composant.Fond;
import org.mgd.lwjgl.exception.LwjglException;

import static org.lwjgl.nanovg.NanoVG.*;

public class Informations extends AffichageTeteHaute {
    private final Fond fond;
    private Entite entite;

    public Informations(Fenetre parent, int abscisse, int ordonnee, int largeur, int hauteur) throws LwjglException {
        super(parent, false, 1);
        this.fond = new Fond(parent, this, largeur, hauteur);
        this.fond.placer(abscisse, ordonnee);

        placer(abscisse, ordonnee);
        proportionner(largeur, hauteur);
    }

    public void ajouter(Entite entite) {
        if (this.entite != null) {
            this.entite.desurvoler();
        }
        this.entite = entite;
    }

    public void afficher() {
        if (entite != null) {
            entite.rafraichir(contexte);
            entite.apparaitre();
            entite.placer(dimension().abscisse() + Math.max(dimension().largeur() - entite.largeur(), 0) / 2, dimension().ordonnee() + Math.max(dimension().hauteur() - entite.hauteur(), 0) / 2);
        }
    }

    @Override
    protected void dessiner() {
        if (entite != null) {
            nvgTextAlign(contexte, NVG_ALIGN_LEFT | NVG_ALIGN_TOP);
            fond.colorier(contexte, EMERAUDE);
            entite.dessiner(contexte);
        }
    }

    @Override
    public boolean survoler(Vue vue, EvenementSouris evenementSouris) {
        return entite != null && entite.survoler(vue, evenementSouris);
    }

    @Override
    public void retirer(Vue vue, EvenementSouris evenementSouris) {
        if (entite != null) {
            entite.desurvoler();
        }
    }

    @Override
    public void disparaitre() {
        if (entite != null) {
            entite.desurvoler();
        }
        super.disparaitre();
    }
}
