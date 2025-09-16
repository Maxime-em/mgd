package org.mgd.lwjgl.affichage.tetehaute.composant;

import org.mgd.lwjgl.Fenetre;
import org.mgd.lwjgl.affichage.ObjetAffichable;
import org.mgd.lwjgl.affichage.tetehaute.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.mgd.lwjgl.affichage.tetehaute.AffichageTeteHaute.BLANC;
import static org.mgd.lwjgl.affichage.tetehaute.AffichageTeteHaute.EMERAUDE;

public class Liste extends Entite {
    private final Disposition disposition;
    private final Disposition dispositionSousEntites;
    private final Options options;
    private final List<Entite> persistantes;
    private final List<Entite> entites;
    private final List<Entite> sousEntites;
    private final List<Entite> entitesSecondaires;
    private final Map<UUID, List<Entite>> sousEntitesParUuid;
    private final Map<UUID, Entite> entitesSecondairesParUuid;
    private final Map<UUID, Entite> entitesParUuidSecondaire;
    private final Pagination pagination;
    private final Entite panneau;
    private final Entite suivante;
    private final Entite precedente;
    private final Espacement espacement;
    private final Espacement espacementSousEntites;

    public Liste(Fenetre parent, AffichageTeteHaute affichage, Disposition disposition, Options options, int taille) {
        super(parent, affichage);
        this.disposition = disposition;
        this.dispositionSousEntites = new Disposition(disposition.orientation(),
                disposition.justification(),
                disposition.alignement(),
                disposition.dimensionnement(),
                5,
                10,
                5,
                0);
        this.options = options;
        this.persistantes = new LinkedList<>();
        this.entites = new LinkedList<>();
        this.sousEntites = new LinkedList<>();
        this.entitesSecondaires = new LinkedList<>();
        this.sousEntitesParUuid = new HashMap<>();
        this.entitesSecondairesParUuid = new HashMap<>();
        this.entitesParUuidSecondaire = new HashMap<>();
        this.pagination = new Pagination(taille, 0, 1);
        this.panneau = new Fond(parent, affichage, 0, 0);
        this.suivante = options.suivante().map(constructeur -> constructeur.apply(affichage)).orElse(null);
        this.precedente = options.precedente().map(constructeur -> constructeur.apply(affichage)).orElse(null);
        this.espacement = new Espacement();
        this.espacementSousEntites = new Espacement();
    }

    public Liste(Fenetre parent, AffichageTeteHaute affichage, Disposition disposition, Options options) {
        this(parent, affichage, disposition, options, Integer.MAX_VALUE);
    }

    @Override
    public void placer(int abscisse, int ordonnee) {
        super.placer(abscisse, ordonnee);

        placerEntites(disposition, espacement, options.positionSousEntites().orElse(Position.DROITE), this, this::fluxEntitesAffichables);

        if (options.sousentites()) {
            options.positionSousEntites().ifPresent(position -> {
                placerPanneauSousEntites(abscisse, ordonnee, position);
                entites.stream()
                        .filter(ObjetAffichable::visible)
                        .forEach(entite -> placerEntites(
                                dispositionSousEntites,
                                espacementSousEntites,
                                position,
                                panneau,
                                () -> sousEntitesParUuid.getOrDefault(entite.uuid(), Collections.emptyList()).stream()));
            });
        }
    }

    private void placerPanneauSousEntites(int abscisse, int ordonnee, Position position) {
        int abscisseEntites = switch (disposition.orientation()) {
            case HORIZONTAL -> abscisse + persistantes.stream().mapToInt(ObjetAffichable::largeur).sum();
            case VERTICAL -> abscisse;
        };

        int ordonneeEntites = switch (disposition.orientation()) {
            case HORIZONTAL -> ordonnee;
            case VERTICAL -> ordonnee + persistantes.stream().mapToInt(ObjetAffichable::hauteur).sum();
        };

        int abscissePanneau = switch (position) {
            case HAUT, BAS -> abscisseEntites;
            case GAUCHE -> abscisseEntites - panneau.largeur();
            case DROITE -> abscisseEntites + largeur();
        };

        int ordonneePanneau = switch (position) {
            case HAUT -> abscisseEntites - panneau.hauteur();
            case BAS -> abscisseEntites + hauteur();
            case GAUCHE, DROITE -> ordonneeEntites;
        };

        panneau.placer(abscissePanneau, ordonneePanneau);
    }

    private void placerEntitesSecondaires(Entite entite, Position position) {
        if (entitesSecondairesParUuid.containsKey(entite.uuid())) {
            Entite entiteSecondaire = entitesSecondairesParUuid.get(entite.uuid());
            switch (position) {
                case HAUT -> entiteSecondaire.placer(entite.abscisse(), entite.ordonnee() - entiteSecondaire.hauteur());
                case BAS -> entiteSecondaire.placer(entite.abscisse(), entite.ordonnee() + entite.hauteur());
                case DROITE -> entiteSecondaire.placer(entite.abscisse() + entite.largeur(), entite.ordonnee());
                case GAUCHE ->
                        entiteSecondaire.placer(entite.abscisse() - entiteSecondaire.largeur(), entite.ordonnee());
            }
        }
    }

    private void placerEntites(Disposition disposition, Espacement espacement, Position position, Entite panneau, Supplier<Stream<Entite>> entites) {
        switch (disposition.orientation()) {
            case HORIZONTAL -> {
                AtomicInteger largeurCourante = new AtomicInteger(espacement.debut);
                entites.get().forEach(entite -> {
                    int decalage = switch (disposition.alignement()) {
                        case DEBUT -> 0;
                        case CENTRAL -> (hauteur() - entite.hauteur()) / 2;
                        case FIN -> hauteur() - entite.hauteur();
                    };
                    entite.placer(panneau.abscisse() + largeurCourante.getAndAdd(espacement.interne + entite.largeur()), panneau.ordonnee() + decalage);
                    placerEntitesSecondaires(entite, position);
                });
            }
            case VERTICAL -> {
                AtomicInteger hauteurCourante = new AtomicInteger(espacement.debut);
                entites.get().forEach(entite -> {
                    int decalage = switch (disposition.alignement()) {
                        case DEBUT -> 0;
                        case CENTRAL -> (panneau.largeur() - entite.largeur()) / 2;
                        case FIN -> panneau.largeur() - entite.largeur();
                    };
                    entite.placer(panneau.abscisse() + decalage, panneau.ordonnee() + hauteurCourante.getAndAdd(espacement.interne + entite.hauteur()));
                    placerEntitesSecondaires(entite, position);
                });
            }
        }
    }

    @Override
    public void rafraichir(long contexte) {
        pagination.calculer(entites.size());

        dimensionnerPanneauEntites(contexte);

        if (options.sousentites()) {
            dimensionnerPanneauSousEntites(contexte);
        }
    }

    private void dimensionnerPanneauEntites(long contexte) {
        espacement.calculer(contexte, disposition, this::fluxEntitesAffichables);
        dimensionnerPanneau(disposition, espacement, this, this::fluxEntitesAffichables);
    }

    private void dimensionnerPanneauSousEntites(long contexte) {
        dispositionSousEntites.longueur(switch (disposition.orientation()) {
            case HORIZONTAL -> largeur() - persistantes.stream().mapToInt(ObjetAffichable::largeur).sum();
            case VERTICAL -> hauteur() - persistantes.stream().mapToInt(ObjetAffichable::hauteur).sum();
        });
        espacementSousEntites.calculer(contexte, dispositionSousEntites, this::fluxSousEntites);
        dimensionnerPanneau(dispositionSousEntites, espacementSousEntites, panneau, this::fluxSousEntites);
    }

    private void dimensionnerPanneau(Disposition disposition, Espacement espacement, Entite panneau, Supplier<Stream<Entite>> entites) {
        int largeur = switch (disposition.orientation()) {
            case HORIZONTAL -> switch (disposition.dimensionnement()) {
                case VARIABLE -> entites.get().mapToInt(ObjetAffichable::largeur).sum() + espacement.total;
                case FIXE -> disposition.longueur();
            };
            case VERTICAL -> 2 * disposition.marge() + entites.get().mapToInt(ObjetAffichable::largeur).max().orElse(0);
        };
        int hauteur = switch (disposition.orientation()) {
            case HORIZONTAL ->
                    2 * disposition.marge() + entites.get().mapToInt(ObjetAffichable::hauteur).max().orElse(0);
            case VERTICAL -> switch (disposition.dimensionnement()) {
                case VARIABLE -> entites.get().mapToInt(ObjetAffichable::hauteur).sum() + espacement.total;
                case FIXE -> disposition.longueur();
            };
        };
        panneau.proportionner(largeur, hauteur);
    }

    @Override
    public void dessiner(long contexte) {
        fluxEntitesAffichables().forEach(entite -> entite.dessiner(contexte));

        if (options.sousentites()) {
            entitesSecondaires.stream().filter(ObjetAffichable::visible).forEach(entite -> entite.colorier(contexte, EMERAUDE));
        }

        if (panneau.visible()) {
            panneau.colorier(contexte, BLANC);
            sousEntites.stream().filter(ObjetAffichable::visible).forEach(entite -> entite.dessiner(contexte));
        }
    }

    public void ajouter(Entite... entites) {
        this.entites.addAll(Arrays.asList(entites));
        options.secondaire().ifPresent(constructeur -> Arrays.stream(entites).forEach(entite -> {
            Entite entiteSecondaire = constructeur.apply(affichage);
            entiteSecondaire.apparaitre();
            entitesSecondairesParUuid.put(entite.uuid(), entiteSecondaire);
            entitesParUuidSecondaire.put(entiteSecondaire.uuid(), entite);
            entitesSecondaires.add(entiteSecondaire);
        }));
    }

    public Stream<Entite> fluxEntites() {
        return entites.stream();
    }

    public Stream<Entite> fluxEntitesAffichables() {
        if (pagination.total() == 1) {
            return Stream.of(persistantes.stream(), entites.stream().filter(ObjetAffichable::visible)).flatMap(Function.identity());
        } else if (pagination.page() == 0) {
            return Stream.of(persistantes.stream(), Stream.of(suivante), entites.stream().filter(ObjetAffichable::visible)).flatMap(Function.identity());
        } else if (pagination.page() == pagination.total() - 1) {
            return Stream.of(persistantes.stream(), entites.stream().filter(ObjetAffichable::visible), Stream.of(precedente)).flatMap(Function.identity());
        } else {
            return Stream.of(persistantes.stream(), Stream.of(suivante), entites.stream().filter(ObjetAffichable::visible), Stream.of(precedente)).flatMap(Function.identity());
        }
    }

    public Stream<Entite> fluxPersistantes() {
        return persistantes.stream();
    }

    public Stream<Entite> fluxSousEntites() {
        return sousEntites.stream();
    }

    public Stream<Entite> fluxSousEntitesAffichables() {
        return fluxSousEntites().filter(ObjetAffichable::visible);
    }

    public Stream<Entite> fluxEntitesSecondaires() {
        return entitesSecondaires.stream();
    }

    public void initialiser() {
        persistantes.forEach(Entite::apparaitre);
        entites.forEach(Entite::disparaitre);
        sousEntites.forEach(Entite::disparaitre);
        entitesSecondaires.forEach(Entite::disparaitre);

        entites.stream()
                .skip((long) pagination.page() * pagination.taille())
                .limit(pagination.taille())
                .forEach(Entite::apparaitre);

        if (options.sousentites()) {
            entites.stream()
                    .filter(ObjetAffichable::visible)
                    .forEach(entite -> Optional.ofNullable(entitesSecondairesParUuid.get(entite.uuid())).ifPresent(Entite::apparaitre));
        }
    }

    public void focaliser(Entite focal) {
        int index = entites.indexOf(focal);
        if (index >= 0) {
            pagination.seRendre(index);
        }
    }

    public void ouvrirPanneauSecondaire(Entite entiteSecondaire) {
        if (entitesParUuidSecondaire.containsKey(entiteSecondaire.uuid())) {
            Optional.ofNullable(sousEntitesParUuid.get(entitesParUuidSecondaire.get(entiteSecondaire.uuid()).uuid())).ifPresent(element -> element.forEach(Entite::apparaitre));
        }
        panneau.apparaitre();
    }

    public void fermerPanneauSecondaire() {
        sousEntites.forEach(Entite::disparaitre);
        panneau.disparaitre();
    }

    public void hierarchiser(Entite entite, Entite sousEntite) {
        if (entites.remove(sousEntite)) {
            sousEntites.add(sousEntite);
            sousEntitesParUuid.computeIfAbsent(entite.uuid(), _ -> new LinkedList<>()).add(sousEntite);
            if (entitesSecondairesParUuid.containsKey(sousEntite.uuid())) {
                entitesSecondairesParUuid.get(sousEntite.uuid()).disparaitre();
            }
        }
    }

    public void dehierarchiser(Entite entite, Entite sousEntite) {
        if (sousEntites.remove(sousEntite)) {
            entites.add(sousEntite);
            sousEntitesParUuid.computeIfPresent(entite.uuid(), (_, liste) -> {
                liste.remove(sousEntite);
                return liste;
            });
            if (entitesSecondairesParUuid.containsKey(sousEntite.uuid())) {
                entitesSecondairesParUuid.get(sousEntite.uuid()).apparaitre();
            }
        }
    }

    public List<Entite> persistantes() {
        return persistantes;
    }

    public Pagination pagination() {
        return pagination;
    }

    public Optional<Entite> panneau() {
        return Optional.ofNullable(panneau);
    }

    public Optional<Entite> suivante() {
        return Optional.ofNullable(suivante);
    }

    public Optional<Entite> precedente() {
        return Optional.ofNullable(precedente);
    }

    private class Espacement {
        private int debut;
        private int interne;
        private int total;

        private int nombre(Stream<Entite> entites) {
            return Math.toIntExact(entites.count());
        }

        private int longueur(long contexte, Stream<Entite> entites) {
            return entites.mapToInt(entite -> {
                entite.rafraichir(contexte);
                return switch (disposition.orientation()) {
                    case HORIZONTAL -> entite.largeur();
                    case VERTICAL -> entite.hauteur();
                };
            }).sum();
        }

        public void calculer(long contexte, Disposition disposition, Supplier<Stream<Entite>> entites) {
            int nombreEntites = nombre(entites.get());
            int longueurEntites = longueur(contexte, entites.get());

            switch (disposition.dimensionnement()) {
                case VARIABLE -> {
                    interne = disposition.espacement();
                    debut = disposition.decalage();
                }
                case FIXE -> {
                    int espacementMaximal = nombreEntites > 1 ? (disposition.longueur() - longueurEntites) / (nombreEntites - 1) : 0;
                    switch (disposition.justification()) {
                        case DEBUT -> {
                            interne = Math.min(espacementMaximal, disposition.espacement());
                            debut = disposition.decalage();
                        }
                        case CENTRAL -> {
                            interne = Math.min(espacementMaximal, disposition.espacement());
                            debut = (disposition.longueur() - longueurEntites - (nombreEntites - 1) * interne) / 2;
                        }
                        case ETENDU -> {
                            interne = espacementMaximal;
                            debut = (disposition.longueur() - disposition.decalage() - longueurEntites - (nombreEntites - 1) * interne) / 2;
                        }
                    }
                }
            }
            total = nombreEntites > 0 ? debut + (nombreEntites - 1) * interne : 0;
        }
    }
}
