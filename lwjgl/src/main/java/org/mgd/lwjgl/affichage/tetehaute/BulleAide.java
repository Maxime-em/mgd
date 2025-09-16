package org.mgd.lwjgl.affichage.tetehaute;

import org.mgd.lwjgl.Fenetre;
import org.mgd.lwjgl.Fenetre.EvenementAmorcages;
import org.mgd.lwjgl.Fenetre.EvenementSouris;
import org.mgd.lwjgl.Vue;
import org.mgd.lwjgl.affichage.ObjetAffichable;
import org.mgd.lwjgl.affichage.tetehaute.Disposition.Alignement;
import org.mgd.lwjgl.affichage.tetehaute.Disposition.Dimensionnement;
import org.mgd.lwjgl.affichage.tetehaute.Disposition.Justification;
import org.mgd.lwjgl.affichage.tetehaute.Disposition.Orientation;
import org.mgd.lwjgl.affichage.tetehaute.PlacementBulle.Rectangle;
import org.mgd.lwjgl.affichage.tetehaute.composant.ActionTextuelle;
import org.mgd.lwjgl.affichage.tetehaute.composant.Entite;
import org.mgd.lwjgl.affichage.tetehaute.composant.Liste;
import org.mgd.lwjgl.affichage.tetehaute.nvg.NVGPolice;
import org.mgd.lwjgl.exception.LwjglException;

import java.util.LinkedList;
import java.util.List;
import java.util.function.Supplier;

import static org.lwjgl.nanovg.NanoVG.*;

public class BulleAide extends AffichageTeteHaute {
    private static final int MARGE_INFORMATIONS = 5;
    private static final int MARGE_TEXTES = 5;

    private final Liste informations;
    private final List<ObjetAffichable> objetsLies;
    private boolean liaisonsSurvoles;

    public BulleAide(Fenetre parent) throws LwjglException {
        super(parent, false, 3);
        Disposition disposition = new Disposition(Orientation.VERTICAL, Justification.DEBUT, Alignement.DEBUT, Dimensionnement.VARIABLE, 0, MARGE_TEXTES, 0, 0);
        this.informations = new Liste(parent, this, disposition, new Options());
        this.objetsLies = new LinkedList<>();
    }

    public void lier(ObjetAffichable objet, boolean visible) {
        objetsLies.add(objet);
        if (visible) {
            apparaitre();
        }
    }

    public void informer(NVGPolice police, Supplier<String> texte) {
        informations.ajouter(new ActionTextuelle<>(parent, this, 24f, police, BLANC, texte));
    }

    @Override
    protected void dessiner() {
        if (visible && (survole || liaisonsSurvoles)) {
            nvgTextAlign(contexte, NVG_ALIGN_LEFT | NVG_ALIGN_TOP);
            informations.colorier(contexte, EMERAUDE);
            informations.dessiner(contexte);
        }
    }

    @Override
    public void maj(long accumulateur, Vue vue, EvenementSouris evenementSouris, EvenementAmorcages evenementAmorcagesCourant) {
        survoler(vue, evenementSouris);
        if (liaisonsSurvoles) {
            placer();
        }
        if (visible && (survole || liaisonsSurvoles)) {
            parent.declarerMaj(this);
        }
    }

    @Override
    public void disparaitre() {
        effacerSurvol();
        super.disparaitre();
    }

    private void placer() {
        informations.rafraichir(contexte);
        int gauche = objetsLies.stream().filter(ObjetAffichable::visible).mapToInt(ObjetAffichable::abscisse).min().orElse(0);
        int droite = objetsLies.stream().filter(ObjetAffichable::visible).mapToInt(objet -> objet.abscisse() + objet.largeur()).max().orElse(0);
        int haut = objetsLies.stream().filter(ObjetAffichable::visible).mapToInt(ObjetAffichable::ordonnee).min().orElse(0);
        int bas = objetsLies.stream().filter(ObjetAffichable::visible).mapToInt(objet -> objet.ordonnee() + objet.hauteur()).max().orElse(0);
        List<Rectangle> obstacles = parent.objetMaj().stream().filter(objet -> objet != this && objet.visible() && !objetsLies.contains(objet)).filter(objet -> objet.largeur() > 0 && objet.hauteur() > 0).map(objet -> new Rectangle(objet.abscisse(), objet.ordonnee(), objet.largeur(), objet.hauteur())).toList();
        Rectangle emplacement = PlacementBulle.calculer(new Rectangle(gauche, haut, droite - gauche, bas - haut), informations.largeur(), informations.hauteur(), parent.largeur(), parent.hauteur(), MARGE_INFORMATIONS, obstacles);
        informations.placer(emplacement.abscisse(), emplacement.ordonnee());
        super.placer(emplacement.abscisse(), emplacement.ordonnee());
        proportionner(emplacement.largeur(), emplacement.hauteur());
    }

    @Override
    public boolean survoler(Vue vue, EvenementSouris evenementSouris) {
        boolean dejaAffichee = survole || liaisonsSurvoles;
        effacerSurvol();
        if (visible) {
            liaisonsSurvoles = objetsLies.stream().filter(ObjetAffichable::visible).anyMatch(objet -> {
                boolean survoleObjet = objet instanceof Entite ? evenementSouris.inclus((float) objet.abscisse(), (float) objet.ordonnee(), (float) objet.largeur(), (float) objet.hauteur()) : objet.survoler(vue, evenementSouris);
                return survoleObjet || objet instanceof Entite entite && entite.liaisons().stream().anyMatch(liaison -> liaison.visible() && liaison.survoler(vue, evenementSouris));
            });
            survole = dejaAffichee && informations.largeur() > 0 && informations.hauteur() > 0 && objetsLies.stream().anyMatch(ObjetAffichable::visible) && evenementSouris.inclus((float) informations.abscisse(), (float) informations.ordonnee(), (float) informations.largeur(), (float) informations.hauteur());
        }
        return survole;
    }

    private void effacerSurvol() {
        survole = false;
        liaisonsSurvoles = false;
    }
}
