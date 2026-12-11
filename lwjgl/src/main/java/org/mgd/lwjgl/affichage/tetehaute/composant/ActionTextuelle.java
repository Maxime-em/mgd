package org.mgd.lwjgl.affichage.tetehaute.composant;

import org.mgd.lwjgl.Fenetre;
import org.mgd.lwjgl.affichage.tetehaute.AffichageTeteHaute;
import org.mgd.lwjgl.affichage.tetehaute.nvg.NVGCouleur;
import org.mgd.lwjgl.affichage.tetehaute.nvg.NVGPolice;

import java.util.function.Supplier;

import static org.lwjgl.nanovg.NanoVG.*;

public class ActionTextuelle<T> extends Action<T> {
    private final float taille;
    private final NVGPolice police;
    private final NVGCouleur couleur;
    private final Supplier<String> texte;
    private final int largeurFixe;
    private final int hauteurFixe;
    private final int marge;

    public ActionTextuelle(Fenetre parent, AffichageTeteHaute affichage, T objet, float taille, NVGPolice police, NVGCouleur couleur, Supplier<String> texte) {
        this(parent, affichage, objet, taille, police, couleur, texte, 0, 0, 0);
    }

    public ActionTextuelle(Fenetre parent,
                           AffichageTeteHaute affichage,
                           T objet,
                           float taille,
                           NVGPolice police,
                           NVGCouleur couleur,
                           Supplier<String> texte,
                           int largeur,
                           int hauteur,
                           int marge) {
        super(parent, affichage, objet);
        this.visible = true;
        this.taille = taille;
        this.police = police;
        this.couleur = couleur;
        this.texte = texte;
        this.largeurFixe = largeur;
        this.hauteurFixe = hauteur;
        this.marge = marge;
    }

    public ActionTextuelle(Fenetre parent, AffichageTeteHaute affichage, float taille, NVGPolice police, NVGCouleur couleur, Supplier<String> texte) {
        this(parent, affichage, null, taille, police, couleur, texte);
    }

    @Override
    public void rafraichir(long contexte) {
        if (largeurFixe > 0 && hauteurFixe > 0) {
            proportionner(largeurFixe, hauteurFixe);
            return;
        }
        float[] dimensions = new float[4];
        nvgFontSize(contexte, taille);
        nvgFontFace(contexte, police.identifiant());
        nvgTextBounds(contexte, 0f, 0f, texte.get(), dimensions);
        proportionner((int) Math.ceil(dimensions[2] - dimensions[0]), (int) Math.ceil(dimensions[3] - dimensions[1]));
    }

    @Override
    public void dessiner(long contexte) {
        if (largeurFixe > 0 && hauteurFixe > 0) {
            nvgSave(contexte);
            nvgFontSize(contexte, taille);
            nvgFontFace(contexte, police.identifiant());
            String libelle = texte();
            float largeurTexte = nvgTextBounds(contexte, 0f, 0f, libelle, (float[]) null);
            nvgFontSize(contexte, taille * Math.min(1f, Math.max(0f, largeurFixe - 2f * marge) / Math.max(largeurTexte, 1f)));
            nvgTextAlign(contexte, NVG_ALIGN_LEFT | NVG_ALIGN_MIDDLE);
            nvgFillColor(contexte, couleur.nvg());
            nvgText(contexte, (float) abscisse() + marge, ordonnee() + hauteurFixe / 2f, libelle);
            nvgRestore(contexte);
            return;
        }
        nvgFontSize(contexte, taille);
        nvgFontFace(contexte, police.identifiant());
        nvgFillColor(contexte, couleur.nvg());
        nvgText(contexte, (float) abscisse(), (float) ordonnee(), texte.get());
    }

    public String texte() {
        return texte.get();
    }
}
