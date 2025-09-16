package org.mgd.lwjgl.affichage;

import org.mgd.lwjgl.Fenetre;
import org.mgd.lwjgl.Fenetre.EvenementAmorcages;
import org.mgd.lwjgl.Fenetre.EvenementSouris;
import org.mgd.lwjgl.Vue;
import org.mgd.lwjgl.commun.Dimension;
import org.mgd.lwjgl.commun.Identifiable;

import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

public abstract class ObjetAffichable implements Identifiable {
    protected final Fenetre parent;
    protected final int priorite;
    protected boolean visible;
    protected boolean active;
    protected boolean survole;
    protected UUID uuid;
    protected Dimension dimension;

    protected ObjetAffichable(Fenetre parent, int priorite) {
        this.parent = parent;
        this.priorite = priorite;
        this.uuid = UUID.randomUUID();
        this.dimension = new Dimension();
    }

    public abstract boolean survoler(Vue vue, EvenementSouris evenementSouris);

    public void retirer(Vue vue, Fenetre.EvenementSouris evenementSouris) {
        desurvoler();
    }

    public Collection<Identifiable> amorcer(boolean droite) {
        return Collections.emptyList();
    }

    public abstract void produire(long tempsEcouleMs, Vue vue);

    public void maj(long accumulateur, Vue vue, EvenementSouris evenementSouris, EvenementAmorcages evenementAmorcagesCourant) {
        if (evenementSouris.inacheve()) {
            if (survoler(vue, evenementSouris)) {
                if (evenementSouris.selection()) {
                    parent.amorcer(amorcer(evenementSouris.droite()), evenementSouris.droite());
                }
                evenementSouris.comsommer();
            } else {
                retirer(vue, evenementSouris);
                if (evenementSouris.selection()) {
                    parent.amorcer(Collections.emptyList(), evenementSouris.droite());
                }
            }
        } else {
            retirer(vue, evenementSouris);
            if (evenementSouris.selection()) {
                parent.amorcer(Collections.emptyList(), evenementSouris.droite());
            }
        }
        parent.declarerMaj(this);
    }

    public void placer(int abscisse, int ordonnee) {
        dimension.placer(abscisse, ordonnee);
    }

    public void proportionner(int largeur, int hauteur) {
        this.dimension.proportionner(largeur, hauteur);
    }

    public void apparaitre() {
        visible = true;
    }

    public void disparaitre() {
        visible = false;
    }

    public void activer() {
        active = true;
    }

    public void desactiver() {
        active = false;
    }

    public void desurvoler() {
        survole = false;
    }

    public int priorite() {
        return priorite;
    }

    public boolean visible() {
        return visible;
    }

    public boolean active() {
        return active;
    }

    public boolean survole() {
        return survole;
    }

    public UUID uuid() {
        return uuid;
    }

    public Dimension dimension() {
        return dimension;
    }

    public int abscisse() {
        return dimension.abscisse();
    }

    public int ordonnee() {
        return dimension.ordonnee();
    }

    public int largeur() {
        return dimension.largeur();
    }

    public int hauteur() {
        return dimension.hauteur();
    }
}
