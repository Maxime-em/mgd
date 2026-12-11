package org.mgd.guerres.puniques;

import org.mgd.lwjgl.Fenetre;
import org.mgd.lwjgl.Fenetre.EvenementSouris;
import org.mgd.lwjgl.Vue;
import org.mgd.lwjgl.affichage.element.Quadrillage;
import org.mgd.lwjgl.affichage.element.Quadrillage.CoordonneeCase;
import org.mgd.lwjgl.affichage.element.Quadrillage.EmplacementJetons;
import org.mgd.lwjgl.affichage.element.forme.Maillage;
import org.mgd.lwjgl.affichage.tetehaute.*;
import org.mgd.lwjgl.affichage.tetehaute.composant.ActionTextuelle;
import org.mgd.lwjgl.affichage.tetehaute.composant.Entite;
import org.mgd.lwjgl.affichage.tetehaute.composant.Liste;
import org.mgd.lwjgl.affichage.tetehaute.nvg.NVGPolice;
import org.mgd.lwjgl.commun.Identifiable;
import org.mgd.lwjgl.commun.LimitesEcran;
import org.mgd.lwjgl.commun.Rectangle;
import org.mgd.lwjgl.exception.LwjglException;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.lwjgl.nanovg.NanoVG.*;

final class ListeJetonsCase extends AffichageTeteHaute {
    private static final int HAUTEUR_LIGNE = 48;
    private static final int MARGE = 12;

    private final Quadrillage quadrillage;
    private final NVGPolice police;
    private final Function<Maillage, String> description;
    private final Function<Maillage, List<ActionTextuelle<?>>> commandes;
    private final Function<Maillage, List<Maillage>> embarques;
    private final Function<Maillage, String> categorie;
    private final Map<Cle, Indicateur> indicateurs = new LinkedHashMap<>();
    private final Deque<Ecran> historique = new ArrayDeque<>();
    private Cle ouvert;
    private Cle indicateurSurvole;
    private Ecran ecran;
    private boolean actions;
    private int page;
    private int lignesParPage;
    private int ligneSurvolee = -1;
    private boolean navigationPrecedente;
    private Rectangle panneau;
    private Liste liste;
    private List<Ligne> lignes = List.of();

    ListeJetonsCase(Fenetre parent, Quadrillage quadrillage, NVGPolice police,
                    Function<Maillage, String> description,
                    Function<Maillage, List<ActionTextuelle<?>>> commandes,
                    Function<Maillage, List<Maillage>> embarques,
                    Function<Maillage, String> categorie) throws LwjglException {
        super(parent, false, 4);
        this.quadrillage = quadrillage;
        this.police = police;
        this.description = description;
        this.commandes = commandes;
        this.embarques = embarques;
        this.categorie = categorie;
        apparaitre();
    }

    private static boolean contient(Rectangle rectangle, EvenementSouris souris) {
        return souris.inclus(rectangle.abscisse(), rectangle.ordonnee(), rectangle.largeur(), rectangle.hauteur());
    }

    @Override
    public void maj(long accumulateur, Vue vue, EvenementSouris souris, Fenetre.EvenementAmorcages amorcages) {
        actualiser();
        if (souris.inacheve()) {
            boolean survole = survoler(vue, souris);
            if (souris.selection() && survole) {
                parent.amorcer(amorcer(souris.droite()), false);
                souris.comsommer();
            } else if (survole) {
                souris.comsommer();
            }
        }
        parent.declarerMaj(this);
    }

    private void actualiser() {
        indicateurs.clear();
        if (!quadrillage.visible()) {
            fermer();
            return;
        }
        quadrillage.emplacementsJetons().forEach((caseId, emplacements) -> {
            for (EmplacementJetons emplacement : emplacements) {
                Maillage ancre = emplacement.jetons().getFirst();
                LimitesEcran limites = ancre.limitesEcran(parent.projection(), parent.transformationEcran());
                if (limites == null) {
                    continue;
                }
                int gauche = Math.round(limites.gauche());
                int haut = Math.round(limites.haut());
                int largeur = Math.max(1, Math.round(limites.largeur()));
                int hauteur = Math.max(1, Math.round(limites.hauteur()));
                if ((long) gauche + largeur <= 0 || (long) haut + hauteur <= 0 || gauche >= parent.largeur() || haut >= parent.hauteur()) {
                    continue;
                }
                Cle cle = new Cle(caseId, emplacement.jetons());
                indicateurs.put(cle, new Indicateur(new Rectangle(gauche, haut, largeur, hauteur), emplacement.individuel()));
            }
        });
        if (ouvert == null) {
            return;
        }
        Indicateur ancre = indicateurs.get(ouvert);
        if (ancre == null || !valide(ecran)) {
            fermer();
            return;
        }
        List<Ligne> contenu = contenu();
        int fixes = 1 + (historique.isEmpty() ? 0 : 1);
        int marge = Math.min(MARGE, Math.max(0, (Math.min(parent.largeur(), parent.hauteur()) - 1) / 2));
        int espace = Math.max(1, parent.hauteur() - 2 * marge);
        int hauteurLigne = Math.min(HAUTEUR_LIGNE, Math.max(1, espace / (fixes + 2)));
        lignesParPage = Math.max(1, espace / hauteurLigne - fixes - 1);
        int total = Math.max(1, (int) (((long) contenu.size() + lignesParPage - 1) / lignesParPage));
        page = Math.clamp(page, 0, total - 1);
        List<Ligne> nouvelles = new ArrayList<>();
        nouvelles.add(new Ligne(() -> "Fermer", Genre.FERMER, null));
        if (!historique.isEmpty()) {
            nouvelles.add(new Ligne(() -> "← Précédent", Genre.RETOUR, null));
        }
        int debut = page * lignesParPage;
        nouvelles.addAll(contenu.subList(debut, Math.min(contenu.size(), debut + lignesParPage)));
        if (total > 1) {
            String texte = "◀ Page " + (page + 1) + "/" + total + "     Suivant ▶";
            nouvelles.add(new Ligne(() -> texte, Genre.PAGE, null));
        }
        lignes = List.copyOf(nouvelles);
        int largeur = Math.max(1, Math.min(700, parent.largeur() - 2 * marge));
        int hauteur = lignes.size() * hauteurLigne;
        panneau = PlacementPanneau.calculer(ancre.rectangle(), largeur, hauteur, parent.largeur(), parent.hauteur(),
                0, marge, List.of(), List.of(Position.BAS, Position.HAUT, Position.DROITE, Position.GAUCHE));
        liste = new Liste(parent, this, new Disposition(Disposition.Orientation.VERTICAL, Disposition.Justification.DEBUT,
                Disposition.Alignement.DEBUT, Disposition.Dimensionnement.VARIABLE, 0, 0, 0, 0), new Options());
        lignes.forEach(ligne -> liste.ajouter(new ActionTextuelle<>(parent, this, null, Math.min(23f, hauteurLigne * 0.6f), police, BLANC, ligne.libelle(),
                largeur, hauteurLigne, Math.min(marge, largeur / 4))));
        liste.rafraichir(contexte);
        liste.placer(panneau.abscisse(), panneau.ordonnee());
    }

    private boolean valide(Ecran courant) {
        if (courant == null) {
            return false;
        }
        if (courant.transport() != null && !ouvert.jetons().contains(courant.transport())) {
            return false;
        }
        return courant.cible() == null || ouvert.jetons().contains(courant.cible())
                || courant.transport() != null && embarques.apply(courant.transport()).contains(courant.cible());
    }

    private List<Ligne> contenu() {
        return switch (ecran.genre()) {
            case JETONS ->
                    ouvert.jetons().stream().map(jeton -> new Ligne(() -> description.apply(jeton), Genre.JETON, jeton)).toList();
            case TRANSPORT -> {
                List<Maillage> jetons = new ArrayList<>();
                jetons.add(ecran.transport());
                jetons.addAll(embarques.apply(ecran.transport()));
                yield jetons.stream().map(jeton -> new Ligne(() -> description.apply(jeton), Genre.CIBLE, jeton)).toList();
            }
            case ACTIONS -> commandes.apply(ecran.cible()).stream()
                    .map(action -> new Ligne(action::texte, Genre.ACTION, action)).toList();
        };
    }

    @Override
    public boolean survoler(Vue vue, EvenementSouris souris) {
        ligneSurvolee = -1;
        indicateurSurvole = null;
        if (!visible || !souris.calcul()) {
            return false;
        }
        if (ouvert != null && panneau != null && contient(panneau, souris)) {
            navigationPrecedente = souris.inclus(panneau.abscisse(), panneau.ordonnee(), panneau.largeur() / 2f, panneau.hauteur());
            List<Entite> entites = liste.fluxEntitesAffichables().toList();
            for (int i = 0; i < entites.size(); i++) {
                if (entites.get(i).survoler(vue, souris)) {
                    ligneSurvolee = i;
                    break;
                }
            }
            return true;
        }
        for (var entree : indicateurs.entrySet()) {
            if (contient(entree.getValue().rectangle(), souris)) {
                indicateurSurvole = entree.getKey();
                return true;
            }
        }
        return false;
    }

    @Override
    public Collection<Identifiable> amorcer(boolean droite) {
        if (indicateurSurvole != null) {
            fermer();
            ouvert = indicateurSurvole;
            actions = droite;
            if (ouvert.jetons().size() == 1) {
                return choisirJeton(ouvert.jetons().getFirst());
            }
            ecran = new Ecran(TypeEcran.JETONS, null, null, 0);
            return List.of();
        }
        if (ligneSurvolee < 0 || ligneSurvolee >= lignes.size()) {
            return List.of();
        }
        Ligne ligne = lignes.get(ligneSurvolee);
        return switch (ligne.genre()) {
            case FERMER -> {
                fermer();
                yield List.of();
            }
            case RETOUR -> {
                ecran = historique.pop();
                page = ecran.page();
                yield List.of();
            }
            case PAGE -> {
                int total = Math.max(1, (int) (((long) contenu().size() + lignesParPage - 1) / lignesParPage));
                page = Math.floorMod(page + (navigationPrecedente ? -1 : 1), total);
                yield List.of();
            }
            case JETON -> choisirJeton((Maillage) ligne.cible());
            case CIBLE -> choisirCible((Maillage) ligne.cible(), ecran.transport());
            case ACTION -> {
                Identifiable action = ligne.cible();
                fermer();
                yield List.of(action);
            }
        };
    }

    private Collection<Identifiable> choisirJeton(Maillage jeton) {
        if (!embarques.apply(jeton).isEmpty()) {
            avancer(new Ecran(TypeEcran.TRANSPORT, jeton, null, 0));
            return List.of();
        }
        return choisirCible(jeton, null);
    }

    private Collection<Identifiable> choisirCible(Maillage jeton, Maillage transport) {
        if (actions) {
            avancer(new Ecran(TypeEcran.ACTIONS, transport, jeton, 0));
            return List.of();
        }
        fermer();
        return List.of(jeton);
    }

    private void avancer(Ecran prochain) {
        if (ecran != null) {
            historique.push(new Ecran(ecran.genre(), ecran.transport(), ecran.cible(), page));
        }
        ecran = prochain;
        page = 0;
    }

    private void fermer() {
        ouvert = null;
        ecran = null;
        historique.clear();
        page = 0;
        panneau = null;
        liste = null;
    }

    @Override
    protected void dessiner() {
        if (!visible) {
            return;
        }
        nvgFontFace(contexte, police.identifiant());
        nvgTextAlign(contexte, NVG_ALIGN_LEFT | NVG_ALIGN_MIDDLE);
        indicateurs.forEach((cle, indicateur) -> {
            Rectangle rectangle = indicateur.rectangle();
            int largeur = Math.min(44, rectangle.largeur());
            int hauteur = Math.min(34, rectangle.hauteur());
            nvgBeginPath(contexte);
            nvgRect(contexte, rectangle.abscisse(), rectangle.ordonnee(), largeur, hauteur);
            nvgFillColor(contexte, cle.equals(indicateurSurvole) ? AUBURN.nvg() : EMERAUDE.nvg());
            nvgFill(contexte);
            String texte = (indicateur.individuel() ? "" : categorie.apply(cle.jetons().getFirst())) + "+" + cle.jetons().size();
            nvgSave(contexte);
            nvgScissor(contexte, rectangle.abscisse(), rectangle.ordonnee(), largeur, hauteur);
            nvgFontSize(contexte, hauteur * 0.65f);
            float mesure = nvgTextBounds(contexte, 0, 0, texte, (float[]) null);
            nvgFontSize(contexte, hauteur * 0.65f * Math.min(1f, (largeur - 2f) / Math.max(mesure, 1f)));
            nvgFillColor(contexte, BLANC.nvg());
            nvgText(contexte, rectangle.abscisse() + 1f, rectangle.ordonnee() + hauteur / 2f, texte);
            nvgRestore(contexte);
        });
        if (panneau == null || liste == null) {
            return;
        }
        liste.colorier(contexte, EMERAUDE);
        nvgSave(contexte);
        nvgScissor(contexte, panneau.abscisse(), panneau.ordonnee(), panneau.largeur(), panneau.hauteur());
        List<Entite> entites = liste.fluxEntitesAffichables().toList();
        if (ligneSurvolee >= 0 && ligneSurvolee < entites.size()) {
            entites.get(ligneSurvolee).colorier(contexte, AUBURN);
        }
        liste.dessiner(contexte);
        nvgRestore(contexte);
    }

    private enum TypeEcran {JETONS, TRANSPORT, ACTIONS}

    private enum Genre {FERMER, RETOUR, PAGE, JETON, CIBLE, ACTION}

    private record Cle(CoordonneeCase caseId, List<Maillage> jetons) {
        private Cle {
            jetons = List.copyOf(jetons);
        }
    }

    private record Indicateur(Rectangle rectangle, boolean individuel) {
    }

    private record Ecran(TypeEcran genre, Maillage transport, Maillage cible, int page) {
    }

    private record Ligne(Supplier<String> libelle, Genre genre, Identifiable cible) {
    }
}
