package org.mgd.lwjgl.affichage.element.forme;

import org.mgd.lwjgl.Fenetre;
import org.mgd.lwjgl.affichage.element.GroupeFormes;

public class EntourageJeton extends Maillage {
    public EntourageJeton(Fenetre parent, GroupeFormes<?> groupe, float bas, float gauche) {
        super(parent, groupe, "entourage-jeton",
                new float[]{
                        gauche - 0.04f, bas - 0.04f, 0f,
                        gauche + 0.29f, bas - 0.04f, 0f,
                        gauche + 0.29f, bas + 0.29f, 0f,
                        gauche - 0.04f, bas + 0.29f, 0f,
                        gauche, bas, 0f,
                        gauche + 0.25f, bas, 0f,
                        gauche + 0.25f, bas + 0.25f, 0f,
                        gauche, bas + 0.25f, 0f
                },
                new float[]{gauche, bas, 0f, gauche + 0.25f, bas, 0f, gauche, bas + 0.25f, 0f},
                new float[16],
                new int[]{0, 1, 5, 0, 5, 4, 1, 2, 6, 1, 6, 5,
                        2, 3, 7, 2, 7, 6, 3, 0, 4, 3, 4, 7});
    }
}
