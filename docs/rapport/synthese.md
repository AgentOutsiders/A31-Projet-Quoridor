## Synthèse du rendu 2

**Binôme :** Maxime Peignier, Alexis Danrée <br>
**Projet :** A31 Quoridor

Ce fichier résume l'évolution de la conception depuis le rendu 1. Le détail de chaque choix est expliqué dans `docs/rapport/rapport2/rapport2.md`.


### Ce qui a changé depuis le rendu 1

Depuis le rendu 1, le jeu est devenu complet. Le joueur-ordinateur existe maintenant, avec deux stratégies choisies selon la difficulté, et un court délai avant chaque coup pour que le joueur humain le voie. Le mode Pacman est entièrement codé, avec son écran de placement des murs. L'interface est terminée. Les murs se posent par un clic avec un aperçu sous la souris, chaque joueur a sa fiche, un écran de fin permet de rejouer, et Pacman et les fantômes sont représentés par des images. Les couleurs ne sont plus écrites dans chaque page, mais regroupées dans des palettes, ce qui permet de choisir entre trois thèmes. Le patron Observer envoie maintenant des notifications précises, et le diagramme de classes existe en deux versions, une simplifiée et une complète.


### Les choix qui ont tenu

Plusieurs choix du rendu 1 ont tenu jusqu'au bout. Les murs repérés par un point d'ancrage et une orientation ont servi sans modification pour la pose par un clic, l'aperçu, la vérification des chevauchements et le placement des murs Pacman. Le plateau, `BoardPanel`, ne dépend que du modèle, et il a pu être réutilisé sur l'écran de placement avec seulement deux réglages en plus. Le patron Strategy, prévu dans le diagramme du rendu 1, nous a permis d'ajouter les deux niveaux de l'ordinateur sans modifier `BotPlayer`. Le patron Observer nous a permis d'ajouter les fiches des joueurs, l'écran de placement et l'écran de fin sans que le modèle connaisse la vue. Grâce à la fenêtre unique et à son `CardLayout`, chaque nouvel écran n'a demandé qu'une constante et une ligne de code.


### Les choix que nous avons corrigés

Nous avons aussi dû revenir sur certains choix. Les couleurs étaient écrites dans chaque page, ce qui répétait les mêmes valeurs et empêchait de changer de thème. Nous les avons regroupées dans `Palette` et `Theme`. Le coup de l'ordinateur était lancé directement par le modèle et joué instantanément, si bien que le joueur humain ne le voyait pas. C'est maintenant le contrôleur qui décide quand l'ordinateur joue, avec un `Timer`. La fin de partie, affichée seulement dans la console au rendu 1, s'affiche maintenant sur un écran de fin. Le bouton « Démarrer » de l'écran de placement recréait la partie et effaçait les murs posés, alors nous avons séparé l'affichage de l'écran de jeu dans la méthode `showGameScreen()`. Les murs du mode Pacman, annoncés fixes au rendu 1, peuvent maintenant être fixes, aléatoires ou placés à la main. La méthode `resetGame()`, prévue pour recommencer une partie, n'a jamais servi, car le bouton « Rejouer » crée une nouvelle partie avec les mêmes réglages, ce qui est plus simple et évite d'oublier de remettre une donnée à zéro. Nous l'avons donc supprimée du code et du diagramme. De la même façon, la méthode `setStrategy` de `BotPlayer`, annoncée au rendu 1 pour changer de niveau en cours de partie, n'a jamais servi, puisque la stratégie est choisie une fois pour toutes à la création de la partie. Nous l'avons supprimée, ce qui ne change rien au patron Strategy, la stratégie étant toujours fournie à `BotPlayer` par son constructeur.

Le patron Observer n'envoyait qu'une seule notification, si bien que l'écran de jeu redessinait tout après chaque changement. Nous l'avons remplacé par des notifications précises (pion déplacé, mur posé, changement de tour), et seules les fiches concernées sont rafraîchies. Le décor du plateau est maintenant dessiné une seule fois dans une image, puis reconstruit seulement quand un mur est posé en mode classique. Une inspection du code nous a aussi permis de supprimer les méthodes jamais appelées et de corriger plusieurs petits défauts d'encapsulation et de répétition.


### Ce que nous n'avons pas fait

Plusieurs points auraient pu être améliorés avec plus de temps. Nous avons choisi de garder une seule classe `Game` pour les deux modes, ce qui évite de multiplier les classes et les tests de type dans la vue. Ce choix a un prix, car des tests sur le mode de jeu se retrouvent dans plusieurs classes, y compris dans la vue. Séparer les règles de chaque mode dans deux classes, comme nous l'avons fait pour l'ordinateur avec le patron Strategy, aurait supprimé ces tests, mais ce changement touchait tout le modèle à quelques jours du rendu, et nous avons préféré ne pas prendre ce risque. En mode Pacman, chaque déplacement utilise encore `onBoardUpdated()` et reconstruit donc le décor, alors que les murs ne changent plus pendant la partie. Pour finir, le délai permet de voir que l'ordinateur a joué, mais son dernier coup n'est pas mis en évidence sur le plateau.