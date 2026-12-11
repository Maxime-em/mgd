package org.mgd.lwjgl.affichage.element;

import org.mgd.lwjgl.EtatVisuel;
import org.mgd.lwjgl.Fenetre;
import org.mgd.lwjgl.affichage.element.forme.EntourageJeton;
import org.mgd.lwjgl.affichage.element.forme.Maillage;
import org.mgd.lwjgl.affichage.element.forme.Quadrilatere;
import org.mgd.lwjgl.exception.LwjglException;
import org.mgd.lwjgl.interne.GestionnaireOmbrages;
import org.mgd.utilitaire.Flux;

import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Quadrillage extends GroupeFormes<String> {
    private static final String GROUPE_CASES = "cases";
    private static final String GROUPE_JETONS = "jetons";
    public static final int NOMBRE_JETONS_VISIBLES = 4;
    public static final int NOMBRE_JETONS_CASE_SURCHARGEE = 3;
    private static final Map<Long, Float[][]> COORDONNEES_CENTRES_GRAVITES_JETONS = Map.of(
            1L, new Float[][]{{0.5f, 0.5f}},
            2L, new Float[][]{{0.75f, 0.75f}, {0.25f, 0.25f}},
            3L, new Float[][]{{0.75f, 0.25f}, {0.75f, 0.75f}, {0.25f, 0.75f}},
            4L, new Float[][]{{0.75f, 0.25f}, {0.75f, 0.75f}, {0.25f, 0.75f}, {0.25f, 0.25f}}
    );

    private final int largeurCarte;
    private final int largeurJeton;
    private final int hauteurJeton;
    private final int largeur;
    private final int hauteur;
    private final int nombreLignes;
    private final int nombreColonnes;
    private final int nombreLignesJetons;
    private final int nombreColonnesJetons;
    private final Map<CoordonneeCase, Maillage> casesParIndex;
    private final Map<Maillage, CoordonneeCase> indexParJetons;
    private final boolean entourerJetons;
    private final Map<CoordonneeCase, List<EmplacementJetons>> emplacementsJetons = new HashMap<>();
    private Function<Maillage, ?> categorieJeton = _ -> "";

    public Quadrillage(Fenetre parent, int[] tailleQuadrillage, int[] tailleJetons, float[] translation, Map<String, Path> textures, boolean entourerJetons) throws LwjglException {
        super(parent,
                "quadrillage",
                -1,
                verifierDimensions(tailleQuadrillage, tailleJetons, translation, entourerJetons),
                new float[]{1f, 1f, 1f},
                new float[]{0f, 0f, 0f},
                textures);
        this.entourerJetons = entourerJetons;
        this.largeurCarte = tailleQuadrillage[2];
        this.largeurJeton = tailleJetons[2];
        this.hauteurJeton = tailleJetons[3];
        this.nombreLignesJetons = tailleJetons[0];
        this.nombreColonnesJetons = tailleJetons[1];
        this.largeur = Math.addExact(largeurCarte, Math.multiplyExact(tailleJetons[1], largeurJeton));
        this.hauteur = Math.max(tailleQuadrillage[3], Math.multiplyExact(tailleJetons[0], hauteurJeton));
        this.nombreLignes = tailleQuadrillage[0];
        this.nombreColonnes = tailleQuadrillage[1];
        int largeurCase = largeurCarte / tailleQuadrillage[1];
        int hauteurCase = tailleQuadrillage[3] / nombreLignes;
        this.casesParIndex = Flux.fluxPairesEntiers(tailleQuadrillage[1], nombreLignes)
                .collect(Collectors.toMap(
                        index -> new CoordonneeCase(nombreLignes - index[1] - 1, index[0]),
                        index -> new Quadrilatere(parent,
                                this,
                                "case",
                                index[1] + 1f,
                                index[0] + 1f,
                                index[1],
                                index[0],
                                0f,
                                new float[]{
                                        (float) (index[0] + 1) * largeurCase / this.largeur, (float) (nombreLignes - index[1] - 1) * hauteurCase / this.hauteur,
                                        (float) index[0] * largeurCase / this.largeur, (float) (nombreLignes - index[1] - 1) * hauteurCase / this.hauteur,
                                        (float) index[0] * largeurCase / this.largeur, (float) (nombreLignes - index[1]) * hauteurCase / this.hauteur,
                                        (float) (index[0] + 1) * largeurCase / this.largeur, (float) (nombreLignes - index[1]) * hauteurCase / this.hauteur
                                })));
        ajouter(GROUPE_CASES, this.casesParIndex.values());
        this.indexParJetons = new HashMap<>();
    }

    private static String genererGroupeJetons(Integer ligneCase, Integer colonneCase) {
        return MessageFormat.format("{0}-{1}-{2}", GROUPE_JETONS, ligneCase, colonneCase);
    }

    private static float[] verifierDimensions(int[] tailleQuadrillage, int[] tailleJetons, float[] translation, boolean entourerJetons) {
        if (tailleQuadrillage == null || tailleQuadrillage.length < 4
                || tailleJetons == null || tailleJetons.length < 4) {
            throw new IllegalArgumentException("Les dimensions du quadrillage et des jetons doivent contenir quatre valeurs.");
        }
        if (Arrays.stream(tailleQuadrillage).limit(4).anyMatch(dimension -> dimension <= 0)
                || Arrays.stream(tailleJetons).limit(4).anyMatch(dimension -> dimension <= 0)) {
            throw new IllegalArgumentException("Les dimensions du quadrillage et des jetons doivent être positives.");
        }
        if (tailleQuadrillage[2] < tailleQuadrillage[1] || tailleQuadrillage[3] < tailleQuadrillage[0]) {
            throw new IllegalArgumentException("Chaque case du quadrillage doit avoir une largeur et une hauteur positives.");
        }
        long largeurTotale = tailleQuadrillage[2] + (long) tailleJetons[1] * tailleJetons[2];
        long hauteurTotale = (long) tailleJetons[0] * tailleJetons[3];
        if (largeurTotale > Integer.MAX_VALUE || hauteurTotale > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Les dimensions calculées du quadrillage dépassent les limites autorisées.");
        }
        if (entourerJetons && (!GestionnaireOmbrages.programmes("entourage-jeton").containsKey(EtatVisuel.PSEUDO_SURVOLE)
                || !GestionnaireOmbrages.programmes("entourage-jeton").containsKey(EtatVisuel.PSEUDO_ACTIVER))) {
            throw new IllegalStateException("Les programmes d'ombrage de survol et d'activation des entourages sont requis.");
        }
        return translation;
    }

    public void placerJetons(int ligneCase, int colonneCase) {
        verifierCoordonneesCase(ligneCase, colonneCase);
        placer(genererGroupeJetons(ligneCase, colonneCase), ligneCase, colonneCase);
    }

    private void placer(String groupe, Integer ligneCase, Integer colonneCase) {
        Optional.ofNullable(groupes.get(groupe)).ifPresent(_ -> {
            List<Maillage> jetons = fluxFormesAffichables(groupe).toList();
            int individuels = Math.min(jetons.size(), NOMBRE_JETONS_VISIBLES);
            Map<Object, List<Maillage>> masques = new LinkedHashMap<>();
            if (jetons.size() > NOMBRE_JETONS_VISIBLES) {
                individuels = NOMBRE_JETONS_CASE_SURCHARGEE;
                while (true) {
                    masques.clear();
                    jetons.subList(individuels, jetons.size()).forEach(jeton ->
                            masques.computeIfAbsent(categorieJeton.apply(jeton), _ -> new ArrayList<>()).add(jeton));
                    if (individuels + masques.size() <= NOMBRE_JETONS_VISIBLES) {
                        break;
                    }
                    if (individuels == 0) {
                        throw new IllegalStateException("Trop de catégories de jetons pour les emplacements disponibles.");
                    }
                    individuels--;
                }
            }
            List<EmplacementJetons> emplacements = new ArrayList<>();
            for (int i = 0; i < individuels; i++) {
                emplacements.add(new EmplacementJetons(List.of(jetons.get(i)), true, i));
            }
            for (List<Maillage> elements : masques.values()) {
                emplacements.add(new EmplacementJetons(List.copyOf(elements), false, emplacements.size()));
            }
            emplacementsJetons.put(new CoordonneeCase(ligneCase, colonneCase), List.copyOf(emplacements));
            if (!emplacements.isEmpty()) {
                Float[][] centres = COORDONNEES_CENTRES_GRAVITES_JETONS.get((long) emplacements.size());
                for (EmplacementJetons emplacement : emplacements) {
                    Float[] coordonnees = centres[emplacement.index()];
                    for (Maillage forme : emplacement.jetons()) {
                        forme.afficherSurCarte(emplacement.individuel());
                        forme.repositionner(new float[]{colonneCase + coordonnees[0], nombreLignes - 1 - ligneCase + coordonnees[1], 0f}, 1_000);
                    }
                }
            }
            fluxFormesInvisibles(groupe).forEach(forme -> forme.repositionner(new float[]{colonneCase + 0.5f, nombreLignes - 1 - ligneCase + 0.5f, 0f}, 1_000));
        });
    }

    public void categoriserJetons(Function<Maillage, ?> categorie) {
        categorieJeton = Objects.requireNonNull(categorie);
    }

    public Map<CoordonneeCase, List<EmplacementJetons>> emplacementsJetons() {
        return Collections.unmodifiableMap(emplacementsJetons);
    }

    public List<Maillage> jetonsVisibles(CoordonneeCase coordonnee) {
        verifierCoordonneesCase(coordonnee.ligne(), coordonnee.colonne());
        return fluxFormesAffichables(genererGroupeJetons(coordonnee.ligne(), coordonnee.colonne())).toList();
    }

    private Stream<Maillage> fluxFormesAffichables(String groupe) {
        return groupes.getOrDefault(groupe, Collections.emptyList()).stream().filter(Maillage::visible);
    }

    private Stream<Maillage> fluxFormesInvisibles(String groupe) {
        return groupes.getOrDefault(groupe, Collections.emptyList()).stream().filter(forme -> !forme.visible());
    }

    public Maillage ajouterJeton(Integer ligneCase, Integer colonneCase, int ligneJeton, int colonneJeton) {
        verifierCoordonneesCase(ligneCase, colonneCase);
        if (ligneJeton < 0 || colonneJeton < 0 || ligneJeton >= tailleJetonsLignes() || colonneJeton >= tailleJetonsColonnes()) {
            throw new IndexOutOfBoundsException("Les coordonnées du jeton à afficher sont hors limites.");
        }
        Quadrilatere jeton = new Quadrilatere(parent,
                this,
                "jeton",
                (nombreLignes - ligneCase - 1f) + 0.25f,
                colonneCase + 0.25f,
                nombreLignes - ligneCase - 1f,
                colonneCase,
                0f,
                new float[]{
                        (float) (largeurCarte + (colonneJeton + 1) * largeurJeton) / largeur, (float) (ligneJeton * hauteurJeton) / hauteur,
                        (float) (largeurCarte + colonneJeton * largeurJeton) / largeur, (float) (ligneJeton * hauteurJeton) / hauteur,
                        (float) (largeurCarte + colonneJeton * largeurJeton) / largeur, (float) ((ligneJeton + 1) * hauteurJeton) / hauteur,
                        (float) (largeurCarte + (colonneJeton + 1) * largeurJeton) / largeur, (float) ((ligneJeton + 1) * hauteurJeton) / hauteur
                });
        jeton.apparaitre();
        if (entourerJetons) {
            try {
                ajouterEntourage(jeton, new EntourageJeton(parent, this, nombreLignes - ligneCase - 1f, colonneCase));
            } catch (RuntimeException | Error erreur) {
                jeton.nettoyer();
                throw erreur;
            }
        }
        String groupe = genererGroupeJetons(ligneCase, colonneCase);
        ajouter(groupe, jeton);
        placer(groupe, ligneCase, colonneCase);
        indexParJetons.put(jeton, new CoordonneeCase(ligneCase, colonneCase));
        return jeton;
    }

    public void desactiverJetons() {
        indexParJetons.keySet().forEach(Maillage::desactiver);
    }

    public void deplacer(Maillage jeton, Integer ligneCase, Integer colonneCase) {
        Objects.requireNonNull(jeton, "Le jeton ne peut pas être null.");
        verifierCoordonneesCase(ligneCase, colonneCase);
        CoordonneeCase index = indexParJetons.get(jeton);
        if (index == null) {
            throw new IllegalArgumentException("Le jeton n'appartient pas à ce quadrillage.");
        }

        String groupeSource = genererGroupeJetons(index.ligne(), index.colonne());
        supprimer(groupeSource, jeton);
        placer(groupeSource, index.ligne(), index.colonne());

        String groupeCible = genererGroupeJetons(ligneCase, colonneCase);
        ajouter(groupeCible, jeton);
        placer(groupeCible, ligneCase, colonneCase);

        indexParJetons.put(jeton, new CoordonneeCase(ligneCase, colonneCase));
    }

    public Map<CoordonneeCase, Maillage> casesParIndex() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(casesParIndex));
    }

    public Map<CoordonneeCase, List<Maillage>> casesSurchargees() {
        Map<CoordonneeCase, List<Maillage>> resultat = new LinkedHashMap<>();
        indexParJetons.values().stream().distinct()
                .sorted(Comparator.comparingInt(CoordonneeCase::ligne).thenComparingInt(CoordonneeCase::colonne))
                .forEach(coordonnee -> {
                    List<Maillage> jetons = jetonsVisibles(coordonnee);
                    if (jetons.size() > NOMBRE_JETONS_VISIBLES) {
                        resultat.put(coordonnee, jetons);
                    }
                });
        return resultat;
    }

    public void mettreEnAvant(Maillage jeton) {
        CoordonneeCase coordonnee = Objects.requireNonNull(indexParJetons.get(jeton), "Le jeton n'appartient pas à ce quadrillage.");
        if (jeton.visible() && !jeton.afficheSurCarte()) {
            String groupe = genererGroupeJetons(coordonnee.ligne(), coordonnee.colonne());
            List<Maillage> jetons = groupes.get(groupe);
            jetons.remove(jeton);
            jetons.addFirst(jeton);
            placer(groupe, coordonnee.ligne(), coordonnee.colonne());
        }
    }

    public record EmplacementJetons(List<Maillage> jetons, boolean individuel, int index) {
    }

    private void verifierCoordonneesCase(Integer ligne, Integer colonne) {
        Objects.requireNonNull(ligne, "La ligne ne peut pas être null.");
        Objects.requireNonNull(colonne, "La colonne ne peut pas être null.");
        if (ligne < 0 || ligne >= nombreLignes || colonne < 0 || colonne >= nombreColonnes) {
            throw new IndexOutOfBoundsException("Les coordonnées de la case sont hors limites.");
        }
    }

    private int tailleJetonsLignes() {
        return nombreLignesJetons;
    }

    private int tailleJetonsColonnes() {
        return nombreColonnesJetons;
    }

    @Override
    public void apparaitre() {
        super.apparaitre();
        groupes.get(GROUPE_CASES).forEach(Maillage::apparaitre);
    }

    @Override
    public void disparaitre() {
        super.disparaitre();
        groupes.keySet().forEach(groupe -> groupes.get(groupe).forEach(Maillage::disparaitre));
    }

    public record CoordonneeCase(int ligne, int colonne) {
    }
}
