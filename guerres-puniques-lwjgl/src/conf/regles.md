# Guerres Puniques

## Règles du jeu

Un jeu de stratégie opposant Rome et Carthage durant les Guerres puniques.

---

# Objectif

Chaque joueur dirige une civilisation :

- Rome
- Carthage

La partie se termine immédiatement lorsqu'un joueur :

- capture la cité principale ennemie ;
- ou détruit toutes les armées ennemies.

---

# Matériel

- Une carte quadrillée composée de cases terrestres et maritimes.
- Des marqueurs de soldats.
- Des marqueurs de généraux.
- Des marqueurs de catapultes.
- Des marqueurs d'éléphants de guerre.
- Des jetons d'armées.
- Des jetons de bateaux.
- Deux dés à six faces.

---

# Mise en place

Chaque civilisation possède une cité principale.

Chaque cité dispose d'une réserve militaire.

## Stock de Rome

- 120 soldats
- 6 généraux
- 4 catapultes
- 10 bateaux

## Stock de Carthage

- 120 soldats
- 6 généraux
- 4 catapultes
- 4 éléphants de guerre
- 10 bateaux

Ces quantités constituent le stock maximal de chaque civilisation pour toute la partie. Les unités détruites sont
perdues définitivement et ne sont pas remplacées.

Les unités terrestres commencent dans la réserve de leur cité. Les bateaux ne font pas partie de cette réserve : ils
sont déployés gratuitement dans la capitale, dans la limite de 10 bateaux par civilisation.

La carte, les types de cases et l'emplacement des capitales sont définis par les fichiers de configuration. Les armées
sont créées dans la capitale.

---

# Les unités

## Soldat

- 3 PV

Les soldats constituent la base des armées.

---

## Général

- 12 PV

La force d'un général compte dans le calcul des dés de combat. Il ne procure aucun bonus de combat distinct.

---

## Éléphant de guerre

- 20 PV
- Réservé à Carthage

Lorsqu'un éléphant est affecté à une armée, celle-ci doit contenir au moins un soldat. Si tous les soldats de l'armée
sont ensuite éliminés, l'éléphant peut y rester tant qu'un général survit ; sans soldat ni général, il est détruit.

---

## Catapulte

La catapulte est une arme de siège. Lorsqu'elle est affectée à une armée, celle-ci doit contenir au moins un soldat. Si
tous les soldats de l'armée sont ensuite éliminés, la catapulte peut y rester tant qu'un général survit ; sans soldat ni
général, elle est détruite.

Une catapulte ne peut jamais exister seule sur la carte.

---

## Bateau

Les bateaux permettent le transport des armées et les combats navals.

Un bateau possède 20 PV et peut transporter jusqu'à 20 unités au total. Une armée qui dépasserait cette capacité ne peut
pas embarquer sur ce bateau.

Chaque soldat, général, catapulte et éléphant compte pour une place. Un soldat transporté par un éléphant compte
également pour une place ; l'éléphant occupe sa propre place. Le marqueur d'armée ne compte pas.

Lorsqu'un bateau est détruit, toutes les unités qu'il transporte sont perdues avec lui.

---

# Les armées

Une armée est un regroupement d'unités.

Une armée opérationnelle contient au moins un soldat ou un général. Elle peut donc être constituée d'un général seul et
continuer à exister et à agir tant qu'il lui reste au moins un soldat ou un général.

Une armée peut contenir :

- des soldats ;
- des généraux ;
- des catapultes ;
- des éléphants de guerre (Carthage uniquement).

Les armées sont les seules unités terrestres qui se déplacent sur la carte.

Une armée en cours de création peut être temporairement vide dans la capitale. Une civilisation ne peut pas créer une
nouvelle armée tant qu'elle possède déjà une armée vide. Une armée vide ne peut ni se déplacer ni combattre ; elle doit
recevoir au moins un soldat ou un général pour devenir opérationnelle. Il n'y a pas de limite fixe au nombre d'armées
d'une
civilisation, mais une seule armée vide peut exister à la fois.

Si une armée ne possède plus ni soldat ni général, ses catapultes et ses éléphants sont détruits et l'armée est
éliminée. Une armée qui conserve un général reste opérationnelle même sans soldat ; elle peut se déplacer, combattre et
battre en retraite.

---

# Déroulement d'un tour

## 1. Déterminer la civilisation active

Lancer le dé de civilisation.

- Résultat pair : Rome joue.
- Résultat impair : Carthage joue.

La même civilisation peut être désignée plusieurs tours de suite. Les résultats des dés sont préparés à l'avance et
mélangés : chaque face est répartie équitablement dans chaque série de résultats.

## 2. Déterminer les Points d'Action

Lancer le dé d'action.

Son résultat indique le nombre de Points d'Action (PA) disponibles pour le tour.

### Initiative exceptionnelle

Si le dé de civilisation obtient un résultat de :

- 5
- ou 6

le joueur lance deux fois le dé d'action et additionne les résultats. Il ne s'agit pas de relancer un résultat déjà
obtenu.

Dans ce cas :

1. Lancer le dé d'action une première fois.
2. Lancer une seconde fois le dé d'action.
3. Additionner les deux résultats.

Le total obtenu correspond au nombre de PA du tour.

### Exemples

**Dé de civilisation : 2**

Dé d'action : 4

Le joueur dispose de :

- 4 PA

**Dé de civilisation : 5**

Premier dé d'action : 3

Second dé d'action : 6

Le joueur dispose de :

- 9 PA

**Dé de civilisation : 6**

Premier dé d'action : 2

Second dé d'action : 4

Le joueur dispose de :

- 6 PA

## 3. Effectuer les actions

Le joueur dépense ses PA pour effectuer les actions de son choix.

Une nouvelle partie commence avec 0 PA. Avant le premier lancer des dés, aucune civilisation n'est active et aucune
action
de jeu, même gratuite, n'est possible.

Lancer les dés commence immédiatement un nouveau tour : les PA non utilisés sont perdus et remplacés par le résultat du
nouveau lancer. Une civilisation peut effectuer ses actions gratuites même lorsqu'il lui reste 0 PA ; les actions
payantes
exigent un nombre de PA suffisant.

---

# Actions disponibles

## Créer une armée

Coût : Gratuit

Une nouvelle armée est créée dans la capitale. Une civilisation ne peut pas créer d'armée si elle possède déjà une armée
vide.

La création est gratuite. L'armée est d'abord vide ; le joueur peut ensuite lui affecter des unités de la réserve en
payant le coût de chaque action correspondante.

Pour devenir opérationnelle, une armée doit contenir au minimum un soldat ou un général.

---

## Recruter des soldats

Coût : 1 PA

Une armée située dans la capitale peut recevoir un soldat provenant de la réserve. Chaque action de recrutement ajoute
exactement un soldat.

---

## Affecter un général à une armée

Coût : 1 PA

Conditions :

- l'armée doit être située dans la capitale.

Le général est retiré de la réserve et rejoint l'armée. Il peut être affecté à une armée vide.

---

## Affecter un éléphant à une armée

Coût : 1 PA

Réservé à Carthage.

Conditions :

- l'armée doit être située dans la capitale ;
- l'armée doit contenir au moins un soldat.

L'éléphant est retiré de la réserve et rejoint l'armée.

---

## Affecter une catapulte à une armée

Coût : 6 PA

Conditions :

- l'armée doit être située dans la capitale ;
- l'armée doit contenir au moins un soldat.

La catapulte est retirée de la réserve et rejoint l'armée.

---

## Déplacer une armée

Coût : 1 PA

Une armée se déplace d'une case terrestre adjacente.

Toutes les unités de l'armée se déplacent ensemble.

Une case est adjacente si elle partage un côté avec la case de départ. La destination doit être praticable par toutes
les unités de l'armée.

---

## Déplacer un bateau

Coût : 1 PA

Le bateau se déplace d'une case maritime adjacente.

Une case maritime adjacente partage un côté avec la case de départ.

---

## Embarquer une armée

Coût : 1 PA

Une armée située sur une case côtière peut embarquer sur un bateau.

Le bateau doit se trouver sur la même case que l'armée et disposer d'une capacité suffisante pour transporter toutes ses
unités.

---

## Débarquer une armée

Coût : 1 PA

Une armée embarquée peut débarquer sur une case côtière.

La case de débarquement doit être praticable par toutes les unités de l'armée.

---

## Déployer un bateau

Coût : Gratuit

Un bateau est déployé dans la capitale. Chaque civilisation peut disposer d'au plus 10 bateaux au total.

---

# Combat terrestre

Une attaque peut être engagée contre une armée ennemie présente sur la même case. Chaque échange de combat coûte 1 PA à
l'attaquant. Celui-ci frappe en premier ; les dégâts sont appliqués avant l'attaque du défenseur. Le défenseur survivant
riposte ensuite avec les unités encore en état de combattre. Le combat continue jusqu'à la destruction d'une armée ou
jusqu'à ce qu'une armée se retire.

## Dés de combat

Une armée non vide lance au minimum 1D6, puis ajoute 1D6 par tranche complète de 10 points de force totale. La force de
chaque soldat, général, catapulte et éléphant est prise en compte.

### Exemples

- Force de 1 à 9 → 1D6 dégâts
- Force de 10 à 19 → 2D6 dégâts
- Force de 20 à 29 → 3D6 dégâts

La somme des résultats représente les dégâts infligés à l'ennemi.

Les dégâts sont appliqués point par point, chaque point étant attribué aléatoirement à une unité encore vivante. Les PV
restants sont conservés ; lorsqu'une unité atteint zéro PV, elle est éliminée et les dégâts restants sont répartis entre
les unités encore vivantes. Les soldats transportés par un éléphant sont touchés en priorité ; l'éléphant ne peut être
touché qu'après leur élimination.

Une retraite coûte 2 PA et déplace l'armée d'une case terrestre adjacente, praticable par toutes ses unités et sans
armée ennemie. La présence d'armées alliées est permise sur la destination. Si aucune destination ne respecte ces
conditions, la retraite est impossible et le combat continue.

---

# Points de vie

| Unité     | PV | Force |
|-----------|---:|------:|
| Soldat    |  3 |     1 |
| Général   | 12 |     4 |
| Éléphant  | 20 |    10 |
| Catapulte | 20 |    10 |

Une unité dont les points de vie atteignent zéro est éliminée.

Les unités détruites sont retirées définitivement du jeu.

---

# Éléphants de guerre

Les éléphants appartiennent uniquement à Carthage.

Lorsqu'un éléphant est affecté à une armée, celle-ci doit contenir au moins un soldat. Un éléphant peut ensuite rester
dans une armée sans soldat si un général y survit.

## Transport

Un éléphant peut transporter jusqu'à 10 soldats.

## Charge

Lors du premier échange d'un combat, si son armée est l'attaquante, elle obtient +1D6 dégâts à son attaque. Ce bonus
n'est appliqué qu'une seule fois par combat.

## Protection

Tant qu'il reste des soldats transportés sur l'éléphant :

- les pertes sont appliquées à ces soldats en priorité.

L'éléphant ne peut subir de dégâts qu'après leur élimination.

---

# Les villes

Les villes peuvent accueillir plusieurs armées.

Toute armée présente dans une ville participe automatiquement à sa défense.

Chaque ville possède 120 PV. Sa défense est constituée des armées présentes sur sa case ainsi que des unités encore
disponibles dans la réserve de sa civilisation.

---

# Défense d'une ville

Les défenseurs utilisent les mêmes règles de combat que les armées. La force totale de toutes les unités présentes dans
les armées de la ville et dans la réserve est prise en compte. Une défense non vide lance au minimum 1D6, puis ajoute
1D6 par tranche complète de 10 points de force.

---

# Siège

Une armée située à l'extérieur d'une ville peut :

- attaquer les défenseurs ;
- assiéger la ville ;
- utiliser ses catapultes.

Un siège consiste à stationner une armée sur une case terrestre adjacente à la ville ; cette position n'a pas d'effet
passif et ne coûte pas de PA en elle-même. L'assaut est une action distincte, menée depuis cette case, qui coûte 1 PA
par échange. L'attaquant frappe d'abord, puis les défenseurs encore en état de combattre ripostent.

Lors d'un assaut ou d'un tir de catapulte visant la ville, 25 % des dégâts sont infligés à la ville, arrondis à l'entier
inférieur ; les dégâts restants sont infligés aux défenseurs. Les dégâts aux défenseurs sont répartis point par point,
aléatoirement entre leurs unités vivantes, y compris celles en réserve. Les défenseurs en réserve contribuent à la force
défensive et peuvent être éliminés ; une unité détruite est perdue définitivement.

Si la ville ou les défenseurs atteignent zéro PV pendant l'application de leur part de dégâts, les dégâts restants de
cette part sont redirigés vers l'autre cible si elle peut encore subir des dégâts.

Les catapultes appartenant aux défenseurs d'une ville peuvent tirer sur une armée qui l'assiège pendant le tour de leur
civilisation, au coût de 1 PA par tir. Elles ne ripostent pas automatiquement pendant le tour de l'attaquant. Une armée
qui se déplace sur la case d'une armée assiégeante peut également l'attaquer selon les règles de combat terrestre.

La ville est capturée lorsque ses PV sont à zéro, qu'il ne reste aucun défenseur et qu'une armée ennemie occupe sa case.
L'armée assaillante entre dans la ville lorsque les PV de celle-ci et ceux de ses défenseurs sont à zéro.

---

# Catapultes

## Tir

Pour effectuer un tir :

Coût : 1 PA par tir.

1. Lancer 1D6.
2. Sur un résultat de 6, le tir touche.

La cible subit alors :

- 3D6 dégâts.

Un tir ne peut viser qu'une cible située à une case adjacente ; il ne peut pas traverser une autre case. Si la cible est
une ville, les dégâts sont répartis entre la ville et ses défenseurs selon la règle de siège.

## Cibles possibles

- armées ;
- villes ;
- bateaux.

---

# Combat naval

## Détection

Détecter un navire ennemi situé sur une case maritime adjacente coûte 1 PA par tentative.

1. Lancer 1D6.
2. Sur un résultat de 6, le navire ennemi est détecté.

Une détection réussie permet d'engager le combat naval. En cas d'échec, l'action prend fin.

---

## Abordage

Chaque échange d'abordage coûte 1 PA. Les unités des armées embarquées combattent ; le bateau lui-même n'est pas la
cible de l'abordage.

La séquence et les règles de dégâts du combat terrestre s'appliquent.

---

## Tir sur les navires

Une catapulte présente dans une armée embarquée peut cibler un bateau ennemi.

- Coût : 1 PA par tir.
- Toucher sur un résultat de 6.
- Infliger 3D6 dégâts.

Le tir de catapulte cible le bateau ennemi lui-même. Si celui-ci est détruit, les unités embarquées sont perdues.

---

# Réserve militaire

La réserve représente les forces encore disponibles dans la cité.

Les unités retirées de la réserve rejoignent une armée.

Les unités détruites sont définitivement perdues, qu'elles aient été déployées dans une armée ou qu'elles se trouvent
encore en réserve.

Elles ne retournent jamais dans la réserve.

---

# Victoire

Un joueur remporte immédiatement la partie s'il remplit l'une des conditions suivantes.

## Victoire stratégique

Capturer la cité principale ennemie.

## Victoire militaire

Détruire toutes les armées ennemies et éliminer tous les soldats encore présents dans la réserve ennemie.

---

# Résumé

## Dé de civilisation

| Résultat | Effet                                              |
|----------|----------------------------------------------------|
| Pair     | Rome joue                                          |
| Impair   | Carthage joue                                      |
| 5 ou 6   | Deux lancers du dé d'action, résultats additionnés |

## Dé d'action

Le résultat indique le nombre de PA disponibles.

En cas de résultat 5 ou 6 sur le dé de civilisation :

- lancer le dé d'action deux fois ;
- additionner les résultats.

## Coût des actions

| Action                      |    Coût |
|-----------------------------|--------:|
| Créer une armée             | Gratuit |
| Recruter un soldat          |    1 PA |
| Affecter un général         |    1 PA |
| Affecter un éléphant        |    1 PA |
| Affecter une catapulte      |    6 PA |
| Déplacer une armée          |    1 PA |
| Déplacer un bateau          |    1 PA |
| Embarquer une armée         |    1 PA |
| Débarquer une armée         |    1 PA |
| Déployer un bateau          | Gratuit |
| Échange de combat terrestre |    1 PA |
| Assaut d'une ville          |    1 PA |
| Tirer avec une catapulte    |    1 PA |
| Détecter un navire          |    1 PA |
| Échange d'abordage          |    1 PA |
| Retraiter une armée         |    2 PA |

## Caractéristiques des unités

| Unité     | PV | Force |
|-----------|---:|------:|
| Soldat    |  3 |     1 |
| Général   | 12 |     4 |
| Éléphant  | 20 |    10 |
| Catapulte | 20 |    10 |
| Bateau    | 20 |     — |

## Dégâts

| Situation           | Effet                                                                                              |
|---------------------|----------------------------------------------------------------------------------------------------|
| Force de 1 à 9      | 1D6 dégâts                                                                                         |
| Force de 10 à 19    | 2D6 dégâts                                                                                         |
| Force de 20 à 29    | 3D6 dégâts                                                                                         |
| Charge d'éléphant   | +1D6 à la première attaque de l'armée                                                              |
| Catapulte           | 3D6 dégâts sur un résultat de 6                                                                    |
| Attaque d'une ville | 25 % des dégâts à la ville (assaut ou catapulte), arrondis à l'inférieur ; le reste aux défenseurs |

## Capacités et victoire

- Une armée ne peut embarquer que si son effectif tient dans les 20 places d'un bateau ; les soldats transportés par un
  éléphant comptent aussi.
- Une ville possède 120 PV. Sa capture exige que ses PV et ceux de ses défenseurs soient à zéro, et qu'une armée ennemie
  occupe la ville.
- La victoire militaire exige l'élimination de toutes les armées ennemies et de tous les soldats de leur réserve.