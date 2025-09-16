package org.mgd.lwjgl.affichage.tetehaute.composant;

import org.lwjgl.nanovg.NVGPaint;
import org.mgd.lwjgl.Fenetre;
import org.mgd.lwjgl.affichage.tetehaute.AffichageTeteHaute;
import org.mgd.lwjgl.affichage.tetehaute.nvg.NVGImage;

import static org.lwjgl.nanovg.NanoVG.*;

public class ActionImagee<T> extends Action<T> {
    private final NVGImage image;

    public ActionImagee(Fenetre parent, AffichageTeteHaute affichage, T objet, int largeur, int hauteur, NVGImage image) {
        super(parent, affichage, objet, largeur, hauteur);
        this.image = image;
    }

    public ActionImagee(Fenetre parent, AffichageTeteHaute affichage, int largeur, int hauteur, NVGImage image) {
        this(parent, affichage, null, largeur, hauteur, image);
    }

    @Override
    public void dessiner(long contexte) {
        nvgBeginPath(contexte);
        nvgRect(contexte, (float) abscisse(), (float) ordonnee(), (float) largeur(), (float) hauteur());
        nvgFillPaint(contexte, nvgImagePattern(contexte, (float) abscisse(), (float) ordonnee(), (float) largeur(), (float) hauteur(), 0, image.nvg(), 1, NVGPaint.create()));
        nvgFill(contexte);
        nvgClosePath(contexte);
    }
}
