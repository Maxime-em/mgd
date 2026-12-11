# Guerres puniques — interface LWJGL

## Objectif

Ce module est l'application graphique du jeu **Guerres puniques**. Il présente une carte découpée en régions et
permet de manipuler les civilisations, leurs armées et leurs transports. Il relie les actions de l'utilisateur aux
opérations du module `guerres-puniques-jeu` et représente leurs effets à l'écran avec le moteur `lwjgl`.

La configuration fournie met en scène Rome et Carthage, avec des unités, des légions et des bateaux. Les données de
la carte, des civilisations et des types d'objets proviennent de fichiers de configuration et ne sont pas définies
uniquement dans l'interface.

## Fonctions disponibles

- Créer une partie, charger une partie enregistrée et demander sa sauvegarde depuis le menu.
- Afficher la carte, les régions occupées, les jetons et les barres d'actions des civilisations.
- Repérer les jetons survolés par un entourage cyan et les jetons sélectionnés par un entourage jaune, prioritaire.
- Chaque jeton visible porte un indicateur `+1`. Sur une case surchargée, les jetons masqués sont regroupés par type :
  `A+N` pour les armées et `T+N` pour les transports. Chaque indicateur donne accès uniquement aux jetons qu'il compte.
  Le clic gauche choisit une sélection ; le clic droit choisit une action. Pour un transport chargé, le parcours donne
  accès au transport et à ses armées embarquées. Les listes sont paginées et comportent une ligne « Fermer » ainsi
  qu'une ligne « Précédent » lorsqu'un retour est possible. Le numéro et le résumé distinguent les jetons ; un jeton
  masqué sélectionné est remis en avant. Zoomer si les indicateurs sont trop petits.
- Sélectionner une civilisation, une armée ou un transport ; consulter les informations et actions associées.
- Déployer des armées et des transports, puis ajouter aux armées des unités issues de la réserve.
- Déplacer un objet sélectionné en choisissant une case de la carte, selon les règles de terrain et de distance du
  module de jeu.
- Embarquer une armée dans un transport et la débarquer lorsque les conditions du jeu le permettent.
- Lancer les dés et afficher les valeurs obtenues.
- Consulter les règles depuis le menu, y compris pendant une partie, avec les commandes de défilement et de taille du
  texte.

Les menus contextuels proposent aussi des actions d'attaque et une action permet de finir le tour. **Ces actions ne
constituent pas encore une résolution complète du combat ou des tours** : les notifications correspondantes sont
actuellement affichées dans la sortie standard, sans traitement de combat ni progression de tour dans ce module.

## Organisation technique

| Composant                      | Rôle                                                                                                  |
|--------------------------------|-------------------------------------------------------------------------------------------------------|
| `GuerresPuniquesApplication`   | Point d'entrée : charge la configuration, construit le menu et la scène, et relie l'interface au jeu. |
| `guerres-puniques-jeu` / `Jeu` | Orchestre les opérations sur la partie et notifie l'interface des changements.                        |
| `guerres-puniques-coeur`       | Modèle métier : partie, monde, régions, civilisations, armées, unités et transports.                  |
| `lwjgl`                        | Fenêtre GLFW, rendu OpenGL, quadrillage, jetons et composants d'interface NanoVG.                     |
| `jab`                          | Persistance des parties et de leur registre dans des fichiers JSON.                                   |

Au démarrage, l'application crée le contexte graphique et construit le menu. Lorsqu'une partie est créée ou chargée,
elle construit le plateau et les barres d'actions. Les actions de l'interface appellent `Jeu` ; les souscriptions aux
changements mettent ensuite à jour les jetons, les barres et les informations affichées. Par exemple, le déplacement
d'un transport entraîne aussi le déplacement visuel des armées embarquées.

## Configuration et données

Les fichiers distribués se trouvent dans `src/conf` :

- `configuration.properties` définit notamment la racine des ressources, les dimensions du quadrillage et des jetons,
  les cartes CSV, les civilisations, leurs types et les programmes d'ombrage. La propriété
  `application.jeu.quadrillage.taille` configure les dimensions du quadrillage.
- `descriptions-actions.properties` contient les textes des actions et des informations associées. Il est lu en UTF-8
  dans `application.racine` ; ses paramètres `{0}`, `{1}`, etc. suivent la syntaxe de `MessageFormat`, qui impose de
  doubler les apostrophes. Chaque clé fournie est obligatoire.
- `regles.md` contient les règles affichées par le menu. Le fichier est lu en UTF-8 à chaque ouverture depuis
  `application.racine`. Une erreur est affichée et journalisée s'il est absent ou illisible. Le Markdown est analysé
  avec commonmark-java et son extension pour les tableaux ; leur licence BSD est fournie dans
  `licences\commonmark-java.txt`. Les commandes « Précédent » et « Suivant » font défiler le texte ; « A− » et
  « A+ » ajustent sa taille. « Retour » revient au menu et Échap reprend la partie.
- `application.police` désigne le fichier de police de l'interface, par un chemin absolu ou relatif à
  `application.racine`. Par défaut, `polices\Lato-Regular.ttf` est fourni avec sa licence `polices\OFL-Lato.txt`
  (SIL Open Font License 1.1, police Lato de Łukasz Dziedzic). La police est chargée une fois au démarrage.
- `jab.properties` configure la persistance : les parties et leur registre sont stockés sous `base`, relativement au
  répertoire de travail, et la configuration fournie utilise une sauvegarde synchrone.
- `log4j2.properties` configure les journaux, notamment `logs/guerres-puniques.log` relativement au répertoire de
  travail.
- `textures` contient les images de la carte, des civilisations et des objets, ainsi que les cartes CSV des types et
  alignements des régions. `ombrages` contient les shaders utilisés pour les cases et les jetons.
  Les couleurs des entourages sont définies dans les shaders `entourage-jeton`. Une configuration existante doit
  déclarer les programmes `entourage-jeton:survoler` et `entourage-jeton:activer`.

La propriété système `application.configuration` peut désigner directement le fichier de configuration ou un dossier
contenant `configuration.properties`. Sans cette propriété, l'application recherche ce fichier dans le répertoire
de travail. Les chemins relatifs configurés, tels que `application.jab=conf` et `application.racine=conf`, sont eux
aussi résolus depuis le répertoire de travail : il faut donc les adapter si l'application est lancée ailleurs.

Les dimensions, les positions des capitales, les cartes CSV et les images doivent rester cohérentes entre elles. Par
exemple, la configuration fournie décrit un quadrillage de 24 lignes et 36 colonnes ; chaque unité ou transport
déclare les codes de régions qu'il peut pratiquer. Les types d'unités et de transports doivent définir un maximum
positif ou nul. Le nombre d'armées n'est pas limité par type ; une civilisation ne peut toutefois posséder qu'une seule
armée vide.

## Construction et lancement

Prérequis : Java 25, Maven et un environnement graphique compatible avec GLFW et OpenGL. La distribution fournie
contient les bibliothèques natives LWJGL pour **Windows** : elle est donc prévue pour Windows en l'état.

Depuis la racine du dépôt :

```shell
mvn package -pl guerres-puniques-lwjgl -am
```

Le résultat est assemblé dans `guerres-puniques-lwjgl/target/guerres_puniques` : le script Windows et les dossiers
`conf` et `lib` y sont copiés. Depuis ce dossier, lancer :

```bat
guerres-puniques.bat
```

Le script utilise `javaw`, la configuration et les bibliothèques locales ; le dossier de distribution doit être le
répertoire de travail. En cas d'échec au démarrage, consulter `logs/guerres-puniques.log`. Les chemins de la
configuration peuvent aussi être fournis dans une configuration de lancement IntelliJ, en gardant un répertoire de
travail compatible avec les chemins relatifs.

Pour les détails du moteur graphique, voir le [README du module lwjgl](../lwjgl/README.md).
