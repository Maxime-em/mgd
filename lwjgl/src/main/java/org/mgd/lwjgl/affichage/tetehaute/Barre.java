package org.mgd.lwjgl.affichage.tetehaute;

import org.mgd.lwjgl.Fenetre;
import org.mgd.lwjgl.Fenetre.EvenementAmorcages;
import org.mgd.lwjgl.Fenetre.EvenementSouris;
import org.mgd.lwjgl.Vue;
import org.mgd.lwjgl.affichage.ObjetAffichable;
import org.mgd.lwjgl.affichage.tetehaute.composant.Entite;
import org.mgd.lwjgl.affichage.tetehaute.composant.Liste;
import org.mgd.lwjgl.affichage.tetehaute.nvg.NVGPolice;
import org.mgd.lwjgl.commun.Identifiable;
import org.mgd.lwjgl.exception.LwjglException;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static org.lwjgl.nanovg.NanoVG.*;

public class Barre<G> extends AffichageTeteHaute {
    private final Disposition disposition;
    private final Options options;
    private final int taille;
    private final List<Entite> persistantes;
    private final Map<G, Liste> groupes;
    private final Map<UUID, BulleAide> informations;
    private final List<Entite> entitesSurvolees;
    private final Set<Entite> entitesEvaluees;
    private G groupe;

    public Barre(Fenetre parent, Disposition disposition, Options options, int abscisse, int ordonnee, int taille) throws LwjglException {
        super(parent, false, 0);
        this.disposition = disposition;
        this.options = options;
        this.dimension.placer(abscisse, ordonnee);
        this.taille = taille;
        this.persistantes = new LinkedList<>();
        this.groupes = new HashMap<>();
        this.informations = new HashMap<>();
        this.entitesSurvolees = new LinkedList<>();
        this.entitesEvaluees = new HashSet<>();
    }

    private Optional<Liste> liste(boolean force) {
        return Optional.ofNullable(groupes.get(groupe)).map(liste -> force || liste.visible() ? liste : null);
    }

    public void placer() {
        liste(false).ifPresent(liste -> {
            liste.rafraichir(contexte);
            liste.placer(dimension.abscisse(), dimension.ordonnee());
            proportionner(liste.largeur(), liste.hauteur());
        });
    }

    @Override
    public void maj(long accumulateur, Vue vue, EvenementSouris evenementSouris, EvenementAmorcages evenementAmorcagesCourant) {
        super.maj(accumulateur, vue, evenementSouris, evenementAmorcagesCourant);
        liste(false).ifPresent(liste -> {
            liste.pagination().aChange().ifPresent(_ -> {
                liste.initialiser();
                placer();
            });
            if (visible) {
                liste.panneau().filter(ObjetAffichable::visible).ifPresent(parent::declarerMaj);
            }
        });
        actualiserBulles();
    }

    private void actualiserBulles() {
        Set<UUID> visibles = new HashSet<>();
        if (visible) {
            liste(false).ifPresent(liste -> {
                liste.fluxEntitesAffichables().forEach(entite -> visibles.add(entite.uuid()));
                liste.fluxSousEntitesAffichables().forEach(entite -> visibles.add(entite.uuid()));
            });
        }
        informations.forEach((uuid, bulle) -> {
            if (visibles.contains(uuid)) {
                bulle.apparaitre();
            } else {
                bulle.disparaitre();
            }
        });
    }

    @Override
    public boolean survoler(Vue vue, EvenementSouris evenementSouris) {
        effacerSurvol();
        entitesSurvolees.clear();
        if (visible) {
            liste(false).ifPresent(liste -> survoler(vue, evenementSouris, liste));
        }
        return !entitesSurvolees.isEmpty();
    }

    private void survoler(Vue vue, EvenementSouris evenementSouris, Liste liste) {
        if (liste.suivante().map(entite -> survoler(entite, vue, evenementSouris) && evenementSouris.selection()).orElse(false)) {
            liste.pagination().suivant();
            evenementSouris.comsommer();
        } else if (liste.precedente().map(entite -> survoler(entite, vue, evenementSouris) && evenementSouris.selection()).orElse(false)) {
            liste.pagination().precedent();
            evenementSouris.comsommer();
        } else if (options.sousentites()) {
            Optional<Entite> secondaire = liste.fluxEntitesSecondaires()
                    .filter(entite -> entite.visible() && survoler(entite, vue, evenementSouris))
                    .findFirst();

            if (secondaire.isPresent()) {
                if (!liste.panneau().map(ObjetAffichable::visible).orElse(false)) {
                    liste.ouvrirPanneauSecondaire(secondaire.get());
                    placer();
                }
                entitesSurvolees.add(secondaire.get());
                evenementSouris.comsommer();
            } else if (liste.panneau().map(entite -> entite.visible() && survoler(entite, vue, evenementSouris)).orElse(false)) {
                entitesSurvolees.addAll(liste
                        .fluxSousEntites()
                        .filter(entite -> entite.visible() && survoler(entite, vue, evenementSouris))
                        .toList());
                evenementSouris.comsommer();
            } else if (liste.panneau().map(ObjetAffichable::visible).orElse(false) && liste.fluxSousEntites().noneMatch(entite -> entite.visible() && entite.active())) {
                liste.fermerPanneauSecondaire();
                placer();
            }
        }
        entitesSurvolees.addAll(liste
                .fluxEntitesAffichables()
                .filter(entite -> survoler(entite, vue, evenementSouris))
                .toList());
    }

    private boolean survoler(Entite entite, Vue vue, EvenementSouris evenementSouris) {
        entitesEvaluees.add(entite);
        return entite.survoler(vue, evenementSouris);
    }

    private void effacerSurvol() {
        entitesEvaluees.forEach(Entite::desurvoler);
        entitesEvaluees.clear();
    }

    @Override
    public void disparaitre() {
        effacerSurvol();
        super.disparaitre();
        informations.values().forEach(BulleAide::disparaitre);
    }

    @Override
    public void retirer(Vue vue, EvenementSouris evenementSouris) {
        effacerSurvol();
        entitesSurvolees.clear();
    }

    @Override
    public Collection<Identifiable> amorcer(boolean droite) {
        return entitesSurvolees.stream().map(Identifiable.class::cast).toList();
    }

    @Override
    protected void dessiner() {
        nvgTextAlign(contexte, NVG_ALIGN_LEFT | NVG_ALIGN_TOP);
        liste(false).ifPresent(liste -> {
            liste.colorier(contexte, AUBURN);
            liste.fluxEntitesAffichables().forEach(entite -> entite.colorier(contexte, NOIR_A50));
            liste.dessiner(contexte);
            liste.fluxEntitesAffichables().filter(ObjetAffichable::active).forEach(entite -> entite.colorier(contexte, INDIGO_A50));
            liste.fluxSousEntites().filter(ObjetAffichable::active).forEach(entite -> entite.colorier(contexte, INDIGO_A50));

            entitesSurvolees.forEach(entite -> entite.colorier(contexte, ROUGE_COQUELICOT_A50));
        });
    }

    public void ajouter(Entite entite) {
        persistantes.add(entite);
    }

    public final void ajouter(G groupe, Entite... entites) {
        groupes.computeIfAbsent(groupe, _ -> {
            Liste liste = new Liste(parent, this, disposition, options, taille);
            liste.persistantes().addAll(persistantes);
            return liste;
        }).ajouter(entites);
    }

    public void informer(Entite entite, NVGPolice police, Supplier<String> texte, boolean visible) throws LwjglException {
        BulleAide bulle = informations.get(entite.uuid());
        if (bulle == null) {
            bulle = new BulleAide(parent);
            bulle.lier(entite, visible);
            informations.put(entite.uuid(), bulle);
        } else if (visible) {
            bulle.apparaitre();
        }
        bulle.informer(police, texte);
    }

    public void afficher(G groupe) {
        afficher(groupe, false, null);
    }

    public void afficher(G groupe, boolean force, Entite focal) {
        if (force || !Objects.equals(this.groupe, groupe)) {
            effacerSurvol();
            liste(true).ifPresent(liste -> {
                liste.disparaitre();
                appliquerFlux(liste, Entite::disparaitre);
            });
            this.groupe = groupe;
            liste(true).ifPresent(liste -> {
                liste.pagination().initialiser();
                liste.focaliser(focal);
                liste.initialiser();
                liste.apparaitre();
                appliquerFlux(liste, Entite::apparaitre);
            });
            placer();
            actualiserBulles();
        }
    }

    private void appliquerFlux(Liste liste, Consumer<Entite> action) {
        liste.fluxPersistantes().forEach(action);
        liste.fluxEntites().forEach(action);
        liste.fluxSousEntites().forEach(action);
    }

    public void desactiverEntites() {
        groupes.values().stream().flatMap(Liste::fluxEntites).forEach(Entite::desactiver);
        groupes.values().stream().flatMap(Liste::fluxSousEntites).forEach(Entite::desactiver);
    }

    public void hierarchiser(G groupe, Entite entite, Entite sousEntite) {
        Optional.ofNullable(groupes.get(groupe)).ifPresent(liste -> liste.hierarchiser(entite, sousEntite));
    }

    public void dehierarchiser(G groupe, Entite entite, Entite sousEntite) {
        Optional.ofNullable(groupes.get(groupe)).ifPresent(liste -> liste.dehierarchiser(entite, sousEntite));
    }
}
