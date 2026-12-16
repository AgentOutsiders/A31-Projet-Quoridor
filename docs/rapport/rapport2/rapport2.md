## Rapport du rendu 2

**Binôme :** Maxime Peignier, Alexis Danrée <br>
**Projet :** A31 Quoridor



### 1. Introduction

Au rendu 1, une partie pouvait être configurée puis jouée à deux ou à quatre joueurs, mais seulement en déplaçant les pions. Il manquait la pose des murs par un clic, les fiches des joueurs, le joueur-ordinateur, l'écran de fin de partie et tout le mode Pacman.

L'application est maintenant complète. En mode classique, on peut jouer à deux ou à quatre joueurs, ou contre l'ordinateur avec deux niveaux de difficulté. Les murs se posent par un clic, les sauts par-dessus un pion sont gérés, et un écran de fin annonce le vainqueur et permet de rejouer sans redémarrer l'application. En mode Pacman, un écran de placement permet de choisir une disposition fixe, aléatoire ou manuelle des murs, puis Pacman et les quatre fantômes s'affrontent selon les règles officielles de la variante. Nous avons aussi ajouté un écran de réglages qui permet de choisir entre trois thèmes graphiques, ce que le sujet ne demandait pas.

Ce rapport présente les nouveaux choix de conception depuis le rendu 1. Le bilan de ces évolutions, c'est-à-dire ce qui a changé, les choix qui ont tenu et ceux que nous avons dû corriger, est regroupé dans un fichier à part, `docs/rapport/synthese.md`, plus court à lire.



### 2. Architecture générale

Le découpage en trois packages `model`, `view` et `controller` n'a pas changé depuis le rendu 1. Le modèle ne connaît ni la vue ni le contrôleur. La vue connaît le contrôleur, pour le prévenir des clics, et lit le modèle pour l'afficher, sans jamais le modifier. Le contrôleur reçoit les actions de la vue, modifie le modèle et choisit l'écran à afficher. La classe `Main` crée toujours le contrôleur, puis la fenêtre, et relie les deux.

#### Qui observe quoi

Le patron Observer relie le modèle à la vue sans que le modèle dépende de Swing. L'objet observé est la partie, `Game`. Elle garde une liste d'objets `GameObserver` et les prévient de chaque changement par une notification précise. `onPawnMoved` signale qu'un pion a bougé, `onWallPlaced` qu'un mur a été posé, et `onTurnChanged` que le tour est passé à un autre joueur. `onBoardUpdated()` reste utilisée quand beaucoup de choses changent d'un coup, et `onGameOver(winnerName)` annonce la fin de la partie. Les observateurs sont deux écrans de la vue, qui implémentent l'interface `GameObserver`. Il s'agit de `PlacementPanel` pendant le placement des murs du mode Pacman, puis de `GamePanel` pendant la partie. C'est le contrôleur qui abonne ces écrans à la partie, avec `addObserver`, juste avant de les afficher.

Le chemin d'un coup est donc toujours le même. La vue prévient le contrôleur d'un clic, le contrôleur demande au modèle de jouer le coup, et le modèle prévient ses observateurs, qui se redessinent. Le contrôleur ne demande jamais à la vue de se mettre à jour.

#### Les deux diagrammes de classes

Le diagramme de classes existe en deux versions, rangées dans deux dossiers. La version du dossier `uml/complete/` contient toutes les relations entre les classes, pour être entièrement cohérente avec le code. Celle du dossier `uml/simplified/` ne garde que les relations importantes, pour que l'on puisse comprendre l'architecture plus rapidement. Par exemple, quand plusieurs sous-classes utilisent la même classe, seule la relation de la super-classe y est représentée.

Les deux versions contiennent exactement les mêmes classes, avec les mêmes attributs et les mêmes méthodes, et seules les relations changent. Chaque dossier garde l'organisation du rendu 1, avec un fichier par package (`model.puml`, `view.puml` et `controller.puml`) et un fichier global, `diagram.puml`, qui les inclut et contient `Main` ainsi que les relations entre les packages. Pour obtenir les images, il suffit d'ouvrir `uml/simplified/diagram.puml` ou `uml/complete/diagram.puml` avec PlantUML. Les diagrammes étant très larges, il vaut mieux les exporter en SVG, car en PNG PlantUML coupe par défaut les images au-delà de 4096 pixels.



### 3. Les choix de conception d'Alexis

Au rendu 1, le modèle permettait déjà de jouer une partie classique, mais il manquait les sauts par-dessus un pion, les stratégies de l'ordinateur et tout le mode Pacman. Le package `model` est maintenant terminé. En mode classique, il gère une grille de 9×9 ou de 11×11, deux ou quatre joueurs, la pose des murs avec la vérification qu'aucun joueur n'est enfermé, et les sauts par-dessus un pion, en ligne droite ou en diagonale. L'ordinateur dispose de deux stratégies, l'une aléatoire, `RandomBotStrategy`, l'autre qui suit le plus court chemin, `ShortestPathBotStrategy`, et qui pose des murs quand elle est en retard sur son adversaire. Le mode Pacman gère les six murs, posés de façon fixe, aléatoire ou manuelle sans jamais enfermer une pac-gomme, les déplacements de deux cases pour Pacman, ou de trois après une pac-gomme, la ligne de mire des fantômes, les trois vies de Pacman et l'élimination des fantômes.

Pour gérer les deux modes, nous avons gardé une seule classe `Game`, qui sert de point d'entrée unique au modèle, et une seule classe `Player`, complétée par l'énumération `PlayerRole` (`CLASSIC`, `PACMAN` ou `GHOST`). Nous aurions pu créer des sous-classes pour chaque mode et chaque rôle, comme `ClassicGame`, `PacmanGame`, `PacmanPlayer` ou `GhostPlayer`. Mais elles se seraient ajoutées à la séparation qui existe déjà entre `HumanPlayer` et `BotPlayer`, et le nombre de classes aurait vite augmenté. La vue aurait aussi dû tester le type exact de chaque objet avec `instanceof` pour savoir quoi afficher, alors qu'avec un rôle, il lui suffit de le lire.

Le parcours en largeur (BFS) n'est écrit qu'une seule fois, dans `Board`. La condition d'arrivée lui est donnée sous la forme d'un `Predicate`, une petite fonction qui dit si une case est une case d'arrivée. Le même algorithme sert ainsi à vérifier qu'un mur n'enferme aucun joueur, à guider l'ordinateur vers le plus court chemin, et à vérifier qu'aucune pac-gomme ni aucun fantôme n'est enfermé lors du placement des six murs du mode Pacman.

La logique de l'ordinateur est sortie de `BotPlayer` grâce au patron Strategy, pour pouvoir changer de difficulté sans modifier le joueur. La stratégie du plus court chemin a demandé une précaution. Le BFS ne tient pas compte des pions, il ne connaît donc pas les sauts. L'ordinateur commence par demander ses coups autorisés à `getValidMovesForCurrentPlayer()`, qui gère déjà les sauts, puis choisit parmi eux celui qui laisse le chemin le plus court jusqu'à son objectif.

En mode Pacman, un déplacement de plusieurs cases se fait pas à pas. Chaque clic avance le pion d'une seule case et diminue un compteur, `m_remainingSteps`, au lieu de gérer tout le trajet d'un coup. Quand Pacman mange une pac-gomme, le compteur repasse à trois et l'attribut `m_canEatGhosts` est activé, seulement pour ce tour.

Ces choix gardent une séparation MVC stricte. Le modèle ne contient aucun code graphique, et il prévient la vue uniquement par l'interface `GameObserver`.



### 4. Les choix de conception de Maxime

> 25/11/2026 : Fiches des joueurs et pose des murs

Le sujet demande d'afficher, pour chaque joueur, le nombre de murs qui lui restent et le nombre de déplacements qu'il a faits. J'ai donc réalisé le composant `PlayerInfoPanel`, prévu dès le rendu 1 dans le sous-package `components`. Chaque fiche affiche en haut le nom du joueur, puis ses informations en dessous. L'écran de jeu crée une fiche par joueur et les place dans les coins, autour du plateau. La couleur est prise dans `Theme`, avec la même méthode `getPawnColor` que le plateau, donc une fiche et un pion ont toujours la même couleur.

Pour rappeler la couleur du pion à côté du nom, j'ai créé un petit composant séparé, `ColorDot`, qui dessine une pastille ronde dans sa méthode `paintComponent`. Comme c'est un composant Swing, il se place dans la fiche comme n'importe quel label, sans calcul de coordonnées. Il pourra aussi être réutilisé ailleurs sans réécrire le dessin.

Le joueur actif est mis en évidence par une bordure de la couleur de son pion, grâce à la méthode `refresh(boolean active)`. Quand ce n'est pas son tour, la bordure garde la même épaisseur, mais prend la couleur du fond. Sinon, la fiche grandirait et rétrécirait de quelques pixels à chaque tour, et son contenu bougerait.

Les fiches sont mises à jour grâce au patron Observer, déjà en place pour le plateau. Le contrôleur abonne l'écran de jeu à la partie au lancement, avec `addObserver`. Après chaque coup valide, le modèle prévient ses observateurs avec `onBoardUpdated()`, et l'écran de jeu rafraîchit alors chaque fiche en plus de redessiner le plateau. Le contrôleur n'a toujours pas besoin de demander à la vue de se mettre à jour. Il modifie le modèle, et c'est le modèle qui prévient la vue.

J'avais d'abord écrit les noms des joueurs directement dans la vue (« Joueur 1 » à « Joueur 4 »). Je les ai finalement repris du modèle, avec `getName()`. C'est le modèle qui contient les données de la partie, la vue ne fait que les afficher. Si les noms changent, par exemple pour les personnages du mode Pacman, la vue n'a pas besoin d'être modifiée.

J'ai ensuite réalisé la pose des murs par un clic, comme prévu au rendu 1. La méthode `getWallAt` reprend le calcul de `getCellAt`. Elle retire le décalage `OFFSET` aux coordonnées de la souris, puis fait une division entière par `CELL + GAP`. Le quotient donne la colonne et la ligne, et le reste indique si le clic est tombé dans un couloir. Un couloir entre deux colonnes correspond à un mur vertical, un couloir entre deux lignes à un mur horizontal. La représentation des murs par un point d'ancrage, choisie dès le début, a donc fonctionné sans modification. Le plateau transmet le mur au contrôleur avec `onWallClicked`, qui le transmet à la partie.

Le mur créé par la vue n'a pas de propriétaire. C'est `Game` qui lui donne le joueur courant au moment de le poser, car c'est le modèle qui sait à qui est le tour et qui vérifie les règles. La vue se contente de traduire le clic en emplacement de mur. Alexis a pour cela ajouté à `Wall` un attribut `m_owner` et un second constructeur. Le plateau dessine ensuite chaque mur dans la couleur de son propriétaire. À quatre joueurs, ça permet de savoir tout de suite qui a posé quel mur.


> 30/11/2026 - 01/12/2026 : Joueur-ordinateur et finitions de l'écran de jeu

Au rendu 1, le choix de jouer contre l'ordinateur était transmis au modèle, mais aucun joueur-ordinateur n'était créé. Avec Alexis, nous avons ajouté l'énumération `BotDifficulty`, avec deux niveaux, `EASY` et `HARD`. L'écran de configuration propose ce choix quand on joue contre l'ordinateur, et le transmet au contrôleur avec `getBotDifficulty()`. Le contrôleur le donne ensuite au constructeur de `Game`, qui crée le `BotPlayer` avec la stratégie correspondante : `RandomBotStrategy` pour le niveau facile, `ShortestPathBotStrategy` pour le niveau difficile. Le patron Strategy, seulement prévu dans le diagramme du rendu 1, est donc maintenant utilisé : ajouter un niveau reviendrait à écrire une nouvelle classe qui implémente `BotStrategy`, sans modifier `BotPlayer`.

Le premier essai a montré un problème. L'ordinateur jouait dans le même instant que le joueur humain, car la méthode `nextTurn()` du modèle lançait directement son coup dès que son tour arrivait. Le joueur ne voyait donc jamais ce que l'ordinateur avait fait. Le sujet demande pourtant que le joueur humain se rende compte que l'ordinateur a joué et comprenne son action.

J'ai donc déplacé cette décision dans le contrôleur. Le modèle ne lance plus le coup de l'ordinateur lui-même. Il indique seulement avec `isBotTurn()` si c'est au tour de l'ordinateur, et joue ce tour quand on appelle `playBotTurn()`. Après chaque coup, le contrôleur vérifie si c'est au tour de l'ordinateur et, si oui, appelle `playBotTurn()` après un court délai, défini dans la constante `BOT_DELAY`. Le moment où l'ordinateur joue est une question d'affichage, et non une règle du jeu. C'est donc au contrôleur de le gérer, et le modèle reste indépendant de Swing.

Pour attendre, j'ai utilisé un `javax.swing.Timer`, qui ne se déclenche qu'une fois. Un simple `Thread.sleep` aurait bloqué toute l'interface pendant l'attente. La fenêtre ne se serait plus redessinée, et le coup du joueur humain ne serait pas apparu avant celui de l'ordinateur. Le `Timer` exécute son action dans le fil d'exécution de Swing, après le délai, sans bloquer l'affichage. Pendant le tour de l'ordinateur, le plateau n'affiche pas les flèches de déplacement, pour que le joueur humain comprenne que ce n'est pas à lui de jouer.

J'ai aussi ajouté un aperçu du mur sous la souris. Le plateau écoute les mouvements de la souris, retrouve l'emplacement de mur visé avec `getWallAt`, et le garde dans l'attribut `m_hoveredWall`. Il dessine alors ce mur en transparence, seulement si le mur peut être posé. Le joueur voit donc où son mur va se placer avant de cliquer.

Le sujet demande aussi d'afficher le nombre de murs qu'un joueur a placés, et pas seulement ceux qui lui restent. Alexis a ajouté au joueur le nombre de murs de départ, `m_initialWalls`, et la méthode `getPlacedWalls()`, qui en déduit le nombre de murs posés. Les fiches des joueurs affichent maintenant les deux valeurs.


> 02/12/2026 : Thèmes et écran de réglages

Jusqu'ici, chaque page définissait ses propres couleurs dans des constantes placées en haut de la classe (`BACKGROUND`, `PRIMARY`…), comme expliqué au rendu 1. Ce choix était suffisant pour une seule palette, mais changer l'apparence de l'application obligeait à modifier toutes les pages, et les mêmes couleurs étaient écrites à plusieurs endroits.

J'ai donc regroupé les couleurs dans une classe `Palette`, qui contient toutes les couleurs d'un thème (fond de la page, cadre, plateau, cases, textes, boutons…) ainsi que son image de fond. La classe `Theme`, qui contenait déjà les couleurs des pions, garde maintenant la liste des palettes disponibles et la palette courante, avec `getCurrent()` et `setCurrent()`. Les pages ne contiennent plus aucune couleur, elles lisent toutes la palette courante. Les couleurs ne sont ainsi écrites qu'à un seul endroit (principe DRY), et ajouter un thème revient à créer une nouvelle `Palette`, sans modifier les pages.

Chaque page possède une méthode `applyTheme()`, qui relit les couleurs de la palette courante et les applique à ses composants. La fenêtre possède aussi une méthode `applyTheme()`, qui appelle celle de chaque page. J'ai ajouté un écran de réglages, `SettingsPanel`, avec un bouton par thème. Un clic prévient le contrôleur avec `changeTheme(palette)`, qui change la palette courante puis demande à la fenêtre d'appliquer le thème à toutes les pages. Comme pour les autres écrans, la vue ne décide de rien et se contente de prévenir le contrôleur.

Chaque thème a aussi une image de fond. Plutôt que de dessiner cette image dans chaque page, j'ai créé la classe `BackgroundPanel`, qui la dessine dans sa méthode `paintComponent`. Toutes les pages héritent maintenant de `BackgroundPanel` au lieu d'hériter directement de `JPanel`. Le dessin du fond n'est écrit qu'une seule fois.

Les couleurs des pions, elles, ne dépendent pas du thème. Un joueur garde la même couleur quel que soit le thème choisi, pour ne pas perdre ses repères.

J'ai d'abord créé deux thèmes, « bois » et « nuit rétro », puis un troisième, « glacier », le 10/12. Ce système de thèmes n'est pas demandé par le sujet. Nous l'avons ajouté parce que la structure le permettait facilement une fois les couleurs regroupées. Le 02/12, j'ai aussi mis à jour les diagrammes de classes et écrit le guide d'installation, `INSTALL.md`.


> 09/12/2026 - 10/12/2026 : Mode Pacman

Le mode Pacman commence par un écran de placement des murs, `PlacementPanel`. Comme annoncé au rendu 1, cet écran réutilise le composant `BoardPanel`. Il possède sa propre instance du plateau, qui dessine la partie de la même façon que l'écran de jeu. Trois boutons permettent de choisir le placement des six murs, qui peut être fixe (la disposition des règles du jeu), aléatoire ou manuel. Ces boutons préviennent le contrôleur, qui demande au modèle de poser les murs correspondants.

L'écran de placement est lui aussi un observateur de la partie. Quand le contrôleur lance une partie Pacman, il abonne `PlacementPanel` à la partie, puis affiche cet écran. Chaque fois que les murs changent, le modèle prévient l'écran avec `onBoardUpdated()`, qui redessine le plateau et met à jour le compteur de murs. Le bouton « Démarrer » n'est actif que lorsque les six murs sont posés. Un clic sur ce bouton abonne l'écran de jeu à la même partie, puis l'affiche.

Le contrôleur doit savoir si l'on est en train de placer les murs, car un clic sur le plateau n'a pas le même effet. J'ai ajouté pour cela deux attributs booléens. `m_isPlacingWalls` indique que l'on est sur l'écran de placement, et un clic sur une case est alors ignoré. `m_isManualPlacement` indique que le placement manuel est choisi, car seul ce mode permet d'ajouter un mur par un clic. Dans les autres modes, les murs sont posés par les boutons. Le plateau a aussi reçu deux réglages, `setShowArrows` et `setShowPlacementPreview`, qui cachent les flèches de déplacement pendant le placement et n'affichent l'aperçu des murs qu'en placement manuel.

Au premier essai, le bouton « Démarrer » appelait la même méthode que le lancement de la partie, `startGame()`. Celle-ci créait une nouvelle partie, et les murs placés étaient perdus. J'ai donc séparé l'affichage de l'écran de jeu dans une méthode à part, `showGameScreen()`, appelée à la fin de `startGame()` en mode classique, et par le bouton « Démarrer » en mode Pacman.

Le mode Pacman compte cinq joueurs, Pacman et quatre fantômes, et les fiches ne tiennent plus dans les quatre coins du plateau. En mode Pacman, elles forment donc une rangée au-dessus du plateau, alors qu'en mode classique elles restent dans les coins. La méthode `getBoardConstraints()` choisit la place du plateau dans la grille de la page selon le mode. Les fiches de Pacman affichent aussi son nombre de vies et de pac-gommes mangées.

Sur le plateau, les pac-gommes sont dessinées par une nouvelle couche, `drawPacGums`, et Pacman et les fantômes sont représentés par des images au lieu de simples cercles. Les images sont rangées dans `Theme`, comme les couleurs, et le plateau les centre dans la case du joueur. Si une image ne peut pas être chargée, le plateau dessine un cercle de couleur à la place, pour que la partie reste jouable.

J'ai ensuite complété l'écran de fin de partie, `EndPanel`. À la fin de la partie, le modèle prévient l'écran de jeu avec `onGameOver`, qui demande au contrôleur d'afficher l'écran de fin. Sa méthode `showResult` affiche le vainqueur, et en mode Pacman deux cadres de score, avec d'un côté le nombre de pac-gommes mangées par Pacman et ses déplacements, et de l'autre le nombre de fois où les fantômes ont mangé Pacman. Ces cadres utilisent un nouveau composant réutilisable, `FramePanel`, qui dessine un cadre arrondi aux couleurs du thème. Le bouton « Rejouer » relance une partie avec les mêmes réglages, sans redémarrer l'application.

En récupérant le travail d'Alexis sur le mode Pacman, la fusion a cette fois provoqué un conflit dans `GamePanel`, que nous avions modifié tous les deux. J'ai utilisé l'outil de fusion d'IntelliJ et choisi « Accept Left » pour garder ma version du fichier. Cela a aussi supprimé l'appel à `endGame(winnerName)` qu'Alexis venait d'ajouter dans `onGameOver`, et le projet ne compilait plus. J'ai remis cet appel à la main. Depuis, je résous les conflits ligne par ligne au lieu d'accepter un côté entier.

Les tests ont aussi fait apparaître des problèmes d'affichage. La flèche de déplacement vers une case voisine d'un autre pion était cachée sous ce pion, car les flèches étaient dessinées avant les pions. J'ai inversé l'ordre des deux couches dans `paintComponent`, ce qui suit la logique du dessin par couches décrite au rendu 1. Le thème « glacier », très clair, a posé d'autres soucis. Les murs se voyaient à peine sur les couloirs, alors nous avons rendu les couloirs blancs, et les pac-gommes étaient presque invisibles sur les cases bleues, alors nous leur avons donné une couleur corail. L'image de fond de ce thème ne s'affichait pas non plus. Le fichier portait l'extension `.png`, mais c'était en réalité une image au format WebP, que `ImageIO` ne sait pas lire. Il a suffi de la convertir en vrai PNG.


> 11/12/2026 - 12/12/2026 : Corrections et nettoyage avant le rendu

Le 11/12, en rejouant contre l'ordinateur, j'ai remarqué que son coup était de nouveau joué instantanément, sans le délai. En cherchant, j'ai trouvé que la fin de la méthode `nextTurn()` contenait encore les lignes qui lançaient le coup de l'ordinateur, en plus du `Timer` du contrôleur. L'ordinateur jouait donc avant même que le délai commence. Nous avons supprimé ces lignes, et c'est maintenant uniquement le contrôleur qui déclenche le tour de l'ordinateur.

Avant le rendu, nous avons relu tout le code pour vérifier qu'il respectait nos conventions, comme le préfixe `m_` des attributs, les constantes en majuscules et les commentaires au format `/* ... */` dans la vue et le contrôleur. Nous avons supprimé les commentaires qui répétaient simplement le code, et corrigé ceux qui ne correspondaient plus à ce que fait le code après les nombreuses modifications du projet.

Cette relecture a fait apparaître un bug. L'attribut `m_isManualPlacement` n'était jamais remis à `false`. Après un placement manuel, un clic sur le plateau pouvait encore ajouter un mur dans les autres modes, ou lors de la partie Pacman suivante. Il est maintenant remis à `false` au lancement d'une partie Pacman et lors du choix du placement fixe ou aléatoire.

Nous avons aussi séparé le diagramme de classes en une version simplifiée et une version complète, comme expliqué dans la partie 2. Le diagramme unique du rendu 1 devenait difficile à lire avec toutes les classes ajoutées. Nous avons également déplacé toutes les relations en dehors des blocs de packages, car PlantUML créait sinon des classes en double et des packages vides.

> 12/12/2026 - 13/12/2026 : Un observateur plus précis

Lors de son passage du 10/12, notre enseignant nous a fait remarquer que notre patron Observer n'était pas assez précis. Le modèle n'envoyait qu'une seule notification, `onBoardUpdated()`, quel que soit le changement. L'écran de jeu ne savait donc pas ce qui avait changé, et il redessinait tout le plateau et toutes les fiches après chaque coup. J'ai repris ce point sur une branche à part, `observer`, pour ne pas risquer de casser la version qui fonctionnait.

J'ai d'abord ajouté trois notifications à l'interface `GameObserver`. `onPawnMoved(player)` est envoyée quand un pion se déplace, `onWallPlaced(wall)` quand un mur est posé, et `onTurnChanged(previous, current)` quand le tour passe au joueur suivant. Un coup correspond donc maintenant à deux événements distincts, le coup lui-même puis le changement de tour. Le changement de tour arrive après un déplacement comme après un mur, et il est envoyé une seule fois, à la fin de la méthode `nextTurn()` de `Game`, au lieu d'être répété dans chaque type de coup.

Les paramètres de ces méthodes contiennent ce dont la vue a besoin. `onTurnChanged` reçoit l'ancien joueur, car après le changement de tour le modèle ne sait plus qui jouait juste avant. `onWallPlaced` reçoit le mur avec son propriétaire, pour que la vue sache quelle fiche mettre à jour. J'avais d'abord donné à `onPawnMoved` la case de départ et la case d'arrivée du pion, en pensant redessiner seulement ces deux cases. Une inspection d'IntelliJ m'a montré qu'aucun observateur ne s'en servait, alors je les ai retirées pour ne garder que le joueur.

Nous avons gardé `onBoardUpdated()` pour les cas où beaucoup de choses changent d'un coup, comme le placement des murs du mode Pacman ou le retour de tous les pions à leur départ quand Pacman est mangé. Dans ces cas-là, tout redessiner est normal.

Côté vue, l'écran de jeu ne rafraîchit plus que les fiches concernées. Une petite méthode, `getPlayerPanel`, retrouve la fiche d'un joueur, car les fiches sont créées dans le même ordre que les joueurs. Après un déplacement, seule la fiche du joueur qui a bougé est rafraîchie, et au changement de tour, seules les fiches de l'ancien et du nouveau joueur le sont. L'écran de placement n'utilise pas ces nouvelles notifications, puisqu'aucun pion ne bouge pendant le placement. Ses méthodes restent vides, avec un commentaire qui l'explique.

Le plateau posait le même problème. À chaque appel de `repaint()`, même pour un simple mouvement de souris, il redessinait le cadre, le plateau et toutes les cases, alors qu'ils ne changent jamais pendant une partie. J'ai donc séparé le dessin en deux. Le décor (cadre, plateau, cases et murs) est dessiné une seule fois dans une image en mémoire, une `BufferedImage`, par la méthode `updateBackground()`. `paintComponent` colle ensuite cette image, puis ne dessine que ce qui bouge, comme les pions, les flèches et la ligne d'arrivée. L'image est de type `TYPE_INT_ARGB`, avec un canal de transparence, pour que les coins arrondis et la zone d'arrivée laissent voir ce qui est dessiné dessous.

Le décor n'est reconstruit que lorsqu'il change vraiment, c'est-à-dire pour une nouvelle partie, un changement de thème ou un nouveau mur. C'est là que les notifications précises sont utiles, car l'écran de jeu reconstruit le décor dans `onWallPlaced`, mais pas dans `onPawnMoved`. Avec une seule notification, il aurait fallu le reconstruire à chaque coup. En préparant ce changement, j'ai aussi remarqué que `drawFrame` utilisait la taille du panneau à l'écran. Or, au moment où l'image est construite pour une nouvelle partie, Swing n'a pas encore redimensionné le panneau. J'ai donc ajouté une méthode `getTotalPixels()`, qui calcule la taille du plateau à partir de la grille.

Le 13/12, la même inspection a relevé plusieurs méthodes jamais appelées, comme `resetGame`, `isFinished`, `getWinner` et `getRemainingSteps` dans `Game`, `clear` et `hasPacGum` dans `Board`, et `setStrategy` dans `BotPlayer`. Nous les avons supprimées du code et des diagrammes, pour ne garder que ce qui sert vraiment.

Nous avons profité de ce nettoyage pour corriger plusieurs petits défauts de conception. Les méthodes `notify…` de `Game` sont devenues privées, pour qu'aucune autre classe ne puisse envoyer une fausse notification. `getPlayers()` renvoie maintenant une liste en lecture seule, et `Game` demande au plateau de vider ses murs avec `clearWalls()` au lieu de vider lui-même sa liste. Le nombre de murs du mode Pacman, écrit à trois endroits, est devenu une seule constante, `PACMAN_WALL_COUNT`. Nous avons aussi ajouté `removeObserver`, pour que l'écran de placement arrête d'observer la partie une fois celle-ci lancée. La méthode `createButton`, copiée dans trois écrans, n'est plus écrite qu'une fois dans `BackgroundPanel`. Celles de l'accueil et de l'écran de fin sont restées à part, car leurs boutons sont trop différents.


> 15/12/2026 : Vérification avant le rendu

Avant de rendre le projet, nous avons vérifié l'ensemble du dépôt : l'installation depuis un dépôt neuf en suivant `INSTALL.md`, la cohérence entre l'UML et le code, et le contenu des rapports. Cette vérification a fait apparaître un vrai bug, rare mais bloquant. Si le joueur suivant ne pouvait ni déplacer son pion ni poser de mur, par exemple à quatre joueurs quand toutes les cases voisines de son pion sont occupées, ou en mode Pacman quand un fantôme est coincé, la partie restait bloquée sur lui. Nous l'avons découvert en simulant plusieurs centaines de parties jouées au hasard. `nextTurn()` passe maintenant au joueur suivant tant que le joueur courant ne peut rien faire, au plus une fois autour de la table, et le changement de tour n'est annoncé qu'une seule fois, avec le bon joueur précédent et le bon joueur courant.

La vérification a aussi montré que la méthode `togglePacmanPlacementWall` ne faisait qu'ajouter un mur, alors que son nom laissait croire qu'elle pouvait aussi en retirer. Nous l'avons renommée `addPacmanPlacementWall`, et nous avons corrigé les commentaires qui en parlaient.



### 5. Conclusion

Le jeu est maintenant terminé, avec toutes les fonctionnalités du sujet et des thèmes en plus. Les choix faits au rendu 1 nous ont bien aidés, en particulier les murs par point d'ancrage et le plateau réutilisable, qui ont servi pour le mode Pacman sans rien réécrire.

Nous avons aussi fait des erreurs, souvent découvertes en jouant, comme l'ordinateur qui jouait trop vite ou le bouton « Démarrer » qui effaçait les murs. Les corriger nous a obligés à nous demander à chaque fois quelle partie du code devait s'en occuper, entre le modèle, la vue et le contrôleur.

Le travail en binôme par couche a bien marché. Chacun avançait sur sa partie, et nous fusionnions souvent pour vérifier que tout fonctionnait ensemble, même si une fusion mal faite nous a coûté un peu de temps.