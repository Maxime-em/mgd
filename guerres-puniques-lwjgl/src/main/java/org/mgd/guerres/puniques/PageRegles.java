package org.mgd.guerres.puniques;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.nanovg.NVGColor;
import org.mgd.guerres.puniques.DocumentRegles.Bloc;
import org.mgd.lwjgl.Fenetre;
import org.mgd.lwjgl.affichage.tetehaute.Menu;
import org.mgd.lwjgl.affichage.tetehaute.composant.ActionTextuelle;
import org.mgd.lwjgl.affichage.tetehaute.composant.Entite;
import org.mgd.lwjgl.affichage.tetehaute.nvg.NVGPolice;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.lwjgl.nanovg.NanoVG.*;
import static org.mgd.lwjgl.affichage.tetehaute.AffichageTeteHaute.AUBURN;
import static org.mgd.lwjgl.affichage.tetehaute.AffichageTeteHaute.BLANC;

class PageRegles extends Entite {
    private static final Logger LOGGER = LogManager.getLogger(PageRegles.class);
    private static final float MARGE = 32f;
    private static final float HAUT_DOCUMENT = 100f;
    private static final float TAILLE_MINIMUM = 20f;
    private static final float TAILLE_MAXIMUM = 48f;
    private static final float PAS_TAILLE = 4f;

    private final Path fichier;
    private final NVGPolice police;
    private final DocumentRegles document = new DocumentRegles();
    private final List<Entite> commandes;
    private final Entite retour;
    private List<Bloc> blocs = List.of();
    private float taille = 28f;
    private float decalage;
    private float hauteurDocument;

    PageRegles(Fenetre parent, Menu menu, NVGPolice police, Path fichier) {
        super(parent, menu);
        this.police = police;
        this.fichier = fichier;
        this.retour = commande("Retour");
        ActionTextuelle<Void> precedent = commande("Précédent");
        ActionTextuelle<Void> suivant = commande("Suivant");
        ActionTextuelle<Void> reduire = commande("A−");
        ActionTextuelle<Void> agrandir = commande("A+");
        this.commandes = List.of(precedent, suivant, reduire, agrandir);
        parent.souscrire(precedent, _ -> defiler(-hauteurVisible() * 0.8f));
        parent.souscrire(suivant, _ -> defiler(hauteurVisible() * 0.8f));
        parent.souscrire(reduire, _ -> changerTaille(-PAS_TAILLE));
        parent.souscrire(agrandir, _ -> changerTaille(PAS_TAILLE));
        placerCommandes();
    }

    private ActionTextuelle<Void> commande(String libelle) {
        return new ActionTextuelle<>(parent, affichage, 30f, police, BLANC, () -> libelle);
    }

    private void placerCommandes() {
        float abscisse = MARGE;
        long contexte = affichage.contexte();
        nvgTextAlign(contexte, NVG_ALIGN_LEFT | NVG_ALIGN_TOP);
        List<Entite> toutes = new ArrayList<>();
        toutes.add(retour);
        toutes.addAll(commandes);
        for (Entite commande : toutes) {
            commande.rafraichir(contexte);
            commande.placer((int) abscisse, 30);
            abscisse += commande.largeur() + 40f;
        }
    }

    void ouvrir() {
        try {
            blocs = document.lire(fichier);
        } catch (IOException e) {
            LOGGER.error("Impossible de lire les règles dans {}.", fichier, e);
            blocs = List.of(new Bloc("Impossible de lire les règles : " + fichier, 0, 0));
        }
        decalage = 0f;
    }

    List<Entite> commandes() {
        return commandes;
    }

    Entite retour() {
        return retour;
    }

    private float hauteurVisible() {
        return parent.hauteur() - HAUT_DOCUMENT - MARGE;
    }

    private void defiler(float distance) {
        decalage = Math.clamp(decalage + distance, 0f, Math.max(0f, hauteurDocument - hauteurVisible()));
    }

    private void changerTaille(float variation) {
        taille = Math.clamp(taille + variation, TAILLE_MINIMUM, TAILLE_MAXIMUM);
    }

    @Override
    public void dessiner(long contexte) {
        nvgTextAlign(contexte, NVG_ALIGN_LEFT | NVG_ALIGN_TOP);
        nvgFontFace(contexte, police.identifiant());
        nvgBeginPath(contexte);
        nvgRect(contexte, 0, 0, (float) parent.largeur(), (float) parent.hauteur());
        nvgFillColor(contexte, nvgRGBA((byte) 20, (byte) 20, (byte) 20, (byte) 255, NVGColor.create()));
        nvgFill(contexte);
        for (Entite commande : commandes) {
            if (commande.survole()) {
                commande.colorier(contexte, AUBURN);
            }
        }
        if (retour.survole()) {
            retour.colorier(contexte, AUBURN);
        }

        nvgScissor(contexte, MARGE, HAUT_DOCUMENT, parent.largeur() - 2 * MARGE, hauteurVisible());
        float ordonnee = HAUT_DOCUMENT - decalage;
        for (Bloc bloc : blocs) {
            float tailleBloc = switch (bloc.niveau()) {
                case 0 -> taille;
                case 1 -> taille * 1.4f;
                default -> taille * 1.2f;
            };
            float abscisse = MARGE + bloc.retrait() * taille;
            float largeur = Math.max(1f, parent.largeur() - MARGE - abscisse);
            nvgFontSize(contexte, tailleBloc);
            nvgFillColor(contexte, BLANC.nvg());
            float[] limites = new float[4];
            nvgTextBoxBounds(contexte, abscisse, ordonnee, largeur, bloc.texte(), limites);
            nvgTextBox(contexte, abscisse, ordonnee, largeur, bloc.texte());
            ordonnee += Math.max(tailleBloc, limites[3] - limites[1]) + taille * 0.5f;
        }
        nvgResetScissor(contexte);
        hauteurDocument = ordonnee - HAUT_DOCUMENT + decalage;
        defiler(0f);
    }
}
