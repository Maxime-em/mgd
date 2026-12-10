package org.mgd.lwjgl.affichage.tetehaute;

import org.mgd.lwjgl.Fenetre;
import org.mgd.lwjgl.Fenetre.EvenementAmorcages;
import org.mgd.lwjgl.Vue;
import org.mgd.lwjgl.affichage.ObjetAffichable;
import org.mgd.lwjgl.affichage.tetehaute.composant.ActionTextuelle;
import org.mgd.lwjgl.affichage.tetehaute.composant.Entite;
import org.mgd.lwjgl.affichage.tetehaute.nvg.NVGPolice;
import org.mgd.lwjgl.commun.Identifiable;
import org.mgd.lwjgl.exception.LwjglException;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

import static org.lwjgl.nanovg.NanoVG.*;

public class Menu extends AffichageTeteHaute {
    public static final double PROPORTION_HAUTEUR_TITRE = 0.3;
    public static final double PROPORTION_HAUTEUR_BOUTONS = 0.3;

    private final UUID identifiantPremierePage;
    private final Map<UUID, Page> pages;
    private Page pageCourante;

    public Menu(Fenetre parent) throws LwjglException {
        super(parent, true, 3);
        this.identifiantPremierePage = UUID.randomUUID();
        this.pages = new HashMap<>();
    }

    public void ajouterAccueil(Collection<Entite> titres, Collection<Entite> textes) {
        effacerSurvol();
        this.pageCourante = new Page(new ArrayList<>(titres), new ArrayList<>(textes));
        this.pages.put(this.identifiantPremierePage, pageCourante);

        placer(this.pageCourante);
    }

    public void ajouterPage(Entite declencheur, Collection<Entite> textes, NVGPolice police) {
        Page page = new Page(Collections.emptyList(), new ArrayList<>(textes));
        pages.put(declencheur.uuid(), page);

        Entite retour = new ActionTextuelle<>(parent, this, 24f, police, AffichageTeteHaute.BLANC, () -> "Retour");
        page.textes.add(retour);
        pages.put(retour.uuid(), pages.get(this.identifiantPremierePage));

        placer(page);
    }

    public void ajouterPage(Entite declencheur, Collection<Entite> contenu, Collection<Entite> commandes, Entite retour) {
        List<Entite> actions = new ArrayList<>(commandes);
        actions.add(retour);
        pages.put(declencheur.uuid(), new Page(new ArrayList<>(contenu), actions));
        pages.put(retour.uuid(), pages.get(identifiantPremierePage));
    }

    public void premierePage() {
        effacerSurvol();
        pageCourante = pages.get(this.identifiantPremierePage);
        effacerSurvol();
    }

    @Override
    public void disparaitre() {
        effacerSurvol();
        super.disparaitre();
    }

    private void effacerSurvol() {
        survole = false;
        if (pageCourante != null) {
            pageCourante.textes.forEach(Entite::desurvoler);
        }
    }

    private void placer(Page page) {
        nvgTextAlign(contexte, NVG_ALIGN_LEFT | NVG_ALIGN_TOP);

        double hauteurTitres = page.titres.stream().mapToDouble(this::hauteur).sum();
        double hauteurBoutons = page.textes.stream().mapToDouble(this::hauteur).sum();
        double restant = Math.max(parent.hauteur() - hauteurTitres - hauteurBoutons, 0);
        double margeTitres = PROPORTION_HAUTEUR_TITRE * restant / (page.titres.size() + 1);
        double margeBoutons = PROPORTION_HAUTEUR_BOUTONS * restant / (page.textes.size() + 1);
        double interligne = (1 - PROPORTION_HAUTEUR_TITRE - PROPORTION_HAUTEUR_BOUTONS) * restant / 3;

        AtomicReference<Double> ordonneeCourante = new AtomicReference<>(margeTitres);
        page.titres.forEach(titre -> titre.placer((parent.largeur() - titre.largeur()) / 2, ordonneeCourante.getAndAccumulate(titre.hauteur() + margeTitres, Double::sum).intValue()));
        ordonneeCourante.getAndAccumulate(interligne, Double::sum);
        page.textes.forEach(entite -> entite.placer((parent.largeur() - entite.largeur()) / 2, ordonneeCourante.getAndAccumulate(entite.hauteur() + margeBoutons, Double::sum).intValue()));
    }

    private double hauteur(Entite entite) {
        entite.rafraichir(contexte);
        return entite.hauteur();
    }

    @Override
    public boolean survoler(Vue vue, Fenetre.EvenementSouris evenementSouris) {
        effacerSurvol();
        if (visible) {
            pageCourante.textes.forEach(entite -> entite.survoler(vue, evenementSouris));
            survole = true;
        }
        return survole;
    }

    @Override
    public void retirer(Vue vue, Fenetre.EvenementSouris evenementSouris) {
        effacerSurvol();
    }

    @Override
    public Collection<Identifiable> amorcer(boolean droite) {
        if (!survole) {
            return Collections.emptyList();
        }
        return pageCourante.textes.stream().filter(ObjetAffichable::survole).map(Identifiable.class::cast).toList();
    }

    @Override
    protected void dessiner() {
        nvgTextAlign(contexte, NVG_ALIGN_LEFT | NVG_ALIGN_TOP);
        pageCourante.titres.forEach(entite -> entite.dessiner(contexte));
        pageCourante.textes.forEach(entite -> entite.dessiner(contexte));
    }

    @Override
    public void maj(long accumulateur, Vue vue, Fenetre.EvenementSouris evenementSouris, EvenementAmorcages evenementAmorcagesCourant) {
        super.maj(accumulateur, vue, evenementSouris, evenementAmorcagesCourant);
        evenementAmorcagesCourant.amorcages()
                .stream()
                .filter(amorcage -> !amorcage.droite() && pages.containsKey(amorcage.uuid()))
                .forEach(amorcage -> {
                    effacerSurvol();
                    pageCourante = pages.get(amorcage.uuid());
                    effacerSurvol();
                });
    }

    private record Page(List<Entite> titres, List<Entite> textes) {
    }
}
