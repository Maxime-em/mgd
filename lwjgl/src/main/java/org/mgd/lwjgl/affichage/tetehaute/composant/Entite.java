package org.mgd.lwjgl.affichage.tetehaute.composant;

import org.mgd.lwjgl.Fenetre;
import org.mgd.lwjgl.Vue;
import org.mgd.lwjgl.affichage.ObjetAffichable;
import org.mgd.lwjgl.affichage.tetehaute.AffichageTeteHaute;
import org.mgd.lwjgl.affichage.tetehaute.nvg.NVGCouleur;
import org.mgd.lwjgl.commun.Identifiable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static org.lwjgl.nanovg.NanoVG.*;

public abstract class Entite extends ObjetAffichable {
    protected final List<ObjetAffichable> liaisons;
    protected final AffichageTeteHaute affichage;

    protected Entite(Fenetre parent, AffichageTeteHaute affichage) {
        super(parent, affichage.priorite());
        this.affichage = affichage;
        this.liaisons = new ArrayList<>();
    }

    protected Entite(Fenetre parent, AffichageTeteHaute affichage, int largeur, int hauteur) {
        this(parent, affichage);
        proportionner(largeur, hauteur);
    }

    public void lier(ObjetAffichable liaison) {
        this.liaisons.add(liaison);
    }

    public void rafraichir(long contexte) {
        // Rien à faire
    }

    public void dessiner(long contexte) {
        // Rien à faire
    }

    public void colorier(long contexte, NVGCouleur couleur) {
        nvgBeginPath(contexte);
        nvgRect(contexte, (float) abscisse(), (float) ordonnee(), (float) largeur(), (float) hauteur());
        nvgFillColor(contexte, couleur.nvg());
        nvgFill(contexte);
        nvgClosePath(contexte);
    }

    @Override
    public boolean survoler(Vue vue, Fenetre.EvenementSouris evenementSouris) {
        survole = evenementSouris.inclus((float) abscisse(), (float) ordonnee(), (float) largeur(), (float) hauteur());
        return survole;
    }

    @Override
    public void disparaitre() {
        desurvoler();
        super.disparaitre();
    }

    @Override
    public void produire(long tempsEcouleMs, Vue vue) {
        dessiner(affichage.contexte());
    }

    public List<ObjetAffichable> liaisons() {
        return liaisons;
    }

    @Override
    public void retirer(Vue vue, Fenetre.EvenementSouris evenementSouris) {
        desurvoler();
    }

    @Override
    public Collection<Identifiable> amorcer(boolean droite) {
        return Collections.emptyList();
    }
}
