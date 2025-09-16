package org.mgd.lwjgl.affichage.tetehaute;

import org.mgd.lwjgl.affichage.tetehaute.composant.Entite;

import java.util.Optional;
import java.util.function.Function;

/**
 * Permet le paramétrage d'une barre.
 *
 */
public final class Options {
    private final Function<AffichageTeteHaute, Entite> suivante;
    private final Function<AffichageTeteHaute, Entite> precedente;
    private final Function<AffichageTeteHaute, Entite> secondaire;
    private final boolean sousEntites;
    private final Position positionSousEntites;

    /**
     * @param suivante            Entité permettant de passer à la page suivante de la pagination.
     * @param precedente          Entité permettant de passer à la page précédente de la pagination.
     * @param secondaire          Constructeur d'une entité permettant de faire apparaître le panneau des sous-entités
     * @param sousentites         Booléen indiquant s'il faut activer l'affichage des sous-entités.
     * @param positionSousEntites Position par rapport à la barre du panneau des sous-entités.
     */
    public Options(Function<AffichageTeteHaute, Entite> suivante,
                   Function<AffichageTeteHaute, Entite> precedente,
                   Function<AffichageTeteHaute, Entite> secondaire,
                   boolean sousentites,
                   Position positionSousEntites) {
        this.suivante = suivante;
        this.precedente = precedente;
        this.secondaire = secondaire;
        this.sousEntites = sousentites;
        this.positionSousEntites = positionSousEntites;
    }

    public Options(Function<AffichageTeteHaute, Entite> suivante, Function<AffichageTeteHaute, Entite> precedente) {
        this(suivante, precedente, null, false, null);
    }

    public Options() {
        this(null, null, null, false, null);
    }

    public Optional<Function<AffichageTeteHaute, Entite>> suivante() {
        return Optional.ofNullable(suivante);
    }

    public Optional<Function<AffichageTeteHaute, Entite>> precedente() {
        return Optional.ofNullable(precedente);
    }

    public Optional<Function<AffichageTeteHaute, Entite>> secondaire() {
        return Optional.ofNullable(secondaire);
    }

    public boolean sousentites() {
        return sousEntites;
    }

    public Optional<Position> positionSousEntites() {
        return Optional.ofNullable(positionSousEntites);
    }

}
