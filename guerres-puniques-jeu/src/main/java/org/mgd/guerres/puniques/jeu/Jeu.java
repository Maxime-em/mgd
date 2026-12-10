package org.mgd.guerres.puniques.jeu;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.mgd.connexion.exception.ConnexionException;
import org.mgd.guerres.puniques.coeur.Jabm;
import org.mgd.guerres.puniques.coeur.JabmConnexion;
import org.mgd.guerres.puniques.coeur.objet.*;
import org.mgd.guerres.puniques.jeu.exception.JeuException;
import org.mgd.guerres.puniques.jeu.souscription.*;
import org.mgd.jab.persistence.exception.JaoExecutionException;
import org.mgd.jab.persistence.exception.JaoParseException;
import org.mgd.utilitaire.Fichiers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Jeu {
    public static final String NOM_GROUPE_TYPES_UNITES = "unites";
    public static final String NOM_GROUPE_TYPES_TRANSPORTS = "transports";
    public static final String NOM_GROUPE_TYPES_ARMEES = "armees";

    private static final Logger LOGGER = LogManager.getLogger(Jeu.class);
    private final Properties proprietes;
    private final Jabm jabm;
    private final Registre registre;
    private final LinkedList<ChangementPartie> changementsParties;
    private final LinkedList<ChangementSelection> changementsSelection;
    private final LinkedList<ChangementDeselection> changementsDeselection;
    private final LinkedList<ChangementSelectionCivilisation> changementsSelectionCivilisation;
    private final LinkedList<ChangementDesCivilisation> changementsDesCivilisation;
    private final LinkedList<ChangementDesActions> changementsDesActions;
    private final LinkedList<ChangementPointsAction> changementsPointsAction;
    private final LinkedList<ChangementDeploiement> changementsDeploiement;
    private final LinkedList<ChangementDeplacement> changementsDeplacement;
    private final LinkedList<ChangementAttaque> changementsAttaque;
    private final LinkedList<ChangementEmbarquement> changementsEmbarquement;
    private final LinkedList<ChangementDebarquement> changementsDebarquement;
    private final LinkedList<ChangementAttaqueCivilisation> changementsAttaqueCivilisation;
    private final String[] aliass;

    private Partie partieEnCours;
    private Tangible<? extends Type> selection;

    public Jeu(Properties proprietes) throws JeuException {
        try {
            this.proprietes = proprietes;
            this.jabm = new JabmConnexion(proprietes).ouvrir().getInstance();
            this.registre = this.jabm.registre();
            this.changementsParties = new LinkedList<>();
            this.changementsSelection = new LinkedList<>();
            this.changementsDeselection = new LinkedList<>();
            this.changementsSelectionCivilisation = new LinkedList<>();
            this.changementsDesCivilisation = new LinkedList<>();
            this.changementsDesActions = new LinkedList<>();
            this.changementsPointsAction = new LinkedList<>();
            this.changementsDeploiement = new LinkedList<>();
            this.changementsDeplacement = new LinkedList<>();
            this.changementsAttaque = new LinkedList<>();
            this.changementsEmbarquement = new LinkedList<>();
            this.changementsDebarquement = new LinkedList<>();
            this.changementsAttaqueCivilisation = new LinkedList<>();
            this.aliass = obtenirCivilisations();
        } catch (ConnexionException | IOException | JaoExecutionException | JaoParseException e) {
            throw new JeuException(e);
        }
    }

    public Registre registre() throws JeuException {
        try {
            return jabm.registre();
        } catch (IOException | JaoExecutionException | JaoParseException e) {
            throw new JeuException(e);
        }
    }

    public void nouvellePartie(int[] taille) {
        verifierConfiguration();
        try {
            int rang = 1;
            AtomicReference<String> nouveauNom = new AtomicReference<>("Partie " + rang);
            while (registre.getInformations().values().stream().anyMatch(informations -> informations.getNom().equals(nouveauNom.get()))) {
                nouveauNom.set("Partie " + ++rang);
            }
            UUID uuidFichier = UUID.randomUUID();
            Informations informations = jabm.creerInformations(nouveauNom.get());
            registre.getInformations().put(uuidFichier, informations);
            registre.ajouterEnfant(informations);
            registre.sauvegarder();

            partieEnCours = jabm.creerPartie(informations, taille);
            partieEnCours.setInformations(informations);

            List<TypeRegion> typesRegion = Arrays.stream(obtenirTypesRegions())
                    .map(this::nouveauTypeRegion)
                    .filter(Optional::isPresent)
                    .map(option -> {
                        TypeRegion type = option.get();
                        type.ajouterParent(partieEnCours);
                        return type;
                    })
                    .toList();
            partieEnCours.getMonde().getTypes().addAll(typesRegion);

            Map<String, Civilisation> civilisations = new HashMap<>();
            Arrays.stream(aliass).forEach(alias -> {
                try {
                    List<TypeUnite> typesUnites = fluxTypes(alias, NOM_GROUPE_TYPES_UNITES)
                            .map(type -> nouveauTypeUnite(alias, type, typesRegion))
                            .filter(Optional::isPresent)
                            .map(Optional::get)
                            .toList();

                    List<TypeTransport> typesTransports = fluxTypes(alias, NOM_GROUPE_TYPES_TRANSPORTS)
                            .map(type -> nouveauTypeTransport(alias, type, typesRegion))
                            .filter(Optional::isPresent)
                            .map(Optional::get)
                            .toList();

                    List<TypeArmee> typeArmees = fluxTypes(alias, NOM_GROUPE_TYPES_ARMEES)
                            .map(type -> nouveauTypeArmee(alias, type))
                            .filter(Optional::isPresent)
                            .map(Optional::get)
                            .toList();

                    Civilisation civilisation = jabm.creerCivilisation(obtenirProprieteCivilisation(alias, "nom"),
                            typesUnites,
                            typesTransports,
                            typeArmees,
                            partieEnCours.getMonde().getRegion(obtenirIndexCapitaleCivilisation(alias)));
                    civilisation.getResultatsDeCivilisation().addAll(obtenirResultatsCivilisation(alias));

                    List<Unite> unites = typesUnites.stream()
                            .flatMap(type -> IntStream.range(0, type.getMaximum())
                                    .mapToObj(_ -> nouvelleUnite(civilisation, type))
                                    .filter(Optional::isPresent)
                                    .map(Optional::get))
                            .toList();
                    civilisation.getReserve().getUnites().addAll(unites);

                    partieEnCours.getCivilisations().add(civilisation);
                    partieEnCours.ajouterEnfant(civilisation);
                    civilisations.put(obtenirProprieteCivilisation(alias, "code"), civilisation);
                } catch (JaoExecutionException | JaoParseException | NumberFormatException e) {
                    LOGGER.error("Impossible de construire la civilisation {}.", aliass, e);
                }
            });

            parcourirRegionCarte("types", (region, codes) -> region.getTypes().addAll(partieEnCours.getMonde().getTypes(codes)));
            parcourirRegionCarte("alignements", (Region region, String codes) -> {
                try {
                    region.ajouterAlignementAmi(codes, civilisations);
                    region.ajouterParent(partieEnCours);
                } catch (JaoExecutionException | JaoParseException e) {
                    LOGGER.error("Impossible d'ajouter les alignements", e);
                }
            });

            jabm.persister(uuidFichier.toString(), partieEnCours);

            selection = null;
            changementsParties.forEach(changement -> changement.traiter(partieEnCours));
        } catch (IOException | JaoExecutionException | JaoParseException e) {
            LOGGER.error("Impossible de créer une nouvelle partie.", e);
        }
    }

    private Optional<TypeRegion> nouveauTypeRegion(String nom) {
        try {
            return Optional.of(jabm.creerTypeRegion(obtenirCodeTypeRegion(nom)));
        } catch (JaoExecutionException | JaoParseException e) {
            LOGGER.error("Impossible de construire le type de région {}.", nom, e);
            return Optional.empty();
        }
    }

    private Optional<TypeArmee> nouveauTypeArmee(String alias, String type) {
        try {
            TypeArmee typeArmee = jabm.creerTypeArmee(type,
                    obtenirTextureType(alias, NOM_GROUPE_TYPES_ARMEES, type),
                    obtenirLibelleType(alias, NOM_GROUPE_TYPES_ARMEES, type),
                    obtenirDesignationType(alias, NOM_GROUPE_TYPES_ARMEES, type),
                    null);
            partieEnCours.ajouterEnfant(typeArmee);
            return Optional.of(typeArmee);
        } catch (JaoExecutionException | JaoParseException e) {
            LOGGER.error("Impossible de construire le type d'armée {} de la civilisation {}.", type, alias, e);
            return Optional.empty();
        }
    }

    private Optional<TypeTransport> nouveauTypeTransport(String alias, String type, Collection<TypeRegion> typeRegions) {
        try {
            TypeTransport typeTransport = jabm.creerTypeTransport(type,
                    obtenirPraticablesType(alias, NOM_GROUPE_TYPES_TRANSPORTS, type, typeRegions),
                    obtenirTextureType(alias, NOM_GROUPE_TYPES_TRANSPORTS, type),
                    obtenirLibelleType(alias, NOM_GROUPE_TYPES_TRANSPORTS, type),
                    obtenirDesignationType(alias, NOM_GROUPE_TYPES_TRANSPORTS, type),
                    obtenirMaximumType(alias, NOM_GROUPE_TYPES_TRANSPORTS, type));
            partieEnCours.ajouterEnfant(typeTransport);
            return Optional.of(typeTransport);
        } catch (JaoExecutionException | JaoParseException e) {
            LOGGER.error("Impossible de construire le type de transport {} de la civilisation {}.", type, alias, e);
            return Optional.empty();
        }
    }

    private Optional<TypeUnite> nouveauTypeUnite(String alias, String type, Collection<TypeRegion> typeRegions) {
        try {
            TypeUnite typeUnite = jabm.creerTypeUnite(type,
                    obtenirPraticablesType(alias, NOM_GROUPE_TYPES_UNITES, type, typeRegions),
                    obtenirLibelleType(alias, NOM_GROUPE_TYPES_UNITES, type),
                    obtenirDesignationType(alias, NOM_GROUPE_TYPES_UNITES, type),
                    obtenirMaximumType(alias, NOM_GROUPE_TYPES_UNITES, type),
                    obtenirNombreType(alias, NOM_GROUPE_TYPES_UNITES, type, "vie"),
                    obtenirNombreType(alias, NOM_GROUPE_TYPES_UNITES, type, "force"),
                    obtenirNombreType(alias, NOM_GROUPE_TYPES_UNITES, type, "coutAffectation"),
                    obtenirProprieteType(alias, NOM_GROUPE_TYPES_UNITES, type, "typeUniteRequis"));
            partieEnCours.ajouterEnfant(typeUnite);
            return Optional.of(typeUnite);
        } catch (JaoExecutionException | JaoParseException e) {
            LOGGER.error("Impossible de construire le type d'unité {} de la civilisation {}.", type, alias, e);
            return Optional.empty();
        }
    }

    private Optional<Unite> nouvelleUnite(Civilisation civilisation, TypeUnite type) {
        try {
            Unite unite = jabm.creerUnite(civilisation, type);
            partieEnCours.ajouterEnfant(unite);
            return Optional.of(unite);
        } catch (JaoExecutionException | JaoParseException e) {
            LOGGER.error("Impossible de construire une unité de type {}.", type, e);
            return Optional.empty();
        }
    }

    private void parcourirRegionCarte(String nom, BiConsumer<Region, String> action) {
        String fichier = obtenirCarte(nom);
        if (fichier == null) {
            throw new IllegalStateException(MessageFormat.format("Aucun fichier pour la carte {0} n''existe pas dans le fichier de configuration.", nom));
        }
        Path chemin = Path.of(fichier);
        if (!Files.isRegularFile(chemin)) {
            throw new IllegalStateException(MessageFormat.format("Le chemin {0} doit être un fichier.", chemin));
        }

        Fichiers.parcourir(chemin, (ligne, colonne) -> partieEnCours.getMonde().getRegion(ligne, colonne), action);
    }

    private String obtenirCarte(String nom) {
        return proprietes.getProperty(MessageFormat.format("application.jeu.regions.{0}.carte", nom));
    }

    private String[] obtenirCivilisations() {
        return proprietes.getProperty("application.jeu.civilisations").split(";");
    }

    private String obtenirProprieteCivilisation(String alias, String nom) {
        return proprietes.getProperty(MessageFormat.format("application.jeu.civilisations.{0}.{1}", alias, nom));
    }

    private Set<Integer> obtenirResultatsCivilisation(String alias) {
        String resultats = obtenirProprieteCivilisation(alias, "resultatsDe");
        if (resultats == null || resultats.isBlank()) {
            throw new IllegalArgumentException(MessageFormat.format("Résultats du dé manquants pour la civilisation {0}.", alias));
        }
        Set<Integer> valeurs = new HashSet<>();
        for (String resultat : resultats.split(";", -1)) {
            int valeur;
            try {
                valeur = Integer.parseInt(resultat.trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(MessageFormat.format("Résultat du dé invalide pour la civilisation {0} : {1}", alias, resultat), e);
            }
            if (valeur < 1 || valeur > 6 || !valeurs.add(valeur)) {
                throw new IllegalArgumentException(MessageFormat.format("Résultat du dé invalide ou répété pour la civilisation {0} : {1}", alias, valeur));
            }
        }
        return valeurs;
    }

    private void verifierConfiguration() {
        Set<Integer> resultats = new HashSet<>();
        Set<String> noms = new HashSet<>();
        Set<String> aliasUniques = new HashSet<>();
        for (String alias : aliass) {
            verifierIdentiteCivilisation(alias, aliasUniques, noms);
            verifierResultatsCivilisation(alias, resultats);
            verifierTypesUnites(alias);
            verifierTypesTransports(alias);
        }
        if (resultats.size() != 6) {
            throw new IllegalArgumentException("Chaque résultat du dé de civilisation de 1 à 6 doit être attribué.");
        }
    }

    private void verifierIdentiteCivilisation(String alias, Set<String> aliasUniques, Set<String> noms) {
        if (alias.isBlank() || !aliasUniques.add(alias)) {
            throw new IllegalArgumentException(MessageFormat.format("Alias de civilisation vide ou répété : {0}", alias));
        }
        String nom = obtenirProprieteCivilisation(alias, "nom");
        if (nom == null || nom.isBlank() || !noms.add(nom)) {
            throw new IllegalArgumentException(MessageFormat.format("Nom de civilisation manquant ou répété pour {0}.", alias));
        }
    }

    private void verifierResultatsCivilisation(String alias, Set<Integer> resultats) {
        for (int resultat : obtenirResultatsCivilisation(alias)) {
            if (!resultats.add(resultat)) {
                throw new IllegalArgumentException(MessageFormat.format("Résultat du dé attribué à plusieurs civilisations : {0}", resultat));
            }
        }
    }

    private void verifierTypesUnites(String alias) {
        List<String> types = fluxTypes(alias, NOM_GROUPE_TYPES_UNITES).toList();
        for (String type : types) {
            obtenirMaximumType(alias, NOM_GROUPE_TYPES_UNITES, type);
            verifierCoutAffectation(alias, type);
            String requis = obtenirProprieteType(alias, NOM_GROUPE_TYPES_UNITES, type, "typeUniteRequis");
            if (requis != null && !types.contains(requis)) {
                throw new IllegalArgumentException(MessageFormat.format("Type d''unité requis inconnu pour {0}.{1} : {2}", alias, type, requis));
            }
        }
    }

    private void verifierCoutAffectation(String alias, String type) {
        String cout = obtenirProprieteType(alias, NOM_GROUPE_TYPES_UNITES, type, "coutAffectation");
        try {
            if (cout == null || Integer.parseInt(cout) < 0) {
                throw new IllegalArgumentException(MessageFormat.format("Coût d''affectation invalide pour {0}.{1} : {2}", alias, type, cout));
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(MessageFormat.format("Coût d''affectation invalide pour {0}.{1} : {2}", alias, type, cout), e);
        }
    }

    private void verifierTypesTransports(String alias) {
        fluxTypes(alias, NOM_GROUPE_TYPES_TRANSPORTS)
                .forEach(type -> obtenirMaximumType(alias, NOM_GROUPE_TYPES_TRANSPORTS, type));
    }

    private Integer[] obtenirIndexCapitaleCivilisation(String alias) {
        return Arrays.stream((obtenirProprieteCivilisation(alias, "capitale").split(";"))).map(Integer::valueOf).toArray(Integer[]::new);
    }

    private String[] obtenirTypesRegions() {
        return proprietes.getProperty("application.jeu.regions.types").split(";");
    }

    private String obtenirCodeTypeRegion(String type) {
        return proprietes.getProperty(MessageFormat.format("application.jeu.regions.{0}.{1}", type, "code"));
    }

    private Stream<String> fluxTypes(String alias, String groupe) {
        return Arrays.stream(proprietes.getProperty(MessageFormat.format("application.jeu.civilisations.{0}.{1}.types", alias, groupe)).split(";"));
    }

    private String obtenirProprieteType(String alias, String groupe, String type, String nom) {
        return proprietes.getProperty(MessageFormat.format("application.jeu.civilisations.{0}.{1}.{2}.{3}", alias, groupe, type, nom));
    }

    private String obtenirLibelleType(String alias, String groupe, String type) {
        return obtenirProprieteType(alias, groupe, type, "libelle");
    }

    private String obtenirDesignationType(String alias, String groupe, String type) {
        return obtenirProprieteType(alias, groupe, type, "designation");
    }

    private List<TypeRegion> obtenirPraticablesType(String alias, String groupe, String type, Collection<TypeRegion> typeRegions) {
        return Arrays.stream(obtenirProprieteType(alias, groupe, type, "praticables").split(";"))
                .map(praticable -> typeRegions.stream().filter(typeRegion -> Objects.equals(praticable, typeRegion.getCode())).findFirst())
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
    }

    private Integer[] obtenirTextureType(String alias, String groupe, String type) {
        return Arrays.stream(obtenirProprieteType(alias, groupe, type, "texture").split(";")).map(Integer::valueOf).toArray(Integer[]::new);
    }

    private Integer obtenirNombreType(String alias, String groupe, String type, String nom) {
        return Integer.valueOf(obtenirProprieteType(alias, groupe, type, nom));
    }

    private Integer obtenirMaximumType(String alias, String groupe, String type) {
        String valeur = obtenirProprieteType(alias, groupe, type, "maximum");
        try {
            int maximum = Integer.parseInt(valeur);
            if (maximum < 0) {
                throw new NumberFormatException("Le maximum est négatif.");
            }
            return maximum;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(MessageFormat.format("Maximum invalide pour {0}.{1}.{2} : {3}", alias, groupe, type, valeur), e);
        }
    }

    public void demarrerPartie(UUID uuidFichier) {
        try {
            partieEnCours = jabm.partie(uuidFichier);
            selection = null;
            changementsParties.forEach(changement -> changement.traiter(partieEnCours));
        } catch (IOException | JaoExecutionException | JaoParseException e) {
            LOGGER.error("Impossible de démarrer la partie {}.", uuidFichier, e);
        }
    }

    public void lancerDes() {
        Objects.requireNonNull(partieEnCours, "Aucune partie n'est en cours.");
        partieEnCours.getDesCivilisation().lancer();
        partieEnCours.getDesActions().lancer();
        if (partieEnCours.getDesCivilisation().getValeur() >= 5) {
            partieEnCours.getDesActions().exploser();
        }
        partieEnCours.setPointsAction(partieEnCours.getDesActions().getValeur());
        partieEnCours.sauvegarder();
        if (selection != null) {
            deselectionner();
        }
        changementsDesCivilisation.forEach(changement -> changement.traiter(partieEnCours.getDesCivilisation()));
        changementsDesActions.forEach(changement -> changement.traiter(partieEnCours.getDesActions()));
        notifierPointsAction();
    }

    private boolean autoriser(Civilisation civilisation, CoutAction action) {
        return autoriser(civilisation, action.getPointsAction());
    }

    private boolean autoriser(Civilisation civilisation, int cout) {
        if (partieEnCours == null || partieEnCours.getDesCivilisation().getValeur() == null) {
            LOGGER.info("Action impossible avant le premier lancer des dés.");
            return false;
        }
        int valeur = partieEnCours.getDesCivilisation().getValeur();
        if (civilisation == null || partieEnCours.getCivilisations().stream().noneMatch(element -> element == civilisation)
                || !civilisation.getResultatsDeCivilisation().contains(valeur)) {
            LOGGER.info("Action impossible pour une civilisation inactive.");
            return false;
        }
        if (partieEnCours.getPointsAction() < cout) {
            LOGGER.info("Points d'action insuffisants : {} nécessaires.", cout);
            return false;
        }
        return true;
    }

    private void debiter(CoutAction action) {
        debiter(action.getPointsAction());
    }

    private void debiter(int cout) {
        if (cout != 0) {
            partieEnCours.setPointsAction(partieEnCours.getPointsAction() - cout);
        }
        partieEnCours.sauvegarder();
        if (cout != 0) {
            notifierPointsAction();
        }
    }

    private void notifierPointsAction() {
        changementsPointsAction.forEach(changement -> changement.traiter(partieEnCours.getPointsAction()));
    }

    public <T extends Type> void deployer(Civilisation civilisation, T type) {
        Objects.requireNonNull(civilisation);
        Objects.requireNonNull(type);
        if (!autoriser(civilisation, CoutAction.DEPLOIEMENT)) {
            return;
        }
        boolean typeAutorise = switch (type) {
            case TypeArmee typeArmee -> civilisation.getTypeArmees().stream().anyMatch(element -> element == typeArmee);
            case TypeTransport typeTransport ->
                    civilisation.getTypesTransports().stream().anyMatch(element -> element == typeTransport);
            default -> false;
        };
        if (!typeAutorise) {
            LOGGER.info("Type de déploiement non disponible pour la civilisation {}.", civilisation.getNom());
            return;
        }
        if (type instanceof TypeArmee && civilisation.getArmees().stream().anyMatch(armee -> armee.getUnites().isEmpty())) {
            LOGGER.info("Une armée vide existe déjà pour {}.", civilisation.getNom());
            return;
        }
        try {
            if (!type.limiteAtteinte(civilisation.getTangible(type).stream().filter(element -> element.getType() == type).count())) {
                Region region = civilisation.getCapitale();
                if (region != null) {
                    switch (type) {
                        case TypeArmee typeArmee -> {
                            Armee armee = jabm.creerArmee(civilisation, typeArmee);
                            armee.ajouterParent(partieEnCours);
                            region.getArmees().add(armee);
                            civilisation.getArmees().add(armee);
                            partieEnCours.sauvegarder();
                            changementsDeploiement.forEach(changement -> changement.traiter(civilisation, armee, region));
                        }
                        case TypeTransport typeTransport -> {
                            Transport transport = jabm.creerTransport(civilisation, typeTransport);
                            transport.ajouterParent(partieEnCours);
                            region.getTransports().add(transport);
                            civilisation.getTransports().add(transport);
                            partieEnCours.sauvegarder();
                            changementsDeploiement.forEach(changement -> changement.traiter(civilisation, transport, region));
                        }
                        default ->
                                throw new IllegalStateException(MessageFormat.format("Le type {0} ne peut être déployé", type));
                    }
                } else {
                    LOGGER.info("Déploiement impossible : la civilisation {} n'a pas de capitale.", civilisation.getNom());
                }
            } else {
                LOGGER.info("Déploiement impossible : la limite du type {} est atteinte.", type.getNom());
            }
        } catch (JaoExecutionException | JaoParseException e) {
            LOGGER.error("Impossible de déployer une armée", e);
        }
    }

    public void rattacher(Civilisation civilisation, Armee armee, TypeUnite type) {
        Objects.requireNonNull(civilisation);
        Objects.requireNonNull(armee);
        Objects.requireNonNull(type);
        int cout = Objects.requireNonNull(type.getCoutAffectation(), "Le coût d'affectation du type d'unité est absent.");
        if (!autoriser(civilisation, cout)) {
            return;
        }
        if (armee.getOrigine() != civilisation || civilisation.getArmees().stream().noneMatch(element -> element == armee)
                || civilisation.getTypesUnites().stream().noneMatch(element -> element == type)
                || civilisation.getCapitale() == null
                || !civilisation.getCapitale().getArmees().contains(armee)
                || (type.getTypeUniteRequis() != null && armee.getUnites().stream()
                .noneMatch(unite -> type.getTypeUniteRequis().equals(unite.getType().getNom())))) {
            LOGGER.info("Affectation impossible dans cette armée.");
            return;
        }
        civilisation.getReserve()
                .getUnites()
                .stream()
                .filter(unite -> unite.getType() == type)
                .findFirst()
                .ifPresentOrElse(unite -> {
                    try {
                        int force = armee.getUnites().stream().mapToInt(element -> element.getType().getForce()).sum()
                                + unite.getType().getForce();
                        List<Des> nouveauxDes = new ArrayList<>();
                        while (force >= (armee.getDesDegats().size() + nouveauxDes.size() + 1) * 10) {
                            nouveauxDes.add(jabm.creerDesDegats());
                        }
                        civilisation.getReserve().getUnites().remove(unite);
                        armee.getUnites().add(unite);
                        armee.getDesDegats().addAll(nouveauxDes);
                        debiter(cout);
                    } catch (JaoExecutionException | JaoParseException e) {
                        LOGGER.error("Impossible d'ajouter un dés de dégâts", e);
                    }
                }, () -> LOGGER.info("Aucune unité de type {} n'est disponible dans la réserve.", type.getNom()));
    }

    public void amorcer(Civilisation civilisation) {
        Objects.requireNonNull(civilisation);
        selection = null;
        changementsSelectionCivilisation.forEach(changement -> changement.traiter(civilisation));
    }

    public <T extends Type> void amorcer(Tangible<T> objet) {
        Objects.requireNonNull(objet);
        if (Objects.equals(selection, objet)) {
            selection = null;
            changementsDeselection.forEach(changement -> changement.traiter(objet));
        } else {
            selection = objet;
            changementsSelection.forEach(changement -> changement.traiter(objet));
        }
    }

    public void deselectionner() {
        Tangible<? extends Type> ancienneSelection = selection;
        selection = null;
        changementsDeselection.forEach(changement -> changement.traiter(ancienneSelection));
    }

    public void deplacer(Integer ligne, Integer colonne) {
        if (selection != null) {
            partieEnCours.getMonde().verifierCoordonnees(ligne, colonne);
            switch (selection.getType()) {
                case TypeArmee _ -> deplacerArmee((Armee) selection, ligne, colonne);
                case TypeTransport _ -> deplacerTransport((Transport) selection, ligne, colonne);
                default ->
                        throw new IllegalStateException(MessageFormat.format("Le type {0} ne peut pas se déplacer", selection.getType()));
            }
        }
    }

    private <T extends Type> Optional<Region> emplacement(Tangible<T> tangible) {
        return partieEnCours.getMonde()
                .fluxRegions()
                .filter(region -> switch (tangible.getType()) {
                    case TypeArmee _ -> region.getArmees().contains(tangible);
                    case TypeTransport _ -> region.getTransports().contains(tangible);
                    default ->
                            throw new IllegalStateException(MessageFormat.format("Le type {0} ne peut pas se déplacer", tangible.getType()));
                })
                .findFirst();
    }

    private void deplacerArmee(Armee armee, Integer ligne, Integer colonne) {
        if (!autoriser(armee.getOrigine(), CoutAction.DEPLACEMENT)) {
            return;
        }
        if (armee.getUnites().isEmpty()) {
            LOGGER.info("Une armée vide ne peut pas se déplacer.");
            return;
        }
        emplacement(armee).ifPresentOrElse(source -> {
            Region cible = region(ligne, colonne);
            if (armee.getUnites().stream().allMatch(unite -> unite.getType().getPraticables().stream()
                    .anyMatch(typeRegion -> cible.getTypes().contains(typeRegion))) && distance(source, ligne, colonne) == 1) {
                source.getArmees().remove(armee);
                cible.getArmees().add(armee);
                debiter(CoutAction.DEPLACEMENT);
                changementsDeplacement.forEach(changement -> changement.traiter(selection, cible));
            } else {
                LOGGER.info("Déplacement impossible : destination non adjacente ou impraticable.");
            }
        }, () -> LOGGER.info("Déplacement impossible : armée absente de la carte."));
    }

    private void deplacerTransport(Transport transport, Integer ligne, Integer colonne) {
        if (!autoriser(transport.getOrigine(), CoutAction.DEPLACEMENT)) {
            return;
        }
        emplacement(transport).ifPresentOrElse(source -> {
            Region cible = region(ligne, colonne);
            if (transport.getType().getPraticables().stream()
                    .anyMatch(typeRegion -> cible.getTypes().contains(typeRegion)) && distance(source, ligne, colonne) == 1) {
                source.getTransports().remove(transport);
                cible.getTransports().add(transport);
                debiter(CoutAction.DEPLACEMENT);
                changementsDeplacement.forEach(changement -> changement.traiter(selection, cible));
            } else {
                LOGGER.info("Déplacement impossible : destination non adjacente ou impraticable.");
            }
        }, () -> LOGGER.info("Déplacement impossible : transport absent de la carte."));
    }

    private int distance(Region region, Integer ligne, Integer colonne) {
        return Math.abs(region.ligne() - ligne) + Math.abs(region.colonne() - colonne);
    }

    public <T extends Type> void attaquer(Tangible<T> cible) {
        Objects.requireNonNull(cible);
        LOGGER.info("L'attaque d'une armée ou d'un transport n'est pas encore implémentée.");
    }

    public void embarquer(Transport transport) {
        Objects.requireNonNull(transport);
        if (selection != null && selection.getType() instanceof TypeArmee) {
            Armee armee = (Armee) selection;
            if (!autoriser(armee.getOrigine(), CoutAction.EMBARQUEMENT)) {
                return;
            }
            if (!armee.getUnites().isEmpty() && armee.getOrigine().getTransports().contains(transport)) {
                partieEnCours.getMonde()
                        .fluxRegions()
                        .filter(region -> region.getTransports().contains(transport) && region.getArmees().contains(armee))
                        .findFirst()
                        .ifPresentOrElse(region -> {
                            region.getArmees().remove(armee);
                            transport.getArmees().add(armee);
                            debiter(CoutAction.EMBARQUEMENT);
                            changementsEmbarquement.forEach(changement -> changement.traiter(armee, transport, region));
                        }, () -> LOGGER.info("Embarquement impossible : l'armée et le transport ne sont pas sur la même case."));
            } else {
                LOGGER.info("Embarquement impossible : armée vide ou transport d'une autre civilisation.");
            }
        } else {
            LOGGER.info("Embarquement impossible : aucune armée sélectionnée.");
        }
    }

    public void debarquer(Armee armee) {
        Objects.requireNonNull(armee);
        if (!autoriser(armee.getOrigine(), CoutAction.DEBARQUEMENT)) {
            return;
        }
        armee.getOrigine()
                .getTransports()
                .stream()
                .filter(transport -> transport.getArmees().contains(armee))
                .findFirst()
                .ifPresentOrElse(transport -> emplacement(transport).ifPresentOrElse(cible -> {
                    if (armee.getUnites().stream().allMatch(unite -> unite.getType().getPraticables().stream()
                            .anyMatch(typeRegion -> cible.getTypes().contains(typeRegion)))) {
                        transport.getArmees().remove(armee);
                        cible.getArmees().add(armee);
                        debiter(CoutAction.DEBARQUEMENT);
                        changementsDebarquement.forEach(changement -> changement.traiter(armee, transport, cible));
                    } else {
                        LOGGER.info("Débarquement impossible : la case est impraticable.");
                    }
                        }, () -> LOGGER.info("Débarquement impossible : transport absent de la carte.")),
                        () -> LOGGER.info("Débarquement impossible : armée non embarquée."));
    }

    public void attaquer(Civilisation civilisation) {
        Objects.requireNonNull(civilisation);
        LOGGER.info("L'attaque d'une civilisation n'est pas encore implémentée.");
    }

    public void sauvegarder() {
        partieEnCours.sauvegarder();
    }

    public void souscription(ChangementPartie changement) {
        changementsParties.add(changement);
    }

    public void souscription(ChangementSelectionCivilisation changement) {
        changementsSelectionCivilisation.add(changement);
    }

    public void souscription(ChangementDesCivilisation changement) {
        changementsDesCivilisation.add(changement);
    }

    public void souscription(ChangementDesActions changement) {
        changementsDesActions.add(changement);
    }

    public void souscription(ChangementPointsAction changement) {
        changementsPointsAction.add(changement);
    }

    public void souscription(ChangementDeploiement changement) {
        changementsDeploiement.add(changement);
    }

    public void souscription(ChangementDeplacement changement) {
        changementsDeplacement.add(changement);
    }

    public void souscription(ChangementSelection changement) {
        changementsSelection.add(changement);
    }

    public void souscription(ChangementAttaque changement) {
        changementsAttaque.add(changement);
    }

    public void souscription(ChangementDeselection changement) {
        changementsDeselection.add(changement);
    }

    public void souscription(ChangementEmbarquement changement) {
        changementsEmbarquement.add(changement);
    }

    public void souscription(ChangementDebarquement changement) {
        changementsDebarquement.add(changement);
    }

    public void souscription(ChangementAttaqueCivilisation changement) {
        changementsAttaqueCivilisation.add(changement);
    }

    public Region region(Integer ligne, Integer colonne) {
        return partieEnCours.getMonde().getRegion(ligne, colonne);
    }

    public List<Region> regionsOccuper() {
        return partieEnCours.getMonde()
                .fluxRegions()
                .filter(region -> !region.getArmees().isEmpty() || !region.getTransports().isEmpty())
                .toList();
    }
}
