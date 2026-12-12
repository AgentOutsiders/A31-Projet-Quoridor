## Synthèse du rendu 2

**Binôme :** Maxime Peignier, Alexis Danrée <br>
**Projet :** A31 Quoridor

Ce fichier résume l'évolution de la conception depuis le rendu 1. Le détail de chaque choix est expliqué dans rapport2.md.


### Ce qui a changé depuis le rendu 1

Depuis le rendu 1, le jeu est devenu complet. Le joueur-ordinateur existe maintenant, avec deux stratégies choisies selon la difficulté, et un court délai avant chaque coup pour que le joueur humain le voie. Le mode Pacman est entièrement codé, avec son écran de placement des murs. L'interface est terminée : les murs se posent par un clic avec un aperçu sous la souris, chaque joueur a sa fiche, un écran de fin permet de rejouer, et Pacman et les fantômes sont représentés par des images. Les couleurs ne sont plus écrites dans chaque page, mais regroupées dans des palettes, ce qui permet de choisir entre trois thèmes. Enfin, le diagramme de classes existe en deux versions, une simplifiée et une complète.


### Les choix qui ont tenu

Plusieurs choix du rendu 1 ont tenu jusqu'au bout. Les murs repérés par un point d'ancrage et une orientation ont servi sans modification pour la pose par un clic, l'aperçu, la vérification des chevauchements et le placement des murs Pacman. Le plateau, `BoardPanel`, ne dépend que du modèle : il a pu être réutilisé sur l'écran de placement avec seulement deux réglages en plus. Le patron Strategy, prévu dans le diagramme du rendu 1, nous a permis d'ajouter les deux niveaux de l'ordinateur sans modifier `BotPlayer`. Le patron Observer nous a permis d'ajouter les fiches des joueurs, l'écran de placement et l'écran de fin sans que le modèle connaisse la vue. Enfin, grâce à la fenêtre unique et à son `CardLayout`, chaque nouvel écran n'a demandé qu'une constante et une ligne de code.


### Les choix que nous avons corrigés

Nous avons aussi dû revenir sur certains choix. Les couleurs étaient écrites dans chaque page, ce qui répétait les mêmes valeurs et empêchait de changer de thème : nous les avons regroupées dans `Palette` et `Theme`. Le coup de l'ordinateur était lancé directement par le modèle et joué instantanément, si bien que le joueur humain ne le voyait pas : c'est maintenant le contrôleur qui décide quand l'ordinateur joue, avec un `Timer`. La fin de partie, affichée seulement dans la console au rendu 1, s'affiche maintenant sur un écran de fin. Le bouton « Démarrer » de l'écran de placement recréait la partie et effaçait les murs posés : nous avons séparé l'affichage de l'écran de jeu dans la méthode `showGameScreen()`. Les murs du mode Pacman, annoncés fixes au rendu 1, peuvent maintenant être fixes, aléatoires ou placés à la main. Enfin, la méthode `resetGame()`, prévue pour recommencer une partie, n'a pas servi : le bouton « Rejouer » crée une nouvelle partie avec les mêmes réglages, ce qui est plus simple et évite d'oublier de remettre une donnée à zéro.


### Ce que nous n'avons pas fait

Le patron Observer reste trop général. Le modèle n'envoie qu'une seule notification, `onBoardUpdated()`, et l'écran de jeu redessine tout le plateau et toutes les fiches après chaque changement. Il aurait fallu des notifications plus précises, par exemple pour un pion déplacé, un mur posé ou un changement de tour, afin de ne mettre à jour que ce qui a changé. Nous avons préféré terminer d'abord toutes les fonctionnalités et vérifier qu'elles fonctionnaient ensemble, car ce changement touche à la fois le modèle, la vue et le contrôleur. De même, le délai permet de voir que l'ordinateur a joué, mais son dernier coup n'est pas mis en évidence sur le plateau.