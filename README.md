# 📦 OBF-Utilities — Mod client Fabric 1.20.1

> Développé par **OneBlockFrance**
> 🔗 GitHub : https://github.com/HamtaBot/OBF-Utilities

Tout se règle depuis le menu de config (`O` en jeu). Le bouton « Organiser », en bas du menu, permet de ranger les catégories dans l'ordre de ton choix.

---

## 🖥️ HUD de session
Tes stats en temps réel, directement à l'écran :

- **Blocs posés** : session, total serveur et blocs/sec
- **Blocs minés** : session, total serveur et blocs/sec
- **Mobs tués** : session, total serveur et mobs/sec, stacks de mobs compris
- **Blocs suivis** : compte n'importe quel bloc précis, posé ou miné, avec son icône
- **Durée de session** affichée en haut du HUD
- Option pour **garder la session** après un redémarrage du jeu

Les totaux serveur sont récupérés automatiquement à la connexion, sans polluer le chat. Un bouton permet de les actualiser (une fois toutes les 15 min).

> Le HUD se déplace à la souris et se redimensionne par le coin en bas à droite. Il s'aimante aux bords et au centre de l'écran, et garde sa place quand tu changes la taille de la fenêtre.

## 🎒 HUD Inventaire
Ton inventaire affiché à l'écran en temps réel, sans avoir à l'ouvrir :

- Les 27 slots de l'inventaire, avec quantités et durabilité
- **Hotbar** affichable ou non en dessous
- **Opacité réglable** : opaque dans le style du mod, ou transparent pour ne voir que les items
- **Taille réglable** de 50 % à 200 %
- Déplaçable à la souris comme le reste du HUD

## ⏰ Publicité
- Enregistre jusqu'à 10 pubs dans le mod, choisis celle à envoyer et envoie-la en un clic
- Détecte `[i]` ou `[item]` dans tes messages et lance un compte à rebours de 15 min
- Message à l'écran quand tu peux renvoyer ta pub

## 💤 AFK Timer
- Compte le temps passé dans ta zone AFK : il démarre quand tu y entres et s'arrête quand tu en sors
- **Tu définis toi-même la zone** : place-toi sur deux coins opposés et clique sur « Ma position »
- Bouton de réinitialisation
- Option pour garder le temps après un redémarrage du jeu

## ⏱️ Timers
- Jusqu'à 10 timers : comptes à rebours ou chronomètres
- Title et son à la fin d'un compte à rebours
- Basés sur l'heure réelle : un compte à rebours continue même jeu fermé (pratique pour les votes)
- Affichables à l'écran, déplaçables et redimensionnables

## 🎯 Objectifs
- Jusqu'à 10 objectifs : blocs à casser, blocs à poser ou mobs à tuer, avec un bloc précis ou tous les blocs
- Comptés comme les stats du HUD (stacks de mobs compris) et **sauvegardés** d'une session à l'autre
- Mêmes cartes que les quêtes : barre, chiffres et pourcentage, déplaçables et redimensionnables
- Chaque barre au choix en **compteur** (x % atteints) ou en **décompte** (il reste x %)
- **Temps restant estimé** selon ton rythme récent, affiché sur les cartes (désactivé par défaut)
- Title et son quand un objectif est atteint : sa carte disparaît de l'écran et il reste dans la liste, prêt à être relancé

## 🎁 Kits
- Prévient quand un kit du `/kit` est disponible, avec un **message à l'écran** (désactivable)
- Les cooldowns sont **sauvegardés en heure réelle** : ils restent justes après avoir fermé et relancé le jeu
- Bouton **Calculer les cooldowns** : ouvre le `/kit`, lit le temps restant de chaque kit et le referme (à faire la première fois)
- Chaque kit récupéré remet son compteur à zéro, qu'il soit pris dans le menu ou avec `/cmi kit`
- **Kit All** est aussi détecté : les nouveaux cooldowns sont relus directement dans le menu
- Compatible avec le `/kit` du serveur **Survie** : ses kits ont leurs propres cooldowns, et le HUD affiche ceux du serveur dont le `/kit` a été ouvert en dernier
- **HUD compact** des kits et de leur temps restant, déplaçable et redimensionnable comme le reste du HUD. Chaque kit peut y être affiché ou caché depuis la config

## 🏷️ Grades
- Suit les grades du `/grade` sur **OneBlock** et **Survie** : temporaires (achetés en monnaie, 30 jours) ou **permanents** (achetés en tokens)
- L'expiration est **sauvegardée en heure réelle** et relue à chaque ouverture du `/grade`, y compris juste après un achat
- Bouton **Lire mes grades** : ouvre le `/grade`, lit tes grades et le referme (à faire la première fois)
- **Message à l'écran** 24h avant la fin d'un grade temporaire, puis quand il a expiré (désactivable)
- **HUD compact** des grades actifs et de leur temps restant, déplaçable et redimensionnable

## 📊 Infos à l'écran
Remplace les barres du haut de l'écran par des cartes aux couleurs du mod. Chaque option est désactivée par défaut, la barre d'origine n'est masquée que quand l'option est activée et reste lue en continu.
- **Barres de jobs** : niveau, XP, gain et pourcentage, avec une icône et une couleur par job (Chasseur, Farmeur, PoseurBlocs, Mineur, Bûcheron, Pêcheur). Deux jobs montés en même temps donnent deux cartes
- **Barres de compétences** (Survie) : le nom du skill est lu dans la barre, niveau, XP (`12k` compris) et gain, et « MAX » au niveau maximum
- **Barres de quêtes** : la progression de chaque quête, côte à côte quand plusieurs avancent en même temps
- **Barres d'infos** : argent, mobcoins, vote party, tokens, île ou claim regroupés dans une carte, avec les icônes du resource pack. Chaque info peut être masquée, séparément sur chaque serveur
- Taille, opacité du fond et position réglables pour chaque bloc. Les blocs ne se chevauchent jamais : un bloc qui grandit pousse le suivant
- Les barres non remplacées (boss, événements...) descendent sous les blocs tant qu'elles les chevaucheraient, puis reprennent leur place
- Petite animation de fondu quand une barre disparaît
- Bouton **Copier le texte brut des barres** pour signaler un affichage incorrect

## ⛏️ AutoTool
Prend automatiquement le meilleur outil de ta hotbar selon le bloc visé, et ton arme quand tu frappes un mob.
- Pioche, pelle, hache, houe, cisailles et épée, chacune activable séparément
- Option pour ignorer les outils à 10 de durabilité ou moins
- Très réactif, pensé pour le OneBlock

## 🚀 Optimisations
- **Cacher l'équipement** des autres joueurs : armure, objets en main et en seconde main, et ce qu'ils portent sur la tête (le tien reste visible)
- **Cacher les cadres** sans cacher l'objet ou la carte qu'ils contiennent
- **Désactiver toutes les particules**
- **Couper l'animation d'ouverture** des coffres, coffres de l'Ender et shulker boxes
- **Cacher le mob qui tourne** dans les spawners
- **Réduire l'objet en main** en vue à la première personne, de taille normale jusqu'à invisible

## 🌀 Macro Warps
- À chaque connexion, le mod récupère la liste des `/warp` du serveur
- Assigne une touche du clavier à n'importe quel warp : un appui et tu es téléporté
- Aucune touche assignée par défaut
- Les warps supprimés du serveur disparaissent de la liste avec leur touche, les autres gardent la leur après un redémarrage

## 📥 Unité stockage
- Bouton **Tout déposer** : dépose dans l'unité tous les objets de ton inventaire identiques au bloc qu'elle contient
- Bouton **Tout prendre** : prend des stacks jusqu'à remplir ton inventaire
- Un clic par tick : l'inventaire se remplit ou se vide en quelques secondes
- Chaque bouton s'active ou se désactive dans la config

## 🌑 Blocs sombres
- Applique une texture sombre aux blocs de ton choix, plus reposante pour les yeux
- Fonctionne partout, icônes de l'inventaire comprises, et avec Sodium

## ☀️ Visuel
- **FullBright** : vision nocturne côté client
- **Couleurs du mod** réglables, avec une **pipette** pour prendre une couleur à l'écran et des boutons pour copier ou coller son code
- **Overlays**, déplaçables chacun à la souris :
  - FPS en couleur (vert ≥ 60, jaune ≥ 30, rouge < 30)
  - Coordonnées X/Y/Z et direction (N/S/E/O)
  - RAM utilisée / allouée avec une jauge

## 📍 Waypoints
- Marqueurs dans le monde avec nom et couleur, visibles à travers les blocs jusqu'à 1000 blocs
- Un affichage par dimension (Overworld, Nether, End)
- Activables un par un, ou tous d'un coup avec le bouton « Tout activer / Tout désactiver »
- **Partage en un clic** : le bouton « Partager » copie le waypoint, colle-le dans le chat et les autres joueurs qui ont le mod l'importent en cliquant dessus

## 🎮 Contrôles
- **Double appui pour jeter** : évite de drop un objet par erreur
- **Remplacer le clic gauche ou droit** par une touche du clavier, directement depuis le mod (plus besoin de changer la touche dans les paramètres)

## 💬 Discord
- Affiche sur ton profil que tu joues sur **oneblockfrance.fr** avec OBF Utilities, avec le logo du serveur
- Activé par défaut, se désactive dans la config

## 🔔 Mises à jour
- Message dans le chat quand une nouvelle version est sortie, avec un lien pour la télécharger
- Vérifié une fois par lancement du jeu, se désactive dans la page HUD

---

## ⌨️ Touches par défaut

| Touche | Action |
|---|---|
| `K` | Afficher / cacher le HUD |
| `O` | Ouvrir la configuration |
| `N` | Créer un waypoint |
| `G` | Ouvrir les waypoints |

*Modifiables dans Options → Contrôles → Touches, catégorie OBF Utilities.*

---

## Installation

1. Installe [Fabric Loader](https://fabricmc.net/use/installer/) pour Minecraft 1.20.1
2. Télécharge [Fabric API](https://modrinth.com/mod/fabric-api/versions?g=1.20.1) pour 1.20.1
3. Copie le `.jar` d'OBF-Utilities **et** celui de Fabric API dans `.minecraft/mods/`
4. Lance Minecraft avec le profil **Fabric 1.20.1**

### Prérequis
- **Minecraft 1.20.1**
- **Fabric Loader 0.15.0** ou plus récent
- **Fabric API** pour 1.20.1
- **Java 17** ou plus récent

### Compatibilité
- Fonctionne avec les launchers qui acceptent les mods Fabric (launcher officiel, Prism, MultiMC, Modrinth, Feather...)
- **Lunar Client n'est pas compatible** : il n'accepte pas les mods Fabric ajoutés à la main

---

## Compiler

**Windows :**
```cmd
gradlew.bat build
```

**Linux / macOS :**
```bash
chmod +x gradlew
./gradlew build
```

Le `.jar` se trouve ensuite dans `build/libs/`.

**Publier une version :** mets `mod_version` à jour dans `gradle.properties`, pousse le commit, puis pousse un tag du même numéro. GitHub compile le mod et crée la release avec le `.jar`, et le message du tag devient le texte de la release :
```bash
git tag -a 4.0.8 -m "Texte de la release"
git push origin 4.0.8
```

---

## Fichiers créés

| Fichier | Contenu |
|---|---|
| `config/obfutilities.json` | Configuration du mod (options, blocs suivis, timers, objectifs, zone AFK, touches des warps...) |
| `config/obfutilities_waypoints.json` | Waypoints |
| `config/obfutilities_session.json` | Session sauvegardée (si « Garder la session » est activé) |
| `config/obfutilities_afk.json` | Temps AFK sauvegardé (si l'option est activée) |
| `config/obfutilities_kits.json` | Cooldowns des kits (OneBlock et Survie) |
| `config/obfutilities_grades.json` | Grades suivis et leur date d'expiration |
| `obfutilities_hud_pos.properties` | Position du HUD |

---

## Licence

© HamtaBot, tous droits réservés. Le code est public pour que chacun puisse vérifier ce que fait le mod, mais il est **interdit de le vendre, de le redistribuer ou d'en publier une version modifiée**. Les pull requests sont les bienvenues. Détails dans [LICENSE](LICENSE).

Le seul téléchargement officiel, et gratuit, est la [page des releases](https://github.com/HamtaBot/OBF-Utilities/releases).
