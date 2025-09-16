package org.mgd.lwjgl.affichage.tetehaute;

import org.mgd.commun.Matrice;
import org.mgd.lwjgl.Fenetre;
import org.mgd.lwjgl.Fenetre.EvenementSouris;
import org.mgd.lwjgl.Projection;
import org.mgd.lwjgl.TransformationEcran;
import org.mgd.lwjgl.Vue;
import org.mgd.lwjgl.affichage.ObjetAffichable;
import org.mgd.lwjgl.affichage.element.forme.Maillage;
import org.mgd.lwjgl.affichage.tetehaute.Disposition.Alignement;
import org.mgd.lwjgl.affichage.tetehaute.Disposition.Dimensionnement;
import org.mgd.lwjgl.affichage.tetehaute.Disposition.Justification;
import org.mgd.lwjgl.affichage.tetehaute.Disposition.Orientation;
import org.mgd.lwjgl.affichage.tetehaute.composant.Entite;
import org.mgd.lwjgl.affichage.tetehaute.composant.Liste;
import org.mgd.lwjgl.commun.Identifiable;
import org.mgd.lwjgl.exception.LwjglException;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static org.lwjgl.nanovg.NanoVG.*;

public class MenuContextuel extends AffichageTeteHaute {
    private final Liste liste;
    private boolean entitesSurvolees;
    private boolean liaisonsSurvoles;

    public MenuContextuel(Fenetre parent, int espacement, int marge) throws LwjglException {
        super(parent, false, 2);
        this.liste = new Liste(
                parent,
                this,
                new Disposition(Orientation.VERTICAL, Justification.DEBUT, Alignement.DEBUT, Dimensionnement.VARIABLE, espacement, marge, 0, 0),
                new Options());
    }

    public void lier(ObjetAffichable liaison) {
        liste.lier(liaison);
    }

    public void ajouter(Entite... entites) {
        liste.ajouter(entites);
    }

    @Override
    public boolean survoler(Vue vue, EvenementSouris evenementSouris) {
        effacerSurvol();
        if (visible) {
            entitesSurvolees = liste.fluxEntitesAffichables().anyMatch(entite -> entite.survoler(vue, evenementSouris));
            liaisonsSurvoles = liste.liaisons().stream().anyMatch(liaison -> liaison.visible() && liaison.survoler(vue, evenementSouris));
            survole = evenementSouris.inclus((float) liste.abscisse(), (float) liste.ordonnee(), (float) liste.largeur(), (float) liste.hauteur());
        }
        return survole;
    }

    @Override
    public void retirer(Vue vue, EvenementSouris evenementSouris) {
        visible = visible && (survole || liaisonsSurvoles || entitesSurvolees);
        if (!visible) {
            effacerSurvol();
        }
    }

    @Override
    public void disparaitre() {
        effacerSurvol();
        super.disparaitre();
    }

    @Override
    public Collection<Identifiable> amorcer(boolean droite) {
        List<Identifiable> amorcages = Stream.concat(liste.fluxEntitesAffichables().filter(ObjetAffichable::survole), Stream.of(liste))
                .map(Identifiable.class::cast)
                .toList();
        visible = !entitesSurvolees;
        if (!visible) {
            effacerSurvol();
        }
        return amorcages;
    }

    @Override
    protected void dessiner() {
        if ((survole || liaisonsSurvoles) && visible) {
            nvgTextAlign(contexte, NVG_ALIGN_LEFT | NVG_ALIGN_TOP);

            liste.colorier(contexte, EMERAUDE);
            liste.dessiner(contexte);
        }
    }

    public MenuContextuel placer(Projection projection, TransformationEcran transformationEcran, Maillage maillage) {
        Matrice<Float> reduction = maillage.projeterPlanEcran().reduireParLigne(ligne -> Collections.max(Arrays.asList(ligne)));
        Float[] homogene = transformationEcran.matrice().multiplication(projection.matrice()).multiplication(reduction).colonne(0);
        int abscisse = homogene[0].intValue() * homogene[3].intValue();
        int ordonnee = homogene[1].intValue() * homogene[3].intValue();
        liste.rafraichir(contexte);
        liste.placer(abscisse, ordonnee);
        super.placer(abscisse, ordonnee);
        proportionner(liste.largeur(), liste.hauteur());
        return this;
    }

    private void effacerSurvol() {
        liste.fluxEntitesAffichables().forEach(Entite::desurvoler);
        survole = false;
        entitesSurvolees = false;
        liaisonsSurvoles = false;
    }
}
