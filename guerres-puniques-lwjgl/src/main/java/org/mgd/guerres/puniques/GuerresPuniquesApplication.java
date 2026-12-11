package org.mgd.guerres.puniques;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.mgd.guerres.puniques.coeur.objet.*;
import org.mgd.guerres.puniques.jeu.Jeu;
import org.mgd.guerres.puniques.jeu.exception.JeuException;
import org.mgd.guerres.puniques.jeu.souscription.*;
import org.mgd.lwjgl.Application;
import org.mgd.lwjgl.EtatVisuel;
import org.mgd.lwjgl.Fenetre;
import org.mgd.lwjgl.Programme;
import org.mgd.lwjgl.affichage.element.Quadrillage;
import org.mgd.lwjgl.affichage.element.Quadrillage.CoordonneeCase;
import org.mgd.lwjgl.affichage.element.forme.Maillage;
import org.mgd.lwjgl.affichage.tetehaute.*;
import org.mgd.lwjgl.affichage.tetehaute.Disposition.Alignement;
import org.mgd.lwjgl.affichage.tetehaute.Disposition.Dimensionnement;
import org.mgd.lwjgl.affichage.tetehaute.Disposition.Justification;
import org.mgd.lwjgl.affichage.tetehaute.Disposition.Orientation;
import org.mgd.lwjgl.affichage.tetehaute.Informations;
import org.mgd.lwjgl.affichage.tetehaute.composant.*;
import org.mgd.lwjgl.affichage.tetehaute.nvg.NVGPolice;
import org.mgd.lwjgl.commun.Identifiable;
import org.mgd.lwjgl.exception.LwjglException;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.MessageFormat;
import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.mgd.lwjgl.affichage.tetehaute.AffichageTeteHaute.*;

public class GuerresPuniquesApplication extends Application {
    private static final Logger LOGGER = LogManager.getLogger(GuerresPuniquesApplication.class);

    private static final String APPLICATION_CONFIGURATION = "application.configuration";
    private static final String APPLICATION_RACINE = "application.racine";
    private static final String APPLICATION_OMBRAGES = "application.ombrages";
    private static final String APPLICATION_TAILLE_QUADRILLAGE = "application.jeu.quadrillage.taille";
    private static final String APPLICATION_TAILLE_JETONS = "application.jeu.jetons.taille";
    private static final String APPLICATION_POLICE = "application.police";
    private static final String IMAGE_LANCER_DEX = "Lancer les dés";
    private static final String IMAGE_FINIR_LE_TOUR = "Finir le tour";
    private static final String IMAGE_CIVILISATION_PREFIX = "Civilisation";
    private static final String IMAGE_DEPLOIEMENT_ARMEE_PREFIX = "Déploiement d'une armée";
    private static final String IMAGE_DEBARQUEMENT_ARMEE_PREFIX = "Débarquement d'une armée";
    private static final String IMAGE_DEPLOIEMENT_TRANSPORT_PREFIX = "Déploiement d'un transport";
    private static final String POLICE_DEFAUT = "défaut";
    private static final float PROFONDEUR = -21.5f;
    private static final float BOUTON_TAILLE_POLICE = 48f;

    private final Jeu jeu;
    private final DescriptionsActions descriptionsActions;
    private final Path fichierRegles;
    private final Path fichierPolice;
    private final Path dossierTextures;
    private final int[] tailleQuadrillage;
    private final int[] tailleJetons;
    private final Identificateur<Void, Action<Void>> actionsLancerDes;
    private final Identificateur<UUID, Action<UUID>> actionsPartiesCharger;
    private final Identificateur<Civilisation, Action<Civilisation>> actionsCivilisations;
    private final Identificateur<Armee, Action<CivilisationArmee>> actionsArmees;
    private final BiIdentificateur<Armee, TypeUnite, Action<CivilisationArmeeTypeUnite>> actionsArmeesAjouterUnite;
    private final Identificateur<TypeArmee, Action<CivilisationTypeArmee>> actionsArmeesDeployer;
    private final Identificateur<Armee, Action<Armee>> actionsArmeesAttaquer;
    private final Identificateur<Armee, Action<Armee>> actionsArmeesDebarquer;
    private final Identificateur<Transport, Action<CivilisationTransport>> actionsTransports;
    private final Identificateur<TypeTransport, Action<CivilisationTypeTransport>> actionsTransportDeployer;
    private final Identificateur<Transport, Action<Transport>> actionsTransportsAttaquer;
    private final Identificateur<Transport, Action<Transport>> actionsTransportsEmbarquer;
    private final Identificateur<Armee, Maillage> jetonsArmees;
    private final Identificateur<Transport, Maillage> jetonsTransports;
    private final Identificateur<CoordonneeCase, Maillage> cases;
    private final Map<Civilisation, Barre<String>> barresCivilisations;
    private final Map<Armee, List<ActionTextuelle<?>>> commandesArmees;
    private final Map<Transport, List<ActionTextuelle<?>>> commandesTransports;
    private final Map<Maillage, Integer> numerosJetons = new HashMap<>();
    private ListeJetonsCase navigationJetons;
    private Action<Void> lancerDes;
    private Action<Void> nouvellePartie;
    private Action<Void> sauvegarder;
    private Action<Void> quitter;
    private Quadrillage quadrillage;
    private Menu menu;
    private Barre<UUID> barreGenerale;
    private Informations informationsDesCivilisation;
    private Informations informationPointsAction;
    private Partie partie;
    private NVGPolice policeDefaut;

    protected GuerresPuniquesApplication() throws LwjglException, IOException {
        super("Guerres puniques", 960, 16, 9);
        LOGGER.info("Récupération du chemin du fichier de configuration.");
        Path configuration = Paths.get(System.getProperty(APPLICATION_CONFIGURATION, "./"));
        Path fichier = Files.isRegularFile(configuration) ? configuration : configuration.resolve("configuration.properties");
        LOGGER.info("Lecture du fichier de configuration : {}.", fichier.toAbsolutePath());
        try (BufferedReader lecteur = Files.newBufferedReader(fichier, StandardCharsets.UTF_8)) {
            Properties proprietes = new Properties();
            proprietes.load(lecteur);

            LOGGER.info("Création du moteur de jeu.");
            this.jeu = new Jeu(proprietes);

            LOGGER.info("Récupération du chemin du dossier racine.");
            Path dossierRacine = Path.of(proprietes.getProperty(APPLICATION_RACINE));

            LOGGER.info("Chargement du fichier de règles.");
            this.fichierRegles = dossierRacine.resolve("regles.md");

            LOGGER.info("Chargement des polices.");
            String cheminPolice = proprietes.getProperty(APPLICATION_POLICE);
            if (cheminPolice == null || cheminPolice.isBlank()) {
                throw new IllegalArgumentException(MessageFormat.format("La propriété {0} doit désigner un fichier de police.", APPLICATION_POLICE));
            }
            this.fichierPolice = dossierRacine.resolve(cheminPolice);
            if (!Files.isRegularFile(fichierPolice) || !Files.isReadable(fichierPolice)) {
                throw new IllegalArgumentException(MessageFormat.format("Le fichier de police {0} est absent ou illisible.", fichierPolice));
            }

            LOGGER.info("Chargement des descriptions des actions.");
            this.descriptionsActions = new DescriptionsActions(dossierRacine.resolve("descriptions-actions.properties"));

            LOGGER.info("Configuration interne de l'application.");
            configurer(dossierRacine);

            LOGGER.info("Chargement des programmes d'ombrages de l'application.");
            for (String ombrage : proprietes.getProperty(APPLICATION_OMBRAGES).split(",")) {
                String[] description = ombrage.split("#");
                String[] selecteur = description[0].split(":");
                Programme.nouveau(selecteur[0], selecteur[1], dossierRacine, description[1].split(":"));
            }

            LOGGER.info("Autre configuration de l'application.");
            this.dossierTextures = dossierRacine.resolve("textures");
            this.tailleQuadrillage = Arrays.stream(proprietes.getProperty(APPLICATION_TAILLE_QUADRILLAGE).split(";")).mapToInt(Integer::parseInt).toArray();
            this.tailleJetons = Arrays.stream(proprietes.getProperty(APPLICATION_TAILLE_JETONS).split(";")).mapToInt(Integer::parseInt).toArray();
            this.actionsLancerDes = new Identificateur<>();
            this.actionsPartiesCharger = new Identificateur<>();
            this.actionsCivilisations = new Identificateur<>();
            this.actionsArmees = new Identificateur<>();
            this.actionsArmeesAjouterUnite = new BiIdentificateur<>();
            this.actionsArmeesDeployer = new Identificateur<>();
            this.actionsArmeesAttaquer = new Identificateur<>();
            this.actionsArmeesDebarquer = new Identificateur<>();
            this.actionsTransports = new Identificateur<>();
            this.actionsTransportDeployer = new Identificateur<>();
            this.actionsTransportsAttaquer = new Identificateur<>();
            this.actionsTransportsEmbarquer = new Identificateur<>();
            this.jetonsArmees = new Identificateur<>();
            this.jetonsTransports = new Identificateur<>();
            this.cases = new Identificateur<>();
            this.barresCivilisations = new HashMap<>();
            this.commandesArmees = new HashMap<>();
            this.commandesTransports = new HashMap<>();
        } catch (Exception e) {
            throw new LwjglException(e);
        }
    }

    static void main() {
        try {
            new GuerresPuniquesApplication().demarrer();
        } catch (Exception e) {
            LOGGER.error(e);
        }
    }

    private static Entite creerValeurDes(Fenetre parent, AffichageTeteHaute affichage, NVGPolice police, Supplier<String> texte) {
        return new ActionTextuelle<>(parent, affichage, 48f, police, BLANC, texte);
    }

    @Override
    protected void peupler() throws LwjglException {
        fenetre.creerContexteNvg();
        creerPolice(fenetre.contexteNvg(), POLICE_DEFAUT, fichierPolice);
        policeDefaut = obtenirPolice(fenetre.contexteNvg(), POLICE_DEFAUT);
        creerImage(fenetre.contexteNvg(), IMAGE_LANCER_DEX, dossierTextures.resolve("generales", "des.png"));
        creerImage(fenetre.contexteNvg(), IMAGE_FINIR_LE_TOUR, dossierTextures.resolve("generales", "fin_de_tour.png"));

        try {
            construireMenu();
            construireJeu();
            menu.apparaitre();
        } catch (Exception e) {
            throw new LwjglException(e);
        }
    }

    private void ajouterActions(Armee armee, boolean visible) throws LwjglException {
        Civilisation civilisation = armee.getOrigine();
        Barre<String> barreCivilisation = barresCivilisations.get(civilisation);

        Action<CivilisationArmee> actionArmee = new ActionImagee<>(fenetre,
                barreCivilisation,
                new CivilisationArmee(civilisation, armee),
                50,
                50,
                obtenirImage(fenetre.contexteNvg(), identifiantImageType(civilisation, Jeu.NOM_GROUPE_TYPES_ARMEES, armee.getType())));
        actionsArmees.ajouter(armee, actionArmee);
        barreCivilisation.ajouter(civilisation.getNom(), actionArmee);
        barreCivilisation.informer(actionArmee, policeDefaut, () -> armee.getType().getLibelle(), visible);
        barreCivilisation.informer(actionArmee, policeDefaut, () -> descriptionsActions.force(armee), false);

        Action<Civilisation> actionCivilisation = actionsCivilisations.identifiable(civilisation);
        for (TypeUnite type : civilisation.getTypesUnites()) {
            Action<CivilisationArmeeTypeUnite> actionArmeeAjouterUnite = new ActionImagee<>(fenetre,
                    barreCivilisation,
                    new CivilisationArmeeTypeUnite(civilisation, armee, type),
                    100,
                    100,
                    obtenirImage(fenetre.contexteNvg(), identifiantImageType(civilisation, Jeu.NOM_GROUPE_TYPES_UNITES, type)));
            actionsArmeesAjouterUnite.ajouter(armee, type, actionArmeeAjouterUnite);
            barreGenerale.ajouter(actionArmee.uuid(), actionArmeeAjouterUnite);
            barreGenerale.informer(actionArmeeAjouterUnite, policeDefaut, () -> descriptionsActions.ajouterUnite(type), visible);
            barreGenerale.informer(actionArmeeAjouterUnite, policeDefaut, () -> descriptionsActions.constitution(type), false);
            barreGenerale.informer(actionArmeeAjouterUnite, policeDefaut, () -> descriptionsActions.force(type), false);

            barreCivilisation.informer(actionArmee, policeDefaut, () -> descriptionsActions.unites(armee, type), false);

            actionArmee.lier(actionArmeeAjouterUnite);
            actionCivilisation.lier(actionArmeeAjouterUnite);
        }

        Action<Armee> actionArmeeDebarquer = new ActionImagee<>(fenetre,
                barreCivilisation,
                armee,
                100,
                100,
                obtenirImage(fenetre.contexteNvg(), identifiantImageDebarquementArmee(civilisation)));
        actionsArmeesDebarquer.ajouter(armee, actionArmeeDebarquer);
        barreGenerale.ajouter(actionArmee.uuid(), actionArmeeDebarquer);

        if (visible) {
            actionArmee.apparaitre();
        }
    }

    private void ajouterMenuContextuel(Armee armee) {
        ActionTextuelle<Armee> actionAttaqueArmee = new ActionTextuelle<>(fenetre, navigationJetons, armee, 24f, policeDefaut, BLANC, descriptionsActions::attaquer);
        actionsArmeesAttaquer.ajouter(armee, actionAttaqueArmee);
        commandesArmees.put(armee, List.of(actionAttaqueArmee));
    }

    private void ajouterActions(Transport transport, boolean visible) throws LwjglException {
        Civilisation civilisation = transport.getOrigine();
        Barre<String> barreCivilisation = barresCivilisations.get(civilisation);

        Action<CivilisationTransport> actionTransport = new ActionImagee<>(fenetre,
                barreCivilisation,
                new CivilisationTransport(civilisation, transport),
                50,
                50,
                obtenirImage(fenetre.contexteNvg(), identifiantImageType(civilisation, Jeu.NOM_GROUPE_TYPES_TRANSPORTS, transport.getType())));
        actionsTransports.ajouter(transport, actionTransport);
        barreCivilisation.ajouter(civilisation.getNom(), actionTransport);
        barreCivilisation.informer(actionTransport, policeDefaut, () -> transport.getType().getNom(), visible);
        barreCivilisation.informer(actionTransport, policeDefaut, () -> descriptionsActions.armeesEmbarquees(transport), false);

        if (visible) {
            actionTransport.apparaitre();
        }
    }

    private void ajouterMenuContextuel(Transport transport) {
        ActionTextuelle<Transport> actionTransportAttaquer = new ActionTextuelle<>(fenetre, navigationJetons, transport, 24f, policeDefaut, BLANC, descriptionsActions::attaquer);
        ActionTextuelle<Transport> actionTransportEmbarquer = new ActionTextuelle<>(fenetre, navigationJetons, transport, 24f, policeDefaut, BLANC, descriptionsActions::embarquer);
        actionsTransportsAttaquer.ajouter(transport, actionTransportAttaquer);
        actionsTransportsEmbarquer.ajouter(transport, actionTransportEmbarquer);
        commandesTransports.put(transport, List.of(actionTransportAttaquer, actionTransportEmbarquer));
    }

    private Entite actionSauvegarde(UUID uuidFichier, String nom, NVGPolice police) {
        Action<UUID> action = new ActionTextuelle<>(fenetre, menu, uuidFichier, 48f, police, BLANC, () -> nom);
        actionsPartiesCharger.ajouter(uuidFichier, action);
        return action;
    }

    private void construireMenu() throws LwjglException, JeuException {
        menu = new Menu(fenetre);

        Action<Void> titre = new ActionTextuelle<>(fenetre, menu, 64f, policeDefaut, BLANC, () -> "Guerres puniques");
        Action<Void> charger = new ActionTextuelle<>(fenetre, menu, BOUTON_TAILLE_POLICE, policeDefaut, BLANC, () -> "Charger la partie");
        nouvellePartie = new ActionTextuelle<>(fenetre, menu, BOUTON_TAILLE_POLICE, policeDefaut, BLANC, () -> "Nouvelle partie");
        sauvegarder = new ActionTextuelle<>(fenetre, menu, BOUTON_TAILLE_POLICE, policeDefaut, BLANC, () -> "Sauvegarder la partie");
        Action<Void> regles = new ActionTextuelle<>(fenetre, menu, BOUTON_TAILLE_POLICE, policeDefaut, BLANC, () -> "Règles");
        quitter = new ActionTextuelle<>(fenetre, menu, BOUTON_TAILLE_POLICE, policeDefaut, BLANC, () -> "Quitter");
        menu.ajouterAccueil(Collections.singleton(titre), Arrays.asList(nouvellePartie, charger, sauvegarder, regles, quitter));

        PageRegles pageRegles = new PageRegles(fenetre, menu, policeDefaut, fichierRegles);
        menu.ajouterPage(regles, List.of(pageRegles), pageRegles.commandes(), pageRegles.retour());
        fenetre.souscrire(regles, _ -> pageRegles.ouvrir());

        menu.ajouterPage(charger,
                jeu.registre()
                        .getInformations()
                        .entrySet()
                        .stream()
                        .map(element -> actionSauvegarde(element.getKey(), element.getValue().getNom(), policeDefaut))
                        .toList(),
                policeDefaut);
    }

    private void construireJeu() {
        jeu.souscription((ChangementPartie) nouvelle -> {
            try {
                partie = nouvelle;
                fenetre.nettoyerAffichages();
                fenetre.nettoyerEnfants();
                construireInterfaceTeteHaute();
                construirePlateauJeu();
                barreGenerale.apparaitre();
                barreGenerale.afficher(fenetre.uuid());
                barresCivilisations.forEach((civilisation, barre) -> {
                    barre.apparaitre();
                    barre.afficher(civilisation.getNom());
                });
                informationsDesCivilisation.apparaitre();
                informationPointsAction.apparaitre();
                quadrillage.apparaitre();
                menu.premierePage();
                menu.disparaitre();
            } catch (LwjglException e) {
                LOGGER.error("Impossible de construire le jeu", e);
            }
        });
        jeu.souscription((ChangementSelectionCivilisation) civilisation -> {
            Action<Civilisation> action = actionsCivilisations.identifiable(civilisation);
            barreGenerale.desactiverEntites();
            barreGenerale.afficher(action.uuid());
            barresCivilisations.values().forEach(Barre::desactiverEntites);
            quadrillage.desactiverJetons();
        });
        jeu.souscription((ChangementDesCivilisation) _ -> informationsDesCivilisation.afficher());
        jeu.souscription((ChangementPointsAction) _ -> informationPointsAction.afficher());
        jeu.souscription((ChangementDeploiement) this::deployer);
        jeu.souscription((ChangementDeplacement) this::deplacer);
        jeu.souscription((ChangementSelection) this::selectionner);
        jeu.souscription((ChangementDeselection) this::deselectionner);
        jeu.souscription((ChangementAttaque) this::attaquer);
        jeu.souscription((ChangementEmbarquement) (Armee armee, Transport transport, Region region) -> embarquer(armee, transport, region, true, true));
        jeu.souscription((ChangementDebarquement) (Armee armee, Transport transport, Region region) -> debarquer(transport, armee, region, true));
        jeu.souscription((ChangementAttaqueCivilisation) this::attaquer);

        fenetre.souscrire(_ -> jeu.deselectionner());
        fenetre.souscrire(nouvellePartie, _ -> jeu.nouvellePartie(tailleQuadrillage));
        fenetre.souscrire(sauvegarder, _ -> jeu.sauvegarder());
        fenetre.souscrire(quitter, _ -> fenetre.fermer());
        fenetre.souscrire("Chargements", actionsPartiesCharger.identifiables, action -> jeu.demarrerPartie(action.objet()));
        fenetre.souscrire("Lancer dés", actionsLancerDes.identifiables, _ -> jeu.lancerDes());
        fenetre.souscrire("Civilisations", actionsCivilisations.identifiables,
                action -> jeu.amorcer(action.objet()),
                action -> jeu.attaquer(action.objet()));
        fenetre.souscrire("Armées", actionsArmees.identifiables, action -> jeu.amorcer(action.objet().armee));
        fenetre.souscrire("Ajouts d'unités", actionsArmeesAjouterUnite.identifiables, action -> {
            CivilisationArmeeTypeUnite objet = action.objet();
            jeu.rattacher(objet.civilisation, objet.armee, objet.typeUnite);
        });
        fenetre.souscrire("Déploiements de armée", actionsArmeesDeployer.identifiables, action -> {
            CivilisationTypeArmee objet = action.objet();
            jeu.deployer(objet.civilisation, objet.type);
        });
        fenetre.souscrire("Déploiements de transport", actionsTransportDeployer.identifiables, action -> {
            CivilisationTypeTransport objet = action.objet();
            jeu.deployer(objet.civilisation, objet.type);
        });
        fenetre.souscrire("Attaques d'armée", actionsArmeesAttaquer.identifiables, action -> jeu.attaquer(action.objet()));
        fenetre.souscrire("Débarquements d'armée", actionsArmeesDebarquer.identifiables, action -> jeu.debarquer(action.objet()));
        fenetre.souscrire("Jetons armées", jetonsArmees.identifiables,
                forme -> jeu.amorcer(jetonsArmees.objet(forme)));
        fenetre.souscrire("Transports", actionsTransports.identifiables, action -> jeu.amorcer(action.objet().transport));
        fenetre.souscrire("Attaques de transport", actionsTransportsAttaquer.identifiables, action -> jeu.attaquer(action.objet()));
        fenetre.souscrire("Embarquer dans un transport", actionsTransportsEmbarquer.identifiables, action -> jeu.embarquer(action.objet()));
        fenetre.souscrire("Jetons transports", jetonsTransports.identifiables,
                forme -> jeu.amorcer(jetonsTransports.objet(forme)));
        fenetre.souscrire("Cases", cases.identifiables, forme -> {
            CoordonneeCase index = cases.objet(forme);
            jeu.deplacer(index.ligne(), index.colonne());
        });
    }

    private <T extends Type> Maillage obtenirJeton(Tangible<T> objet) {
        return switch (objet.getType()) {
            case TypeArmee _ -> jetonsArmees.identifiable((Armee) objet);
            case TypeTransport _ -> jetonsTransports.identifiable((Transport) objet);
            default ->
                    throw new IllegalStateException(MessageFormat.format("Le jeton du type {0} ne peut pas être obtenu", objet.getType()));
        };
    }

    @SuppressWarnings("unchecked")
    private <T extends Type, U> Action<U> obtenirIdentifiable(@NotNull Tangible<T> objet) {
        return (Action<U>) switch (objet.getType()) {
            case TypeArmee _ -> actionsArmees.identifiable((Armee) objet);
            case TypeTransport _ -> actionsTransports.identifiable((Transport) objet);
            default ->
                    throw new IllegalStateException(MessageFormat.format("L''action du type {0} ne peut pas être obtenue", objet.getType()));
        };
    }

    private <T extends Type> void placer(Tangible<T> objet, Region region, boolean visible) throws LwjglException {
        Maillage jeton = quadrillage.ajouterJeton(region.ligne(), region.colonne(), objet.getType().ligne(), objet.getType().colonne());
        numerosJetons.put(jeton, numerosJetons.size() + 1);
        switch (objet.getType()) {
            case TypeArmee _ -> {
                Armee armee = (Armee) objet;
                ajouterActions(armee, visible);
                ajouterMenuContextuel(armee);
                actionsArmees.identifiable(armee).lier(jeton);
                jetonsArmees.ajouter(armee, jeton);
            }
            case TypeTransport _ -> {
                Transport transport = (Transport) objet;
                ajouterActions(transport, visible);
                ajouterMenuContextuel(transport);
                actionsTransports.identifiable(transport).lier(jeton);
                jetonsTransports.ajouter(transport, jeton);

                for (Armee armee : transport.getArmees()) {
                    placer(armee, region, visible);
                    embarquer(armee, transport, region, false, false);
                }
            }
            default -> {
                // Rien à faire
            }
        }
        quadrillage.placerJetons(region.ligne(), region.colonne());
    }

    private void embarquer(Armee armee, Transport transport, Region region, boolean placer, boolean focaliser) {
        jetonsArmees.identifiable(armee).disparaitre();
        if (placer) {
            quadrillage.placerJetons(region.ligne(), region.colonne());
        }

        Action<CivilisationArmee> actionArmee = actionsArmees.identifiable(armee);
        Action<CivilisationTransport> actionTransport = actionsTransports.identifiable(transport);
        Barre<String> barreCivilisation = barresCivilisations.get(armee.getOrigine());
        barreCivilisation.hierarchiser(armee.getOrigine().getNom(), actionTransport, actionArmee);
        barreCivilisation.placer();

        if (focaliser) {
            jeu.amorcer(transport);
        }
    }

    private void debarquer(Transport transport, Armee armee, Region region, boolean placer) {
        jetonsArmees.identifiable(armee).apparaitre();
        if (placer) {
            quadrillage.placerJetons(region.ligne(), region.colonne());
        }

        Action<CivilisationArmee> actionArmee = actionsArmees.identifiable(armee);
        Action<CivilisationTransport> actionTransport = actionsTransports.identifiable(transport);
        Barre<String> barreCivilisation = barresCivilisations.get(armee.getOrigine());
        barreCivilisation.dehierarchiser(armee.getOrigine().getNom(), actionTransport, actionArmee);
        barreCivilisation.placer();
    }

    private <T extends Type> void deployer(Civilisation civilisation, Tangible<T> objet, Region region) {
        try {
            placer(objet, region, true);
            barresCivilisations.get(civilisation).placer();
            jeu.amorcer(objet);
        } catch (LwjglException e) {
            LOGGER.error("Impossible de déployer une armée", e);
        }
    }

    private <T extends Type> void deplacer(Tangible<T> objet, Region region) {
        quadrillage.deplacer(obtenirJeton(objet), region.ligne(), region.colonne());
        if (objet.getType() instanceof TypeTransport) {
            Transport transport = (Transport) objet;
            for (Armee armee : transport.getArmees()) {
                quadrillage.deplacer(jetonsArmees.identifiable(armee), region.ligne(), region.colonne());
            }
        }
    }

    private <T extends Type> void selectionner(Tangible<T> objet) {
        barresCivilisations.values().forEach(Barre::desactiverEntites);
        barreGenerale.desactiverEntites();
        quadrillage.desactiverJetons();
        if (objet != null) {
            Action<?> action = obtenirIdentifiable(objet);
            action.activer();

            barreGenerale.afficher(action.uuid());

            Maillage maillage = obtenirJeton(objet);
            if (maillage != null) {
                quadrillage.mettreEnAvant(maillage);
                maillage.activer();
            }
        }
    }

    private <T extends Type> void deselectionner(Tangible<T> objet) {
        barresCivilisations.values().forEach(Barre::desactiverEntites);
        if (barreGenerale != null) {
            barreGenerale.desactiverEntites();
            barreGenerale.afficher(fenetre.uuid());
        }
        if (quadrillage != null) {
            quadrillage.desactiverJetons();
        }
    }

    private <T extends Type, U extends Type> void attaquer(Tangible<T> attaquant, Tangible<U> defenseur) {
        System.out.println(MessageFormat.format("{0} attaque {1}", attaquant, defenseur));
    }

    private <T extends Type> void attaquer(Tangible<T> armee, Civilisation civilisation) {
        System.out.println(MessageFormat.format("{0} attaque {1}", armee, civilisation));
    }

    private void construireInterfaceTeteHaute() throws LwjglException {
        int ordre = 0;
        for (Civilisation civilisation : partie.getCivilisations()) {
            construireImages(civilisation);
            construireBarreActions(civilisation, ordre++);
        }
        construireBarreActions();
        configurerBarresActions();
        construireDesCivilisation();
        construirePointsAction();
    }

    private void construireImages(Civilisation civilisation) {
        creerImage(fenetre.contexteNvg(), identifiantImageCite(civilisation), cheminImageCite(civilisation));
        civilisation.getTypesUnites().forEach(type -> creerImage(fenetre.contexteNvg(), identifiantImageType(civilisation, Jeu.NOM_GROUPE_TYPES_UNITES, type), cheminImageType(civilisation, Jeu.NOM_GROUPE_TYPES_UNITES, type)));
        civilisation.getTypeArmees().forEach(type -> creerImage(fenetre.contexteNvg(), identifiantImageType(civilisation, Jeu.NOM_GROUPE_TYPES_ARMEES, type), cheminImageType(civilisation, Jeu.NOM_GROUPE_TYPES_ARMEES, type)));
        civilisation.getTypesTransports().forEach(type -> creerImage(fenetre.contexteNvg(), identifiantImageType(civilisation, Jeu.NOM_GROUPE_TYPES_TRANSPORTS, type), cheminImageType(civilisation, Jeu.NOM_GROUPE_TYPES_TRANSPORTS, type)));
        creerImage(fenetre.contexteNvg(), identifiantImageDeploiementArmee(civilisation), cheminImageDeploiementArmee(civilisation));
        creerImage(fenetre.contexteNvg(), identifiantImageDebarquementArmee(civilisation), cheminImageDebarquementArmee(civilisation));
        creerImage(fenetre.contexteNvg(), identifiantImageDeploiementTransport(civilisation), cheminImageDeploiementTransport(civilisation));
    }

    private void construirePlateauJeu() throws LwjglException {
        Path cheminMonde = dossierTextures.resolve("monde");
        numerosJetons.clear();
        quadrillage = new Quadrillage(fenetre,
                tailleQuadrillage,
                tailleJetons,
                new float[]{-tailleQuadrillage[1] / 2f, -tailleQuadrillage[0] / 2f, PROFONDEUR},
                Map.of(EtatVisuel.PSEUDO_BASE, cheminMonde.resolve("monde.png")),
                true);
        cases.ajouter(quadrillage.casesParIndex());
        navigationJetons = new ListeJetonsCase(fenetre, quadrillage, policeDefaut, this::decrireJeton,
                this::commandesJeton, this::jetonsEmbarques, this::categorieJeton);
        quadrillage.categoriserJetons(this::categorieJeton);

        for (Region region : jeu.regionsOccuper()) {
            for (Armee armee : region.getArmees()) {
                placer(armee, region, false);
            }
            for (Transport transport : region.getTransports()) {
                placer(transport, region, false);
            }
            quadrillage.placerJetons(region.ligne(), region.colonne());
        }
    }

    private String decrireJeton(Maillage jeton) {
        Armee armee = jetonsArmees.objet(jeton);
        if (armee != null) {
            return MessageFormat.format("Armée {0} — {1}, {2} — {3} unités, force {4}",
                    numerosJetons.get(jeton), armee.getOrigine().getNom(), armee.getType().getLibelle(),
                    armee.getUnites().size(), armee.getUnites().stream().mapToLong(unite -> unite.getType().getForce()).sum());
        }
        Transport transport = Objects.requireNonNull(jetonsTransports.objet(jeton), "Le jeton ne correspond à aucun transport.");
        return MessageFormat.format("Transport {0} — {1}, {2} — {3} armées embarquées",
                numerosJetons.get(jeton), transport.getOrigine().getNom(), transport.getType().getLibelle(), transport.getArmees().size());
    }

    private List<ActionTextuelle<?>> commandesJeton(Maillage jeton) {
        Armee armee = jetonsArmees.objet(jeton);
        if (armee != null) {
            return Objects.requireNonNull(commandesArmees.get(armee), "Les actions de l'armée sont introuvables.");
        }
        Transport transport = Objects.requireNonNull(jetonsTransports.objet(jeton), "Le jeton ne correspond à aucun transport.");
        return Objects.requireNonNull(commandesTransports.get(transport), "Les actions du transport sont introuvables.");
    }

    private List<Maillage> jetonsEmbarques(Maillage jeton) {
        Transport transport = jetonsTransports.objet(jeton);
        return transport == null ? List.of() : transport.getArmees().stream().map(jetonsArmees::identifiable).toList();
    }

    private String categorieJeton(Maillage jeton) {
        if (jetonsArmees.objet(jeton) != null) {
            return "A";
        }
        if (jetonsTransports.objet(jeton) != null) {
            return "T";
        }
        return "";
    }

    private void construireBarreActions() throws LwjglException {
        barreGenerale = new Barre<>(fenetre,
                new Disposition(Orientation.HORIZONTAL,
                        Justification.DEBUT,
                        Alignement.DEBUT,
                        Dimensionnement.FIXE,
                        20,
                        0,
                        0,
                        fenetre.largeur() - 240),
                new Options(nouveauBoutonSuivante(), nouveauBoutonPrecedente()),
                120,
                fenetre.hauteur() - 110,
                10);
        lancerDes = new ActionImagee<>(fenetre, barreGenerale, 100, 100, obtenirImage(fenetre.contexteNvg(), IMAGE_LANCER_DEX));
        actionsLancerDes.ajouter(null, lancerDes);
    }

    private Function<AffichageTeteHaute, Entite> nouveauBoutonSuivante() {
        return affichage -> new ActionTextuelle<>(fenetre, affichage, 24f, policeDefaut, BLANC, () -> "Suivant");
    }

    private Function<AffichageTeteHaute, Entite> nouveauBoutonPrecedente() {
        return affichage -> new ActionTextuelle<>(fenetre, affichage, 24f, policeDefaut, BLANC, () -> "Précedent");
    }

    private Function<AffichageTeteHaute, Entite> nouveauBoutonSecondaire() {
        return affichage -> new Fond(fenetre, affichage, 25, 50);
    }

    private void construireBarreActions(Civilisation civilisation, int ordre) throws LwjglException {
        Position position = ordre == 0 ? Position.DROITE : Position.GAUCHE;
        Barre<String> barreCivilisation = new Barre<>(fenetre,
                new Disposition(Orientation.VERTICAL,
                        Justification.DEBUT,
                        Alignement.CENTRAL,
                        Dimensionnement.FIXE,
                        30,
                        0,
                        0,
                        fenetre.hauteur() - 130),
                new Options(nouveauBoutonSuivante(), nouveauBoutonPrecedente(), nouveauBoutonSecondaire(), true, position),
                ordre == 0 ? 10 : fenetre.largeur() - 110,
                10,
                7);
        barresCivilisations.put(civilisation, barreCivilisation);

        Action<Civilisation> actionCivilisation = new ActionImagee<>(fenetre, barreCivilisation, civilisation, 100, 100, obtenirImage(fenetre.contexteNvg(), identifiantImageCite(civilisation)));
        actionsCivilisations.ajouter(civilisation, actionCivilisation);

        civilisation.getTypeArmees().forEach(type -> {
            Action<CivilisationTypeArmee> actionArmeeDeployer = new ActionImagee<>(fenetre,
                    barreCivilisation,
                    new CivilisationTypeArmee(civilisation, type),
                    100,
                    100,
                    obtenirImage(fenetre.contexteNvg(), identifiantImageDeploiementArmee(civilisation)));
            actionsArmeesDeployer.ajouter(type, actionArmeeDeployer);
        });

        civilisation.getTypesTransports().forEach(type -> {
            Action<CivilisationTypeTransport> actionTransportDeployer = new ActionImagee<>(fenetre,
                    barreCivilisation,
                    new CivilisationTypeTransport(civilisation, type),
                    100,
                    100,
                    obtenirImage(fenetre.contexteNvg(), identifiantImageDeploiementTransport(civilisation)));
            actionsTransportDeployer.ajouter(type, actionTransportDeployer);
        });
    }

    private void configurerBarresActions() throws LwjglException {
        barreGenerale.ajouter(fenetre.uuid(), lancerDes);

        barreGenerale.informer(lancerDes, policeDefaut, descriptionsActions::lancerDes, false);
        for (Civilisation civilisation : partie.getCivilisations()) {
            Barre<String> barreCivilisation = barresCivilisations.get(civilisation);
            Action<Civilisation> actionCivilisation = actionsCivilisations.identifiable(civilisation);
            barreCivilisation.ajouter(actionCivilisation);
            barreCivilisation.informer(actionCivilisation, policeDefaut, civilisation::getNom, false);
            barreCivilisation.informer(actionCivilisation, policeDefaut, () -> descriptionsActions.types(civilisation.getTypesUnites(), civilisation.getReserve().getUnites()), false);
            barreCivilisation.informer(actionCivilisation, policeDefaut, () -> descriptionsActions.types(civilisation.getTypesTransports(), civilisation.getTransports()), false);
            barreCivilisation.ajouter(civilisation.getNom());

            for (TypeArmee type : civilisation.getTypeArmees()) {
                Action<CivilisationTypeArmee> actionArmeeDeployer = actionsArmeesDeployer.identifiable(type);
                barreGenerale.ajouter(actionCivilisation.uuid(), actionArmeeDeployer);
                barreGenerale.informer(actionArmeeDeployer, policeDefaut, descriptionsActions::deployerArmee, false);
            }

            for (TypeTransport type : civilisation.getTypesTransports()) {
                Action<CivilisationTypeTransport> actionTransportDeployer = actionsTransportDeployer.identifiable(type);
                barreGenerale.ajouter(actionCivilisation.uuid(), actionTransportDeployer);
                barreGenerale.informer(actionTransportDeployer, policeDefaut, descriptionsActions::deployerTransport, false);
            }
        }
    }

    private void construireDesCivilisation() throws LwjglException {
        informationsDesCivilisation = new Informations(fenetre, 10, fenetre.hauteur() - 110, 100, 100);
        informationsDesCivilisation.ajouter(creerValeurDes(fenetre,
                informationsDesCivilisation,
                policeDefaut,
                () -> partie.getDesCivilisation().getValeur() != null ? partie.getDesCivilisation().getValeur().toString() : ""));
        informationsDesCivilisation.afficher();
    }

    private void construirePointsAction() throws LwjglException {
        informationPointsAction = new Informations(fenetre, fenetre.largeur() - 110, fenetre.hauteur() - 110, 100, 100);
        informationPointsAction.ajouter(creerValeurDes(fenetre,
                informationPointsAction,
                policeDefaut,
                () -> Integer.toString(partie.getPointsAction())));
        informationPointsAction.afficher();
    }

    private String identifiantImageCite(Civilisation civilisation) {
        return String.join(":", IMAGE_CIVILISATION_PREFIX, civilisation.getIdentifiant().toString());
    }

    private <T extends Type> String identifiantImageType(Civilisation civilisation, String groupe, T type) {
        return String.join(":", groupe, civilisation.getIdentifiant().toString(), type.getIdentifiant().toString());
    }

    private String identifiantImageDeploiementArmee(Civilisation civilisation) {
        return String.join(":", IMAGE_DEPLOIEMENT_ARMEE_PREFIX, civilisation.getIdentifiant().toString());
    }

    private String identifiantImageDebarquementArmee(Civilisation civilisation) {
        return String.join(":", IMAGE_DEBARQUEMENT_ARMEE_PREFIX, civilisation.getIdentifiant().toString());
    }

    private String identifiantImageDeploiementTransport(Civilisation civilisation) {
        return String.join(":", IMAGE_DEPLOIEMENT_TRANSPORT_PREFIX, civilisation.getIdentifiant().toString());
    }

    private Path cheminImageCite(Civilisation civilisation) {
        return dossierTextures.resolve(civilisation.getNom().toLowerCase(), "cite.png");
    }

    private <T extends Type> Path cheminImageType(Civilisation civilisation, String groupe, T type) {
        return dossierTextures.resolve(civilisation.getNom().toLowerCase(), groupe, type.getNom().toLowerCase() + ".png");
    }

    private Path cheminImageDeploiementArmee(Civilisation civilisation) {
        return dossierTextures.resolve(civilisation.getNom().toLowerCase(), "armees", "deployer.png");
    }

    private Path cheminImageDebarquementArmee(Civilisation civilisation) {
        return dossierTextures.resolve(civilisation.getNom().toLowerCase(), "armees", "debarquer.png");
    }

    private Path cheminImageDeploiementTransport(Civilisation civilisation) {
        return dossierTextures.resolve(civilisation.getNom().toLowerCase(), "transports", "deployer.png");
    }

    public static class Identificateur<T, I extends Identifiable> {
        private final List<I> identifiables;
        private final Map<T, I> identifiablesParObjets;
        private final Map<I, T> objetsParIdentifiables;

        public Identificateur() {
            this.identifiables = new LinkedList<>();
            this.identifiablesParObjets = new HashMap<>();
            this.objetsParIdentifiables = new HashMap<>();
        }

        public void ajouter(T objet, I identifiable) {
            identifiables.add(identifiable);
            identifiablesParObjets.put(objet, identifiable);
            objetsParIdentifiables.put(identifiable, objet);
        }

        public void ajouter(Map<T, I> tableauAssociatif) {
            tableauAssociatif.forEach(this::ajouter);
        }

        public I identifiable(T objet) {
            return identifiablesParObjets.get(objet);
        }

        public T objet(I identifiable) {
            return objetsParIdentifiables.get(identifiable);
        }
    }

    public static class BiIdentificateur<T, U, I extends Identifiable> {
        private final List<I> identifiables;
        private final Map<T, Map<U, I>> identifiablesParObjets;

        public BiIdentificateur() {
            this.identifiables = new LinkedList<>();
            this.identifiablesParObjets = new HashMap<>();
        }

        public void ajouter(T objet1, U objet2, I identifiable) {
            identifiables.add(identifiable);
            identifiablesParObjets.computeIfAbsent(objet1, _ -> new HashMap<>()).put(objet2, identifiable);
        }

        public I identifiable(T objet1, U objet2) {
            return identifiablesParObjets.getOrDefault(objet1, Collections.emptyMap()).get(objet2);
        }
    }

    private record CivilisationArmeeTypeUnite(Civilisation civilisation, Armee armee, TypeUnite typeUnite) {
    }

    private record CivilisationArmee(Civilisation civilisation, Armee armee) {
    }

    private record CivilisationTypeArmee(Civilisation civilisation, TypeArmee type) {
    }

    private record CivilisationTransport(Civilisation civilisation, Transport transport) {
    }

    private record CivilisationTypeTransport(Civilisation civilisation, TypeTransport type) {
    }
}