<!-- |-------------------------------------------------------------------------------------------| -->
<!-- |                                          HEADER                                           | -->
<!-- |-------------------------------------------------------------------------------------------| -->
<h1 align="left">Installation du projet Quoridor : </h1>

<p align="justify">
Ce document explique comment récupérer, compiler et lancer le jeu Quoridor, développé en Java avec une interface Swing. Le jeu peut être lancé depuis IntelliJ IDEA ou directement en ligne de commande.
</p>

<!-- |-------------------------------------------------------------------------------------------| -->
<!-- |                                         PRÉREQUIS                                         | -->
<!-- |-------------------------------------------------------------------------------------------| -->
## Les prérequis :

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white&style=for-the-badge) ![Swing](https://img.shields.io/badge/Swing-interface-5382A1?style=for-the-badge) ![IntelliJ IDEA](https://img.shields.io/badge/IntelliJ%20IDEA-000000?logo=intellijidea&logoColor=white&style=for-the-badge) ![Git](https://img.shields.io/badge/Git-F05032?logo=git&logoColor=white&style=for-the-badge)

<p align="justify">
Il faut un <b>JDK 21</b>, la version avec laquelle le projet a été développé et testé. Pour vérifier la version installée :
</p>

```bash
java -version
javac -version
```

<p align="justify">
Aucune bibliothèque externe n'est nécessaire : le jeu utilise uniquement la bibliothèque standard de Java.
</p>
<br>

<!-- |-------------------------------------------------------------------------------------------| -->
<!-- |                                    RÉCUPÉRER LE PROJET                                    | -->
<!-- |-------------------------------------------------------------------------------------------| -->
## Récupérer le projet :

```bash
git clone https://git.unistra.fr/peignier-danree/a31-quoridor.git
cd a31-quoridor
git checkout rendu2
```
<br>

<!-- |-------------------------------------------------------------------------------------------| -->
<!-- |                                   LANCER AVEC INTELLIJ                                    | -->
<!-- |-------------------------------------------------------------------------------------------| -->
## Lancer le projet avec IntelliJ IDEA :

<p align="justify">
Pour lancer le projet avec IntelliJ IDEA, il faut suivre les étapes suivantes :<br><br>
<b>Étape n°1 :</b> Ouvrir le dossier <code>a31-quoridor</code> avec le menu <b>File</b>, puis <b>Open</b>.<br>
<b>Étape n°2 :</b> Vérifier que le dossier <code>src</code> est marqué comme dossier source. Pour cela, on fait un clic droit sur <code>src</code>, puis on choisit <b>Mark Directory as</b> et <b>Sources Root</b>.<br>
<b>Étape n°3 :</b> Vérifier que le projet utilise un JDK 21. Pour cela, on va dans le menu <b>File</b>, puis <b>Project Structure</b>, puis <b>Project</b>, et on regarde le champ <b>SDK</b>.<br>
<b>Étape n°4 :</b> Ouvrir le fichier <code>src/quoridor/Main.java</code>, puis lancer le programme avec la flèche verte à côté de la méthode <code>main</code>.
</p>
<br>

<!-- |-------------------------------------------------------------------------------------------| -->
<!-- |                                LANCER EN LIGNE DE COMMANDE                                | -->
<!-- |-------------------------------------------------------------------------------------------| -->
## Compiler et lancer le projet en ligne de commande :

<p align="justify">
Les commandes sont à lancer depuis la racine du projet, c'est-à-dire le dossier <code>a31-quoridor</code>. Les fichiers compilés sont placés dans un dossier <code>out</code>. Les images des thèmes doivent être copiées à côté des classes compilées, sinon les pages s'affichent sans image de fond.
</p>

**Linux et macOS :**

```bash
# Compiler tous les fichiers Java dans le dossier out
javac -encoding UTF-8 -d out $(find src -name "*.java")

# Copier les images des thèmes à côté des classes compilées
cp -r src/images out/

# Lancer le jeu
java -cp out quoridor.Main
```