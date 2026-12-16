# Tripy : journal de voyage

Application Android de journal de voyage, réalisée pour la soutenance de développement Android (Kotlin et Jetpack Compose).

On y découvre les pays du monde, on tient une liste de pays à visiter, on note ses voyages dans un journal et on suit sa progression (pays visités, XP, grades).

**Équipe** : à compléter (noms et rôles).

## Fonctionnalités

| Écran | Ce qu'on peut faire | État |
|---|---|---|
| Connexion | Créer un compte local ou se connecter. La session est gardée au redémarrage. | ✅ |
| Explorer | Pays du jour, recherche (insensible aux accents), filtres par continent, badge « Visité ». | ✅ |
| Fiche pays | Drapeau, capitale, langues, monnaie, continent, résumé Wikipedia. Marquer le pays visité ou à visiter. | ✅ |
| Bucket list | Pays à visiter classés par priorité (haute, moyenne, basse), « Marquer comme visité » avec annulation. | ✅ |
| Mes voyages | Liste des voyages, création d'un voyage, étoile pour mettre jusqu'à 3 voyages en vitrine. | ✅ |
| Journal du voyage | Onglet Journal : entrées datées. Onglet Lieux : carte Google Maps (épingles par type, ajout par appui long) et liste filtrable (lieux, restaurants, activités). | ✅ |
| Statistiques | Pays visités, voyages, pays à visiter, part du monde découverte, répartition par continent. | ✅ |
| Profil | Pseudo modifiable, XP et grade (calculés, jamais stockés), vitrine des voyages favoris, déconnexion. | ✅ |

L'application fonctionne **hors ligne** une fois les pays chargés une première fois. Elle suit le **mode clair ou sombre** du téléphone.

## Installation

Prérequis : **Android Studio** (récent, il fournit le JDK) et un émulateur ou un téléphone Android 10 ou plus (API 29).

1. Cloner le dépôt :
   ```sh
   git clone https://github.com/zerck0/tripy.git
   ```
2. Ouvrir le dossier dans Android Studio et laisser Gradle se synchroniser.
3. Ajouter les clés d'API dans le fichier `local.properties` à la racine (créé par Android Studio, **ignoré par Git**) :
   ```properties
   RESTCOUNTRIES_API_KEY=votre_cle
   MAPS_API_KEY=votre_cle_google_maps
   ```
   - La clé REST Countries s'obtient gratuitement sur [restcountries.com](https://restcountries.com). Sans clé, l'écran Explorer affiche « Clé REST Countries manquante ».
   - La clé Google Maps se crée dans la [Google Cloud Console](https://console.cloud.google.com/apis/credentials) avec l'API « Maps SDK for Android » activée, restreinte au package `com.example.tripy` et à l'empreinte SHA-1 de la machine. Sans clé, la carte reste grise mais la liste des lieux fonctionne.

Les clés ne sont jamais dans le dépôt : Gradle les lit dans `local.properties` et les injecte dans `BuildConfig` à la compilation.

## Lancement

Dans Android Studio : choisir l'émulateur puis ▶ Run.

En ligne de commande (avec le JDK d'Android Studio) :

```sh
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"   # macOS
./gradlew installDebug             # installe l'app sur l'émulateur ouvert
```

## Tests et couverture

```sh
./gradlew testDebugUnitTest        # tests unitaires
./gradlew jacocoTestReport         # tests + rapport de couverture
```

Le rapport s'ouvre dans `app/build/reports/jacoco/jacocoTestReport/html/index.html`.

- Les tests portent sur les **ViewModels**, les **use cases** (règles métier) et les **repositories**, avec JUnit, Mockito (mockito-kotlin) et `kotlinx-coroutines-test`.
- La couverture mesurée est de **89 % des lignes** au 16/12/2026 (objectif : 50 %).
- Sont exclus du calcul le code **généré** par Hilt et Room, et l'**UI Compose** (écrans, formulaires, composants, thème, navigation). Les écrans ne peuvent pas être lancés par des tests unitaires JUnit (il faudrait des tests instrumentés sur émulateur), et le sujet demande de tester la logique : ViewModels, repositories, fonctions critiques.

## Architecture

MVVM en couches, sur le modèle du projet du cours, avec **Hilt** pour l'injection de dépendances :

```
UI (Compose)  →  ViewModel  →  use cases  →  repository (interface)  →  Room + API
```

```
com.example.tripy
├── domain/       modèles purs, interfaces des repositories, use cases (règles métier)
├── data/         local (Room), remote (Retrofit), implémentations des repositories
├── di/           modules Hilt
├── navigation/   routes, NavHost, barre du bas
└── ui/           un dossier par écran (Route, Screen, ViewModel), composants, thème
```

- **Room est la source de vérité** : les écrans observent toujours la base (Flow). Les repositories la mettent à jour depuis les API. Hors ligne, l'app utilise ce qui est en base. En cas d'erreur réseau, un message et un bouton « Réessayer » s'affichent.
- Chaque ViewModel expose un `StateFlow` d'état d'écran. Les écrans sont sans état (state hoisting) : ils reçoivent l'état et des lambdas, ce qui permet les `@Preview` en clair et en sombre.
- Les erreurs sont typées (réseau, clé refusée, serveur) et traduites en messages en français.

## Choix techniques

| Besoin | Choix | Pourquoi |
|---|---|---|
| UI | Jetpack Compose, Material 3 | Imposé. Aucun layout XML. Thème clair et sombre tiré des maquettes. |
| Injection | Hilt | Remplace les factories de ViewModel écrites à la main. |
| Asynchrone | Coroutines et Flow | Room et Retrofit les gèrent directement. |
| Réseau | **Retrofit** + Gson + OkHttp | Bibliothèque vue en cours (pas citée dans le sujet). |
| Base locale | Room | Cache des pays et données de l'utilisateur, mode hors ligne. |
| Session | DataStore | Garde l'utilisateur connecté entre deux lancements. |
| Images | Coil | Chargement et cache des drapeaux. |
| Carte | Maps Compose (Google Maps) | Carte des lieux en Compose, sans vue XML. |
| Couverture | **JaCoCo** | Intégré à Android Gradle Plugin (pas cité dans le sujet). |

**API utilisées**
- [REST Countries v5](https://restcountries.com) : liste des pays (nom en français, capitale, langues, monnaies, drapeau). Clé obligatoire, 1 000 requêtes par mois en plan gratuit. Les conditions d'utilisation limitent le cache à 3 jours, donc l'app recharge les pays au-delà. Seuls les 197 pays souverains sont gardés.
- [Wikipedia FR](https://fr.wikipedia.org/api/rest_v1/) : résumé de chaque pays, sans clé. Le texte est sous licence CC BY-SA, d'où le lien vers l'article sous chaque résumé.

**Comptes locaux** : il n'y a pas de serveur. Les comptes sont dans la base Room, avec le mot de passe haché (PBKDF2 avec un sel, jamais en clair). Conséquence assumée : pas de synchronisation entre plusieurs téléphones.

## Organisation Git

- Branches : `main` (versions stables), `develop` (intégration), une branche `feature/…` par fonctionnalité.
- Chaque fonctionnalité passe par une **pull request vers `develop`**, relue par l'autre membre avant la fusion. `develop` est fusionnée dans `main` par pull request.
- Une issue GitHub par étape restante, fermée par la PR correspondante.
