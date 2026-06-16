# Elearning

## Couverture

- **Nom du projet :** Elearning
- **Auteurs :** GOUASMI Yassine, SAKHO Moussa , MEKKIOU Adam   
- **Formation :** Master 1 MIAGE
- **Date DevOps 1:** 27/02/2026
- **Date DevOps 2:** 16/06/2026
- **Encadrant :** Poizat Pascal & Adel Nourredine

---


## 1. Contexte

### 1.1 Qui ?

La plateforme e-learning est destinée à trois types d’utilisateurs principaux :

- **Les étudiants**, qui accèdent aux cours, ressources pédagogiques, devoirs, et peuvent suivre leur progression.
- **Les enseignants**, qui créent et gèrent les contenus pédagogiques (cours, notes, devoirs), suivent les performances des étudiants et communiquent avec eux.
- **Les administrateurs**, qui supervisent la plateforme, gèrent les utilisateurs, les rôles et assurent la sécurité et la bonne gestion du système.

### 1.2 Quoi ?

Le projet consiste à développer une plateforme web d’e-learning modulaire, sécurisée et scalable, permettant la gestion complète d’un environnement d’apprentissage en ligne.  
Elle offre aux enseignants la possibilité de créer et organiser des cours, quiz et devoirs, tout en permettant aux étudiants d’accéder aux contenus pédagogiques et de suivre leur progression.
La plateforme repose sur une architecture moderne basée sur Spring Boot, une API REST sécurisée, une base de données MySQL et une conteneurisation avec Docker.  
Le frontend est développé en HTML, CSS et JavaScript avec l’intégration de Thymeleaf pour le rendu dynamique côté serveur.
  
### 1.3 Pourquoi ?

Ce projet s’inscrit dans un objectif pédagogique visant à mettre en pratique les méthodes agiles de gestion de projet, notamment à travers un développement itératif et incrémental.  
L’objectif principal est d’apprendre à structurer un projet logiciel autour des concepts clés de l’agilité, tels que les **user stories**, la priorisation par la **valeur métier**, ainsi que la planification par itérations.

La plateforme e-learning constitue un cas d’étude pertinent, car elle permet de définir des fonctionnalités claires, d’identifier les besoins des utilisateurs et d’évaluer leur impact métier.  
Elle offre également un cadre concret pour expérimenter la collaboration en équipe, la gestion des versions, la validation continue et l’amélioration progressive du produit.


---

## 2. Analyse de la concurrence

Dans le domaine des plateformes d’apprentissage en ligne, plusieurs solutions existent déjà. Nous avons étudié notamment Moodle et Google Classroom, qui sont largement utilisées dans les établissements d’enseignement.

### Moodle

Moodle est une plateforme open source très complète, permettant la gestion de cours, de ressources pédagogiques, de quiz, d’évaluations et de suivi des étudiants.  
Elle offre un haut niveau de personnalisation et est souvent utilisée dans les universités et les écoles.

Cependant, Moodle présente certaines limites :
- Une interface parfois complexe et peu intuitive pour les nouveaux utilisateurs.
- Une architecture monolithique qui peut être difficile à maintenir ou à faire évoluer.
- Une mise en place technique parfois lourde pour les petites structures.

### Google Classroom

Google Classroom est une solution simple et intuitive, intégrée à l’écosystème Google. Elle permet de gérer les cours, les devoirs et la communication entre enseignants et étudiants de manière efficace.

Ses principales forces sont :
- Une grande simplicité d’utilisation.
- Une intégration fluide avec les outils Google (Drive, Docs, Meet).
- Une accessibilité rapide via le cloud.

Cependant, cette solution présente également des limites :
- Peu de personnalisation et de modularité.
- Une dépendance forte à l’écosystème Google.
- Des fonctionnalités avancées limitées pour certaines institutions.

### Positionnement du projet

Notre plateforme e-learning vise à proposer une solution intermédiaire :  
un système modulaire, moderne et sécurisé, inspiré des fonctionnalités essentielles de ces plateformes, tout en mettant l’accent sur une architecture évolutive, basée sur des technologies récentes (Spring Boot, API REST, Docker).

L’objectif n’est pas de concurrencer directement ces solutions à grande échelle, mais de concevoir une plateforme pédagogique permettant d’expérimenter les bonnes pratiques d’architecture logicielle, de sécurité et de gestion de projet agile.

---

## 3. Architecture & Technologies

Le projet repose sur une architecture moderne en trois couches (3-tiers), permettant de séparer clairement les responsabilités entre la présentation, la logique métier et la persistance des données. Cette organisation favorise la maintenabilité, la scalabilité et la sécurité du système.

### 3.1 Frontend

Le frontend est développé en **HTML, CSS et JavaScript**, avec l’utilisation de **Thymeleaf** pour le rendu dynamique côté serveur.  
Cette approche permet d’intégrer directement les données provenant du backend dans les vues, tout en conservant une architecture compatible avec une API REST.

Des appels asynchrones (AJAX / Fetch) sont utilisés pour communiquer avec le backend et récupérer les données de manière dynamique, améliorant ainsi l’expérience utilisateur.

### 3.2 Backend

Le backend est développé avec **Spring Boot**, en adoptant une architecture modulaire et basée sur les bonnes pratiques de développement logiciel.  
Il expose une **API REST** permettant de gérer les différentes fonctionnalités de la plateforme, telles que :

- Gestion des utilisateurs (étudiants, enseignants, administrateurs)
- Gestion des cours et ressources pédagogiques
- Gestion des notes et devoirs
- Sécurisation des accès

L’architecture backend suit une organisation en couches :
- **Controller** : gestion des requêtes HTTP
- **Service** : logique métier
- **Repository** : accès aux données

### 3.3 Sécurité

La sécurité est assurée grâce à **Spring Security**, avec un système d’authentification .  
Ce mécanisme permet :

- Une authentification stateless
- Une sécurisation des endpoints REST
- Une gestion des rôles (ADMIN, TEACHER, STUDENT)
- Une protection contre les accès non autorisés

### 3.4 Base de données

Le système utilise **MySQL** pour le stockage des données.  
Cette base permet de gérer :

- Les comptes utilisateurs
- Les cours et modules
- Les ressources pédagogiques
- Les résultats et évaluations

L’accès à la base est réalisé via l’ORM de Spring Boot.

### 3.5 Conteneurisation et déploiement

Le projet est conteneurisé avec **Docker**, afin de faciliter le déploiement et la reproductibilité de l’environnement.  
Un fichier `docker-compose.yml` permet de lancer rapidement les services nécessaires :

- Backend Spring Boot
- Base de données MySQL

Cette approche garantit une meilleure portabilité et simplifie la mise en production.

---

## 4. Gestion de projet

Le projet a été réalisé en suivant une approche agile, avec un développement itératif et incrémental.  
L’objectif principal était de structurer le travail autour de la valeur métier et de livrer progressivement des fonctionnalités fonctionnelles.

### 4.1 Organisation du travail

Le projet a été découpé en plusieurs itérations (sprints), chacune ayant pour objectif de livrer un ensemble cohérent de fonctionnalités.  
Chaque sprint a permis de :

- Définir les besoins sous forme de **user stories**
- Prioriser les fonctionnalités en fonction de leur valeur métier
- Développer et tester les fonctionnalités


### 4.2 Gestion des fonctionnalités

Les fonctionnalités ont été définies sous forme de user stories afin de se concentrer sur les besoins des utilisateurs (étudiants, enseignants, administrateurs).  
Chaque fonctionnalité a été développée de manière incrémentale, en commençant par les cas d’usage essentiels.


### 4.3 Réunions et validation

Des réunions de type **Sprint Review** ont été organisées afin de présenter les fonctionnalités développées et de valider les choix réalisés.  
Ces échanges ont permis d’identifier les axes d’amélioration et d’adapter le projet au fil des itérations.

### 4.4 Gestion de versions

Le code source a été géré avec Git et hébergé sur GitHub.

### 4.5 Outils de gestion de projet

Afin d’organiser le travail et de suivre l’avancement du projet, l’équipe a utilisé plusieurs outils collaboratifs.

#### Jira

L’outil **Jira** a été utilisé pour la gestion des tâches et des user stories.  
Il a permis de structurer le projet de manière agile en facilitant la planification, le suivi et la priorisation des fonctionnalités.

Les principales utilisations de Jira ont été :
- Création des **user stories** à partir des besoins des utilisateurs.
- Organisation du travail en **sprints**.
- Suivi de l’avancement avec un **tableau Scrum**.
- Priorisation des fonctionnalités en fonction de leur **valeur métier**.
- Répartition des tâches entre les membres de l’équipe.
- Suivi des bugs et des améliorations.

Chaque itération du projet correspondait à un sprint Jira, avec des réunions de type **Sprint Review** afin de valider les fonctionnalités développées.

### 4.6 Suivi Agile avec Jira

Le projet a été organisé en sprints à l’aide de l’outil Jira.  
Chaque fonctionnalité a été modélisée sous forme de user stories et intégrée dans un sprint.  
Le tableau Jira a permis de suivre l’avancement, la répartition des tâches et la progression du projet.

![Jira Board](docs/assets/jira/sprint1.png)
![Jira Board](docs/assets/jira/sprint2.png)
![Jira Board](docs/assets/jira/sprint3.png)

---

## 5. Diagrammes UML

### 5.1 Diagramme d’architecture

Le diagramme suivant décrit l’architecture 3-tiers : un frontend web communiquant avec un backend Spring Boot via une API REST sécurisée, et une base MySQL. L’ensemble est conteneurisé via Docker Compose.

![Diagramme d’architecture](docs/assets/diagrams/architecture.png){width=95%}

\clearpage

### 5.2 Diagramme de classes backend

Le diagramme de classes ci-dessous représente les principales entités métier du backend ainsi que leurs relations.

![Diagramme de classes backend](docs/assets/diagrams/class-backend.png){width=95%}

\clearpage

### 5.3 Diagramme de classe — Intelligent Study Matchmaking System

Ce diagramme présente les principales classes utilisées par l’ISMS : profils de collaboration, disponibilités, suggestions, sessions d’étude et intégrations externes Google Calendar / Google Maps.

![Diagramme de classe ISMS](docs/assets/isms-class-diagram.png){width=95%}

\clearpage

### 5.4 Diagramme de séquence — Scénario ISMS

Ce diagramme décrit le scénario principal : génération d’une suggestion, acceptation, création d’une session, enrichissement Google Maps et synchronisation Google Calendar.

![Diagramme de séquence ISMS](docs/assets/isms-sequence-diagram.png){width=95%}

\clearpage

### 5.5 Diagramme de classe — Moteur AWRO

Ce diagramme présente les principales classes utilisées par le moteur intelligent de charge de travail, de planification adaptative et de révision anti-cramming.

![Diagramme de classe AWRO](docs/assets/awro-class-diagram.png){width=95%}

\clearpage

### 5.6 Diagramme de séquence — Génération du planning AWRO

Ce diagramme présente le scénario principal du moteur AWRO : calcul de priorité, génération des sessions et affichage dans le calendrier étudiant.

![Diagramme de séquence AWRO](docs/assets/awro-sequence-diagram.png){width=95%}

\clearpage

---

## 6. Fonctionnalités

### Feature 1 — Transcription et résumé intelligent des cours

**But :**  
Permettre aux étudiants d’accéder à des contenus pédagogiques enrichis grâce à la transcription automatique, au résumé intelligent et à l’extraction de mots-clés. Cela facilite la recherche, la révision et l’accessibilité des cours.

**Persona :**  
Un étudiant souhaitant retrouver rapidement une notion importante dans un cours audio ou vidéo.

**Scénario :**  
L’étudiant consulte une ressource de cours. Le système génère automatiquement une transcription et un résumé. Les mots-clés sont extraits et indexés afin de permettre une recherche rapide.

---

### Feature 2 — Détection et alerte d’inactivité étudiante

**But :**  
Identifier les étudiants inactifs afin d’améliorer l’engagement et prévenir le décrochage.

**Persona :**  
Un enseignant souhaitant suivre l’implication des étudiants.

**Scénario :**  
Le système analyse l’activité des étudiants (connexion, progression, interactions). En cas d’inactivité prolongée, une alerte est générée pour l’enseignant ou l’administration.

---

### Feature 3 — Tableau de progression pédagogique intelligent

**But :**  
Offrir une visualisation claire et synthétique de la progression académique des étudiants.

**Persona :**  
Un enseignant ou étudiant souhaitant suivre les performances et les progrès.

**Scénario :**  
L’utilisateur accède à un tableau de bord présentant les statistiques de progression, les résultats et les recommandations pédagogiques.

---

### Feature 4 — Apprendre à son rythme (parcours personnalisé)

**But :**  
Adapter les contenus pédagogiques en fonction du niveau et du rythme de l’étudiant.

**Persona :**  
Un étudiant ayant besoin d’un apprentissage flexible et personnalisé.

**Scénario :**  
Le système propose un parcours adapté en fonction des performances, des préférences et de la progression de l’étudiant.

---

### Feature 5 — Gestion intelligente des absences et retards

**But :**  
Automatiser le suivi des absences et améliorer la communication avec l’administration.

**Persona :**  
Un enseignant souhaitant gérer efficacement la présence.

**Scénario :**  
Les absences et retards sont enregistrés automatiquement et remontés aux services administratifs pour un suivi global.

---

### Feature 6 — Système de badges et niveaux académiques

**But :**  
Motiver les étudiants grâce à un système de gamification.

**Persona :**  
Un étudiant souhaitant suivre sa progression et être récompensé.

**Scénario :**  
Le système attribue des badges et des niveaux en fonction des activités et des performances.

---

### Feature 7 — Indicateur de complétion des ressources (petite feature)

**But :**  
Permettre aux étudiants et aux enseignants de visualiser rapidement le niveau d’avancement dans un cours.

**Persona :**  
Un étudiant souhaitant savoir quelles ressources ont déjà été consultées.

**Scénario :**  
Lorsqu’un étudiant consulte une ressource, celle-ci est marquée comme complétée. Un indicateur visuel (pourcentage ou barre de progression) est mis à jour automatiquement.

---

### Feature 8 — Marqueur “Cours terminé” avec feedback (petite feature)

**But :**  
Encourager les étudiants à finaliser les cours et améliorer l’engagement grâce à un retour pédagogique.

**Persona :**  
Un étudiant souhaitant valider l’achèvement d’un cours.

**Scénario :**  
À la fin d’un cours, l’étudiant peut marquer le cours comme terminé. Le système affiche un message de félicitations et peut proposer des recommandations pour la suite.

---

### Feature 9 — Rappels automatiques simples pour les enseignants (petite feature)

**But :**  
Aider les enseignants à ne pas oublier certaines tâches importantes.

**Persona :**  
Un enseignant souhaitant être alerté des échéances.

**Scénario :**  
Le système envoie des notifications concernant les devoirs à corriger, les absences à valider ou certaines actions pédagogiques.

---

### Feature 10 — Commentaires pédagogiques rapides (petite feature)

**But :**  
Faciliter la communication pédagogique et le suivi des étudiants.

**Persona :**  
Un enseignant souhaitant donner un retour rapide.

**Scénario :**  
L’enseignant peut ajouter rapidement des commentaires courts sur un étudiant, visibles ensuite dans le tableau de suivi.

--- 

### Feature 11 — Intelligent Study Matchmaking System — ISMS (DEVOPS 2)

L’**Intelligent Study Matchmaking System (ISMS)** est une fonctionnalité de collaboration intelligente entre étudiants. Son objectif est de proposer automatiquement des partenaires d’étude compatibles à partir des profils, des disponibilités, des cours suivis et des préférences de travail des étudiants.

Cette fonctionnalité apporte une dimension sociale et pédagogique à la plateforme e-learning : elle ne se limite pas à proposer des contenus, mais aide aussi les étudiants à travailler ensemble de manière organisée.

#### Objectifs de la fonctionnalité

Les objectifs principaux de l’ISMS sont :

- aider les étudiants à trouver un partenaire d’étude compatible ;
- favoriser la révision entre pairs ;
- réduire l’isolement des étudiants ;
- organiser automatiquement des sessions de travail ;
- permettre à l’enseignant de suivre les collaborations ;
- enrichir les sessions avec des intégrations Google Calendar et Google Maps.

#### Fonctionnement général

Le fonctionnement de l’ISMS repose sur plusieurs étapes :

1. L’étudiant configure son profil de collaboration.
2. Il ajoute ses disponibilités.
3. Il sélectionne un cours pour lequel il souhaite collaborer.
4. Le moteur de matching recherche des étudiants compatibles.
5. Une suggestion de collaboration est générée.
6. L’étudiant concerné peut accepter ou refuser la suggestion.
7. Si la suggestion est acceptée, une session d’étude est créée.
8. La session peut être synchronisée avec Google Calendar.
9. Google Maps propose un lieu réel d’étude et calcule le trajet depuis le campus.
10. L’enseignant peut consulter les suggestions et les sessions liées à ses cours.

#### Critères de matching

Le moteur de matching prend en compte plusieurs critères pour proposer une collaboration pertinente :

- le cours concerné ;
- les disponibilités communes ;
- le mode de collaboration souhaité ;
- le format de la session ;
- la compatibilité des préférences ;
- l’existence éventuelle d’une suggestion déjà active.

Un mécanisme anti-doublon a été ajouté afin d’éviter la création de plusieurs suggestions identiques entre les mêmes étudiants pour le même cours.

#### Gestion des suggestions

Une suggestion de collaboration peut avoir plusieurs statuts :

- `PENDING` : suggestion en attente de réponse ;
- `ACCEPTED` : suggestion acceptée ;
- `REJECTED` : suggestion refusée.

Seul l’étudiant qui reçoit la suggestion peut l’accepter ou la refuser. Cette règle permet d’éviter qu’un étudiant valide une collaboration à la place d’un autre.

#### Gestion des sessions d’étude

Lorsqu’une suggestion est acceptée, le système crée automatiquement une session d’étude. Une session contient notamment :

- le cours concerné ;
- les deux étudiants participants ;
- la date et l’heure prévues ;
- la durée ;
- le mode de collaboration ;
- le lieu ;
- le statut de la session.

Les sessions peuvent ensuite être annulées ou marquées comme terminées.

#### Intégration Google Calendar

L’ISMS intègre Google Calendar afin de transformer une session d’étude en événement de calendrier.

Après connexion OAuth Google Calendar, le système peut :

- créer un événement Google Calendar ;
- ajouter le titre de la session ;
- ajouter la date et la durée ;
- ajouter le lieu ;
- conserver l’identifiant de l’événement ;
- afficher le statut de synchronisation.

Cette intégration permet à l’étudiant de retrouver directement sa session d’étude dans son agenda.

#### Intégration Google Maps, Places et Routes

L’ISMS utilise également Google Maps Platform pour enrichir les sessions présentielles.

Les APIs utilisées sont :

- **Places API (New)** pour rechercher un lieu d’étude réel ;
- **Routes API** pour calculer la distance et le temps de trajet depuis le campus.

Le système peut ainsi proposer automatiquement :

- un lieu d’étude ;
- une adresse réelle ;
- une distance ;
- une durée de trajet.

Exemple de résultat obtenu lors des tests :

- lieu proposé : Bibliothèque de l’UFR Droit et Science politique de l’Université Paris-Nanterre ;
- adresse : Bâtiment Simone Veil, 200 Avenue de la République, 92000 Nanterre ;
- trajet depuis le campus : 19 minutes ;
- distance : 1355 mètres ;
- statut Google Maps : `SUCCESS` ;
- statut Google Calendar : `SUCCESS`.

#### Classes principales

La fonctionnalité ISMS repose principalement sur les classes suivantes :

**Entités :**

- `CollaborationProfile`
- `StudentAvailability`
- `StudyMatchSuggestion`
- `StudySession`
- `GoogleCalendarConnection`
- `StudySessionExternalIntegration`

**Services :**

- `CollaborationProfileService`
- `StudentAvailabilityService`
- `MatchingScoreService`
- `StudyMatchingEngineService`
- `StudySessionService`
- `CollaborationNotificationService`
- `GoogleCalendarOAuthService`
- `GoogleCalendarEventService`
- `GoogleMapsStudyLocationService`

**Contrôleurs :**

- `StudentCollaborationController`
- `TeacherCollaborationController`
- `CollaborationRestController`
- `GoogleCalendarController`

#### Valeur ajoutée

Cette fonctionnalité apporte une valeur ajoutée importante au projet :

- elle rend la plateforme plus interactive ;
- elle encourage l’entraide entre étudiants ;
- elle automatise la recherche de partenaires compatibles ;
- elle transforme une suggestion en véritable session planifiée ;
- elle ajoute une intégration avec des services externes réels ;
- elle donne à l’enseignant une meilleure visibilité sur la collaboration entre étudiants.

L’ISMS montre donc une évolution de la plateforme vers un outil plus intelligent, plus collaboratif et plus proche des besoins réels des étudiants.

---


### Feature 12 — Moteur intelligent de charge de travail, planification adaptative et révision anti-cramming — AWRO

L’**Adaptive Workload & Revision Orchestrator (AWRO)** est un moteur intelligent de planification du travail étudiant. Son objectif est d’aider chaque étudiant à organiser ses révisions de manière progressive, personnalisée et adaptée à son niveau de maîtrise, afin d’éviter les révisions de dernière minute appelées aussi **cramming**.

Cette fonctionnalité transforme la plateforme e-learning en véritable assistant pédagogique : elle ne se contente pas d’afficher les cours, devoirs ou QCM, mais propose automatiquement un plan d’action concret pour aider l’étudiant à mieux répartir sa charge de travail.

#### Objectifs de la fonctionnalité

Les objectifs principaux du moteur AWRO sont :

- générer automatiquement un planning de travail personnalisé ;
- prioriser les chapitres les plus urgents ou les moins maîtrisés ;
- répartir les révisions dans le temps ;
- éviter l’accumulation du travail avant les examens ;
- appliquer une logique de répétition espacée ;
- déclencher une révision urgente après un mauvais résultat à un QCM ;
- afficher le planning sous forme de calendrier interactif ;
- synchroniser les sessions avec Google Calendar ;
- suggérer des lieux d’étude adaptés avec Google Maps.

#### Fonctionnement général

Le fonctionnement de l’AWRO repose sur plusieurs étapes :

1. L’étudiant accède à son planning depuis la page `/student/planning`.
2. Il peut générer automatiquement un planning de révision.
3. Le système récupère les cours, chapitres, échéances et données de progression.
4. Le moteur calcule un score de priorité pour chaque chapitre.
5. Les chapitres les plus importants sont sélectionnés.
6. Des sessions de travail sont générées automatiquement.
7. Les sessions sont affichées dans un calendrier interactif FullCalendar.
8. L’étudiant peut marquer une session comme terminée ou manquée.
9. Une session terminée déclenche une nouvelle révision selon l’algorithme SM-2.
10. Une session manquée peut être automatiquement replanifiée.
11. Un QCM échoué déclenche une session de révision urgente.
12. Les sessions peuvent être synchronisées avec Google Calendar.

#### Calcul de priorité

Le moteur AWRO utilise une formule de score multicritère pour déterminer quels chapitres doivent être travaillés en priorité.

La formule utilisée est :

```text
priorityScore =
0.35 × urgence
+ 0.25 × difficulté
+ 0.20 × oubli
+ 0.20 × coefficient_pédagogique
```

Les critères pris en compte sont :

- **urgence** : temps écoulé depuis la dernière révision ;
- **difficulté** : niveau de maîtrise de l’étudiant sur le chapitre ;
- **oubli** : estimation basée sur la courbe d’oubli d’Ebbinghaus ;
- **coefficient pédagogique** : importance du chapitre définie par l’enseignant.

Les chapitres sont ensuite triés par score décroissant, afin de générer en priorité les sessions les plus utiles à l’étudiant.

#### Répétition espacée avec SM-2

L’AWRO utilise une logique de répétition espacée inspirée de l’algorithme **SM-2**.

Lorsqu’un étudiant marque une session comme terminée, le système :

1. récupère le niveau de maîtrise du chapitre ;
2. convertit ce niveau en qualité de révision ;
3. met à jour les paramètres SM-2 ;
4. calcule le prochain intervalle de révision ;
5. crée automatiquement une nouvelle session de révision à la bonne date.

Les informations SM-2 sont persistées dans la table `chapter_progress`, notamment :

- `sm2_repetitions`
- `sm2_interval_days`
- `sm2_easiness_factor`

Cette approche permet d’éviter de réviser trop tôt ou trop tard, et favorise une mémorisation plus durable.

#### Types de sessions générées

Le moteur peut générer plusieurs types de sessions selon le score de priorité :

- `WORK` : session de travail approfondi ;
- `REVISION` : session de révision ciblée ;
- `MICRO` : session courte de rappel rapide.

La durée dépend du type de session :

- `WORK` : environ 90 minutes ;
- `REVISION` : environ 45 minutes ;
- `MICRO` : environ 20 minutes.

Par défaut, le moteur peut générer jusqu’à 5 sessions, planifiées progressivement sur les jours suivants.

#### Déclencheur après QCM échoué

La fonctionnalité est aussi liée au module QCM.

Lorsqu’un étudiant termine une tentative de QCM, le système calcule son score. Si le score est inférieur à 50 %, une session de révision urgente est automatiquement créée.

Le processus est le suivant :

1. calcul du score du QCM ;
2. mise à jour du niveau de maîtrise du chapitre ;
3. sauvegarde des notions ratées ;
4. création d’une session `MICRO` dans les deux heures ;
5. envoi d’une notification de révision urgente.

Ce mécanisme permet de réagir rapidement aux difficultés de l’étudiant.

#### Gestion des sessions manquées

L’étudiant peut marquer une session comme manquée. Dans ce cas, le système peut créer une nouvelle session quelques jours plus tard afin de ne pas perdre complètement la progression prévue.

Le principe est :

- session marquée comme manquée ;
- compteur de replanification incrémenté ;
- nouvelle session créée à J+3 ;
- notification envoyée à l’étudiant.

Cette logique rend le planning plus flexible et plus réaliste.

#### Visualisation avec FullCalendar

Le planning étudiant est affiché dans une vue calendrier interactive grâce à **FullCalendar**.

La page principale est :

```text
/student/planning
```

Le calendrier affiche notamment :

- les sessions de travail ;
- les sessions de révision ;
- les sessions micro ;
- les deadlines ;
- les statuts des sessions ;
- les couleurs selon le type de session.

Cette visualisation permet à l’étudiant d’avoir une vision claire de sa charge de travail sur les prochains jours.

#### Intégration Google Calendar

Comme pour l’ISMS, les sessions générées par l’AWRO peuvent être synchronisées avec Google Calendar.

Le système peut :

- créer un événement dans l’agenda Google de l’étudiant ;
- ajouter un rappel ;
- synchroniser le titre, la date, la durée et le lieu ;
- stocker l’identifiant de l’événement créé ;
- gérer le rafraîchissement du token OAuth.

Cette intégration permet à l’étudiant de recevoir des rappels sur ses appareils personnels.

#### Intégration Google Maps

L’AWRO peut également utiliser Google Maps, Places et Routes pour enrichir les sessions en présentiel.

Le système peut proposer :

- un lieu d’étude adapté ;
- une adresse réelle ;
- une durée de trajet ;
- une distance depuis le campus.

Cela facilite l’organisation pratique des sessions de travail en présentiel.

#### Pilotage enseignant

L’enseignant peut influencer le planning automatique grâce au coefficient pédagogique des chapitres.

Un chapitre jugé plus important peut recevoir un coefficient plus élevé, ce qui augmente sa priorité dans le calcul du planning.

Cette fonctionnalité permet à l’enseignant d’orienter indirectement les révisions des étudiants vers les notions les plus importantes du cours.

#### Classes principales

La fonctionnalité AWRO repose principalement sur les classes suivantes :

**Contrôleurs :**

- `StudentPlanningController`
- `TeacherChapterController`

**Services :**

- `SessionGeneratorService`
- `PriorityScoreService`
- `SpacedRepetitionService`
- `StudentQcmService`
- `ChapterProgressService`
- `GoogleCalendarEventService`
- `GoogleCalendarOAuthService`
- `GoogleMapsStudyLocationService`

**Entités :**

- `StudySession`
- `ChapterProgress`
- `Chapter`
- `RevisionHistory`
- `FailedNotion`
- `StudySessionExternalIntegration`
- `GoogleCalendarConnection`
- `Notification`

**Vue :**

- `student/planning.html`

#### Endpoints principaux

Les principaux endpoints associés à cette fonctionnalité sont :

```text
GET   /student/planning
GET   /student/planning/events
POST  /student/planning/generate
POST  /student/planning/{id}/mark-done
POST  /student/planning/{id}/mark-missed
POST  /student/planning/{id}/reschedule
PATCH /teacher/chapters/{id}/coefficient
```

#### Valeur ajoutée

Cette fonctionnalité apporte une valeur ajoutée importante au projet :

- elle aide l’étudiant à mieux organiser son travail ;
- elle réduit les risques de révision de dernière minute ;
- elle personnalise les révisions selon le niveau de maîtrise ;
- elle transforme les résultats de QCM en actions concrètes ;
- elle propose une planification visuelle et interactive ;
- elle combine données pédagogiques, calendrier et notifications ;
- elle donne à l’enseignant un moyen d’orienter les priorités d’apprentissage.

L’AWRO renforce donc l’aspect intelligent de la plateforme en proposant un accompagnement pédagogique personnalisé et évolutif.

#### Limites actuelles

Certaines améliorations peuvent encore être envisagées :

- la vérification automatique des disponibilités Google Calendar n’est pas encore complète ;
- le plafond journalier de charge de travail n’est pas encore strictement appliqué ;
- les notions ratées sont enregistrées, mais leur influence directe sur le score de priorité peut être améliorée ;
- la génération du planning utilise encore des créneaux par défaut qui pourraient être rendus plus personnalisés.

Malgré ces limites, la fonctionnalité est déjà opérationnelle et montre clairement l’objectif principal : aider l’étudiant à travailler régulièrement, intelligemment et sans accumulation excessive avant les échéances.

---

## 7. Synthèse fonctionnelle

Cette section récapitule les fonctionnalités du projet, leur valeur métier, leur priorité et leur complexité. Les anciennes fonctionnalités sont conservées, et les deux dernières user stories ajoutées sont intégrées à la synthèse.

### 7.1 Synthèse des fonctionnalités

- **Transcription et résumé intelligent**  
  Valeur métier : accessibilité, compréhension.  
  Priorité : haute. Complexité : élevée.

- **Détection d’inactivité**  
  Valeur métier : engagement, prévention du décrochage.  
  Priorité : haute. Complexité : moyenne.

- **Tableau de progression**  
  Valeur métier : suivi pédagogique.  
  Priorité : haute. Complexité : moyenne.

- **Parcours personnalisé**  
  Valeur métier : apprentissage individualisé.  
  Priorité : haute. Complexité : élevée.

- **Gestion des absences et retards**  
  Valeur métier : suivi académique.  
  Priorité : moyenne. Complexité : moyenne.

- **Badges et niveaux**  
  Valeur métier : motivation.  
  Priorité : moyenne. Complexité : faible.

- **Indicateur de complétion**  
  Valeur métier : engagement utilisateur.  
  Priorité : moyenne. Complexité : faible.

- **Marqueur de cours terminé**  
  Valeur métier : engagement.  
  Priorité : moyenne. Complexité : faible.

- **Rappels enseignants**  
  Valeur métier : organisation.  
  Priorité : moyenne. Complexité : faible.

- **Commentaires rapides**  
  Valeur métier : suivi et communication.  
  Priorité : moyenne. Complexité : faible.

- **Intelligent Study Matchmaking System — ISMS**  
  Valeur métier : collaboration étudiante, entraide, planification de sessions, intégration Google Calendar et Google Maps.  
  Priorité : haute. Complexité : élevée.

- **Moteur intelligent de charge de travail, planification adaptative et révision anti-cramming — AWRO**  
  Valeur métier : organisation du travail, révision espacée, prévention du cramming, personnalisation de l’apprentissage.  
  Priorité : haute. Complexité : élevée.

---

### 7.2 Répartition des contributions

- **Transcription et résumé intelligent** : Adam 33 %, Yassine 33 %, Moussa 33 %.
- **Détection d’inactivité** : Adam 33 %, Yassine 33 %, Moussa 33 %.
- **Tableau de progression** : Adam 33 %, Yassine 33 %, Moussa 33 %.
- **Parcours personnalisé** : Adam 33 %, Yassine 33 %, Moussa 33 %.
- **Gestion absences/retards** : Adam 33 %, Yassine 33 %, Moussa 33 %.
- **Badges et niveaux** : Adam 33 %, Yassine 33 %, Moussa 33 %.
- **Indicateur complétion** : Adam 33 %, Yassine 33 %, Moussa 33 %.
- **Marqueur cours terminé** : Adam 33 %, Yassine 33 %, Moussa 33 %.
- **Rappels enseignants** : Adam 33 %, Yassine 33 %, Moussa 33 %.
- **Commentaires rapides** : Adam 33 %, Yassine 33 %, Moussa 33 %.
- **ISMS** : Adam 0 %, Yassine 70 %, Moussa 30 %.
- **AWRO** : Adam 70 %, Yassine 0 %, Moussa 30 %.

---

## 8. Synthèse technique

La plateforme repose sur une architecture Spring Boot organisée en couches. Les nouvelles fonctionnalités ISMS et AWRO réutilisent cette architecture tout en ajoutant des services métier plus avancés et des intégrations externes.

### 8.1 Composants techniques principaux

- **Backend — Spring Boot**  
  Développement de l’application, des contrôleurs, de l’API REST et de la logique métier.

- **Sécurité — Spring Security**  
  Authentification, gestion des rôles et accès différenciés étudiant, enseignant et administrateur.

- **Frontend — HTML, CSS, JavaScript, Thymeleaf**  
  Interface utilisateur, rendu dynamique des pages et interaction avec les formulaires.

- **Communication — API REST et contrôleurs MVC**  
  Interaction entre les vues, les services métier et certaines fonctionnalités exposées sous forme d’API.

- **Base de données — MySQL**  
  Stockage des utilisateurs, cours, ressources, quiz, devoirs, sessions, suggestions et données de progression.

- **ORM — JPA / Hibernate**  
  Persistance des entités et gestion des relations entre les tables.

- **Planification intelligente — Services Spring Boot dédiés**  
  Génération de planning, calcul de priorité, répétition espacée et révision anti-cramming.

- **Collaboration intelligente — Moteur ISMS**  
  Matching étudiant, suggestions de collaboration, sessions d’étude et suivi enseignant.

- **Calendrier interactif — FullCalendar**  
  Affichage visuel des sessions de travail et de révision dans le planning étudiant.

- **Intégration calendrier — Google Calendar API et OAuth 2.0**  
  Connexion du compte Google, création d’événements et synchronisation des sessions.

- **Intégration géographique — Google Maps Platform**  
  Utilisation de Places API (New) et Routes API pour rechercher des lieux d’étude, récupérer des adresses réelles et calculer la distance ainsi que la durée de trajet.

- **Notifications — Service de notifications interne**  
  Information des étudiants et enseignants après génération, acceptation, rappel ou replanification.

- **DevOps — Docker et Docker Compose**  
  Conteneurisation, lancement de l’environnement technique et reproductibilité.

- **Versioning — Git et GitHub**  
  Gestion collaborative du code, suivi des modifications et historique du projet.

---

## 9. Éléments techniques

### 9.1 Environnement d’exécution

Le projet a été conçu afin d’être exécuté dans un environnement reproductible et proche des conditions de production. Une approche hybride a été adoptée :

- les services d’infrastructure sont lancés avec **Docker** et **Docker Compose** ;
- le backend **Spring Boot** peut être exécuté localement avec Gradle pendant le développement ;
- la base de données **MySQL** est utilisée pour stocker les données métier ;
- l’interface web est rendue avec **Thymeleaf**, HTML, CSS et JavaScript.

Cette organisation permet de faciliter le développement, les tests et la démonstration du projet.

---

### 9.2 Lancement de l’application

Le lancement de l’application se fait en deux étapes.

#### Étape 1 : démarrage des conteneurs Docker

```bash
docker compose up --build
```

ou, pour lancer les services en arrière-plan :

```bash
docker compose up -d
```

Cette commande permet de démarrer les services nécessaires, notamment la base de données MySQL.

#### Étape 2 : démarrage du backend Spring Boot

Sous Linux ou macOS :

```bash
./gradlew bootRun
```

Sous Windows PowerShell :

```powershell
.\gradlew bootRun
```

Une fois l’application démarrée, elle est accessible à l’adresse :

```text
http://localhost:8080
```

---

### 9.3 Commandes utiles

Quelques commandes utiles pour manipuler l’environnement Docker :

```bash
docker compose ps
docker compose logs -f
docker compose down
```

Commande pour compiler le projet sans lancer les tests :

```bash
./gradlew clean build -x test
```

Sous Windows :

```powershell
.\gradlew clean build -x test
```

Commande pour lancer les tests :

```bash
./gradlew test
```

Sous Windows :

```powershell
.\gradlew test
```

---

### 9.4 Structure du projet

Le projet suit une architecture en couches, conforme aux bonnes pratiques du framework Spring Boot.

```text
src/main/java/org/example/devopslearning/
- controllers/
- services/
- repositories/
- entities/
- config/
- security/
- scheduling/
```

Les responsabilités sont séparées de la manière suivante :

- **controllers/** : réception des requêtes HTTP, gestion des routes MVC et REST ;
- **services/** : logique métier, règles fonctionnelles, orchestration des traitements ;
- **repositories/** : accès aux données via Spring Data JPA ;
- **entities/** : entités JPA représentant les tables de la base de données ;
- **security/** : configuration de Spring Security et gestion des rôles ;
- **config/** : configuration applicative et propriétés personnalisées ;
- **scheduling/** : tâches planifiées et traitements automatiques ;
- **resources/templates/** : vues Thymeleaf ;
- **resources/static/** : fichiers CSS, JavaScript et ressources statiques.

Cette organisation permet une séparation claire des responsabilités et facilite la maintenance, l’évolution et les tests.

---

### 9.5 Choix techniques et justifications

Les technologies utilisées ont été sélectionnées afin de répondre aux exigences de sécurité, de maintenabilité et d’évolutivité.

| Technologie | Justification |
|---|---|
| Spring Boot | Framework robuste pour développer rapidement une application structurée |
| Spring Security | Gestion de l’authentification, des rôles et de la protection des accès |
| Thymeleaf | Rendu dynamique côté serveur et intégration simple avec Spring MVC |
| JavaScript | Ajout d’interactions dynamiques côté client |
| MySQL | Base relationnelle fiable pour les utilisateurs, cours, sessions et données pédagogiques |
| JPA / Hibernate | Persistance objet-relationnel et simplification des requêtes |
| Docker Compose | Reproductibilité de l’environnement technique |
| Gradle | Compilation, gestion des dépendances et lancement de l’application |
| Google Calendar API | Synchronisation des sessions d’étude et de révision avec un agenda Google |
| Google OAuth 2.0 | Connexion sécurisée du compte Google Calendar de l’étudiant |
| Google Places API (New) | Recherche automatique de lieux d’étude réels |
| Google Routes API | Calcul de distance et de temps de trajet depuis le campus |
| FullCalendar | Affichage interactif des sessions dans un calendrier étudiant |

---

### 9.6 Configuration Google Calendar

L’intégration Google Calendar est utilisée pour synchroniser les sessions d’étude ou de révision avec l’agenda Google de l’étudiant.

Elle repose sur :

- un client OAuth Google ;
- une URI de redirection ;
- un système de connexion Google Calendar ;
- un stockage du token d’accès et du refresh token ;
- un service de création d’événements.

Exemple de configuration sans valeurs sensibles :

```properties
isms.google.calendar-enabled=true
isms.google.client-id=YOUR_GOOGLE_CLIENT_ID
isms.google.client-secret=YOUR_GOOGLE_CLIENT_SECRET
isms.google.redirect-uri=http://localhost:8080/student/collaboration/google/callback
isms.google.event-reminder-minutes=30
```

Les vraies clés ne doivent pas être publiées dans le dépôt GitHub.

---

### 9.7 Configuration Google Maps, Places et Routes

L’intégration Google Maps est utilisée pour enrichir les sessions présentielles.

Les APIs utilisées sont :

- **Places API (New)** : recherche d’un lieu d’étude réel ;
- **Routes API** : calcul de la distance et du temps de trajet.

Exemple de configuration sans valeur sensible :

```properties
isms.google.maps-enabled=true
isms.google.maps-api-key=YOUR_GOOGLE_MAPS_API_KEY
isms.google.default-campus-address=200 Avenue de la République, 92000 Nanterre, France
```

Cette intégration permet au système de proposer automatiquement :

- un lieu d’étude ;
- une adresse réelle ;
- une distance ;
- une durée de trajet.

---

### 9.8 Éléments techniques liés à l’ISMS

L’**Intelligent Study Matchmaking System** repose sur plusieurs composants métier :

- profils de collaboration ;
- disponibilités étudiantes ;
- calcul de compatibilité ;
- suggestions de collaboration ;
- sessions d’étude ;
- intégrations Google Calendar et Google Maps.

Les principaux traitements techniques sont :

1. récupération des cours accessibles à l’étudiant ;
2. récupération des disponibilités ;
3. calcul d’un score de matching ;
4. création d’une suggestion ;
5. acceptation ou refus de la suggestion ;
6. création automatique d’une session ;
7. enrichissement de la session avec Google Maps ;
8. synchronisation avec Google Calendar.

Cette fonctionnalité utilise principalement :

- `CollaborationProfile`
- `StudentAvailability`
- `StudyMatchSuggestion`
- `StudySession`
- `GoogleCalendarConnection`
- `StudySessionExternalIntegration`
- `StudyMatchingEngineService`
- `MatchingScoreService`
- `StudySessionService`
- `GoogleCalendarEventService`
- `GoogleMapsStudyLocationService`

---

### 9.9 Éléments techniques liés à l’AWRO

Le moteur **Adaptive Workload & Revision Orchestrator** repose sur un calcul de priorité et une génération automatique de sessions.

Il utilise notamment :

- les chapitres ;
- la progression de l’étudiant ;
- les résultats de QCM ;
- les deadlines ;
- les coefficients pédagogiques ;
- les historiques de révision.

Le score de priorité utilisé est :

```text
priorityScore =
0.35 × urgence
+ 0.25 × difficulté
+ 0.20 × oubli
+ 0.20 × coefficient_pédagogique
```

Les principaux traitements techniques sont :

1. récupération des chapitres et données de progression ;
2. calcul du score de priorité ;
3. sélection des chapitres prioritaires ;
4. génération de sessions `WORK`, `REVISION` ou `MICRO` ;
5. affichage du planning avec FullCalendar ;
6. mise à jour après session terminée ;
7. replanification après session manquée ;
8. déclenchement d’une révision urgente après QCM échoué.

Cette fonctionnalité utilise principalement :

- `StudySession`
- `ChapterProgress`
- `Chapter`
- `RevisionHistory`
- `FailedNotion`
- `SessionGeneratorService`
- `PriorityScoreService`
- `SpacedRepetitionService`
- `StudentQcmService`
- `ChapterProgressService`
- `StudentPlanningController`
- `TeacherChapterController`

---

### 9.10 Sécurité et bonnes pratiques

Le projet utilise Spring Security pour protéger les accès selon le rôle de l’utilisateur.

Les rôles principaux sont :

- `ADMIN`
- `TEACHER`
- `STUDENT`

Les bonnes pratiques appliquées ou prévues sont :

- séparation des rôles ;
- protection des routes sensibles ;
- utilisation de services métier plutôt que de logique directement dans les contrôleurs ;
- absence de clés API réelles dans la documentation ;
- configuration des secrets via `application.properties` ou variables d’environnement ;
- validation progressive des fonctionnalités par tests manuels et compilation.

---




## 10. Perspectives

Le projet présente déjà plusieurs fonctionnalités avancées autour de l’apprentissage en ligne, du suivi pédagogique et de l’accompagnement étudiant. Les nouvelles user stories ajoutées renforcent cette orientation en apportant une dimension plus intelligente, collaborative et personnalisée.

Les perspectives d’évolution peuvent être regroupées en plusieurs axes.

---

### 10.1 Améliorations générales de la plateforme

Plusieurs améliorations générales peuvent être envisagées pour rendre la plateforme plus complète :

- améliorer l’ergonomie globale des interfaces ;
- ajouter davantage de tableaux de bord pour les enseignants ;
- enrichir les statistiques de progression des étudiants ;
- améliorer la recherche de ressources pédagogiques ;
- renforcer les notifications et rappels automatiques ;
- ajouter davantage de tests unitaires et d’intégration ;
- automatiser davantage la chaîne CI/CD ;
- améliorer la documentation API et la maintenir synchronisée avec le code.

---

### 10.2 Perspectives pour l’Intelligent Study Matchmaking System — ISMS

L’ISMS fonctionne déjà avec la génération de suggestions, la création de sessions, la synchronisation Google Calendar et l’enrichissement Google Maps. Plusieurs pistes d’amélioration restent possibles.

#### Amélioration du score de matching

Le score de matching pourrait être enrichi avec de nouveaux critères :

- niveau académique de l’étudiant ;
- historique de collaboration ;
- préférences de rythme de travail ;
- taux de participation aux sessions précédentes ;
- compatibilité entre objectifs de révision ;
- disponibilité réelle dans Google Calendar.

Cela permettrait de proposer des partenaires encore plus pertinents.

#### Gestion avancée des disponibilités

Actuellement, le système se base sur les disponibilités saisies dans la plateforme. Une future version pourrait aussi vérifier directement les conflits dans Google Calendar avant de proposer une session.

Cela permettrait d’éviter de proposer une session sur un créneau déjà occupé dans l’agenda personnel de l’étudiant.

#### Amélioration de Google Maps

L’intégration Google Maps peut être améliorée avec :

- la proposition de plusieurs lieux au lieu d’un seul ;
- le choix du lieu par l’étudiant ;
- le filtrage par distance maximale ;
- la prise en compte du mode de transport ;
- l’affichage d’une carte interactive ;
- la mémorisation des lieux préférés.

#### Collaboration de groupe

Une évolution possible serait de passer d’un matching entre deux étudiants à une collaboration en petit groupe.

Le système pourrait alors créer automatiquement :

- des groupes de 3 à 5 étudiants ;
- des sessions de révision collectives ;
- des groupes selon le niveau, le cours ou l’objectif ;
- des groupes encadrés par un enseignant.

---

### 10.3 Perspectives pour le moteur AWRO

Le moteur intelligent de charge de travail et de révision anti-cramming apporte déjà une planification automatique et personnalisée. Plusieurs améliorations peuvent être ajoutées.

#### Personnalisation des créneaux

Le système pourrait prendre en compte les préférences personnelles de l’étudiant :

- heures préférées de travail ;
- jours disponibles ;
- durée maximale de travail par jour ;
- pauses entre les sessions ;
- contraintes personnelles ou académiques.

Cela permettrait de générer un planning plus réaliste.

#### Charge de travail maximale par jour

Une amélioration importante serait d’ajouter un plafond strict de charge de travail quotidienne.

Par exemple :

- maximum 2 heures de révision par jour ;
- pas plus de 3 sessions dans une journée ;
- répartition automatique en cas de surcharge ;
- décalage des sessions non prioritaires.

Cette amélioration renforcerait l’objectif anti-cramming.

#### Meilleure prise en compte des résultats de QCM

Les notions ratées après un QCM peuvent être davantage exploitées.

Une future version pourrait :

- relier chaque mauvaise réponse à une notion précise ;
- augmenter la priorité des chapitres associés ;
- générer des micro-sessions ciblées ;
- proposer des ressources complémentaires ;
- adapter le planning selon les erreurs récurrentes.

#### Analyse prédictive

À plus long terme, le système pourrait intégrer une approche plus avancée de recommandation :

- prédiction du risque de retard ;
- estimation du risque d’échec sur un chapitre ;
- recommandation automatique de ressources ;
- adaptation du planning selon les performances passées ;
- identification des périodes de surcharge.

Cette évolution permettrait de transformer le moteur AWRO en véritable assistant pédagogique intelligent.


---



## 11. Annexe – API REST

Cette annexe présente les principales routes utilisées par l’application. Le projet combine des routes **MVC** retournant des vues Thymeleaf et des routes de type **REST** utilisées pour certaines actions dynamiques ou techniques.

Les routes sont protégées selon les rôles utilisateurs :

- `STUDENT` : étudiant connecté ;
- `TEACHER` : enseignant connecté ;
- `ADMIN` : administrateur ;
- utilisateur authentifié : utilisateur connecté, quel que soit son rôle.

---

### 11.1 Routes générales de la plateforme

- `GET /` — Public — Page d’accueil de la plateforme.
- `GET /login` — Public — Page de connexion.
- `POST /login` — Public — Authentification utilisateur.
- `GET /register` — Public — Page d’inscription.
- `POST /register` — Public — Création d’un compte.
- `GET /student/dashboard` — `STUDENT` — Tableau de bord étudiant.
- `GET /teacher/dashboard` — `TEACHER` — Tableau de bord enseignant.
- `GET /admin/dashboard` — `ADMIN` — Tableau de bord administrateur.

---

### 11.2 Routes liées aux cours et ressources

- `GET /student/courses` — `STUDENT` — Liste des cours accessibles à l’étudiant.
- `GET /student/courses/{id}` — `STUDENT` — Détail d’un cours.
- `GET /teacher/courses` — `TEACHER` — Liste des cours de l’enseignant.
- `GET /teacher/courses/new` — `TEACHER` — Formulaire de création d’un cours.
- `POST /teacher/courses` — `TEACHER` — Création d’un cours.
- `GET /teacher/courses/{id}` — `TEACHER` — Détail d’un cours côté enseignant.
- `POST /teacher/courses/{id}/resources` — `TEACHER` — Ajout d’une ressource pédagogique.

---

### 11.3 Routes liées aux quiz et devoirs

- `GET /student/quizzes` — `STUDENT` — Liste des quiz disponibles.
- `GET /student/quizzes/{id}` — `STUDENT` — Affichage d’un quiz.
- `POST /student/quizzes/{id}/submit` — `STUDENT` — Soumission d’une tentative de quiz.
- `GET /teacher/quizzes` — `TEACHER` — Liste des quiz créés par l’enseignant.
- `POST /teacher/quizzes` — `TEACHER` — Création d’un quiz.
- `GET /student/assignments` — `STUDENT` — Liste des devoirs.
- `POST /student/assignments/{id}/submit` — `STUDENT` — Remise d’un devoir.
- `GET /teacher/assignments` — `TEACHER` — Liste des devoirs côté enseignant.

---

### 11.4 Routes ISMS — Intelligent Study Matchmaking System

Ces routes concernent la fonctionnalité de matching intelligent entre étudiants.

- `GET /student/collaboration` — `STUDENT` — Page principale de collaboration étudiante.
- `POST /student/collaboration/profile` — `STUDENT` — Création ou mise à jour du profil de collaboration.
- `POST /student/collaboration/availability` — `STUDENT` — Ajout d’une disponibilité étudiant.
- `POST /student/collaboration/suggestions/generate` — `STUDENT` — Génération automatique de suggestions de collaboration.
- `POST /student/collaboration/suggestions/{id}/accept` — `STUDENT` — Acceptation d’une suggestion reçue.
- `POST /student/collaboration/suggestions/{id}/reject` — `STUDENT` — Refus d’une suggestion reçue.
- `POST /student/collaboration/sessions/{id}/cancel` — `STUDENT` — Annulation d’une session d’étude.
- `POST /student/collaboration/sessions/{id}/complete` — `STUDENT` — Marquer une session comme terminée.
- `GET /teacher/collaboration` — `TEACHER` — Vue enseignant des collaborations.
- `GET /teacher/collaboration/course/{courseId}/suggestions` — `TEACHER` — Suggestions liées à un cours spécifique.

#### Exemple de scénario ISMS

1. L’étudiant accède à `/student/collaboration`.
2. Il configure son profil.
3. Il ajoute une disponibilité.
4. Il génère des suggestions.
5. L’étudiant suggéré accepte la proposition.
6. Une session d’étude est créée.
7. La session peut être enrichie avec Google Maps et synchronisée avec Google Calendar.

---

### 11.5 Routes Google Calendar — ISMS et AWRO

Ces routes permettent de connecter le compte Google Calendar de l’étudiant et de synchroniser les sessions.

- `GET /student/collaboration/google/connect` — `STUDENT` — Redirection vers l’autorisation OAuth Google.
- `GET /student/collaboration/google/callback` — `STUDENT` — Callback OAuth après autorisation Google.
- `POST /student/collaboration/calendar/sync` — `STUDENT` — Synchronisation des sessions avec Google Calendar.

Lorsqu’une session est envoyée vers Google Calendar, le système transmet notamment le titre de la session, la date et l’heure de début, la durée, le lieu, les participants lorsque disponibles et un rappel avant l’événement.

---

### 11.6 Routes Google Maps — ISMS et AWRO

Ces routes permettent d’enrichir les sessions en présentiel avec un lieu réel et un trajet.

- `POST /student/collaboration/maps/sync` — `STUDENT` — Recherche de lieux avec Places API et calcul de trajet avec Routes API.

L’intégration Google Maps permet de récupérer le nom du lieu proposé, l’adresse réelle, la distance depuis le campus, la durée estimée du trajet et le statut de synchronisation Maps.

---

### 11.7 Routes AWRO — Moteur intelligent de charge de travail et révision anti-cramming

Ces routes concernent la fonctionnalité de planification adaptative du travail étudiant.

- `GET /student/planning` — `STUDENT` — Page du planning étudiant.
- `GET /student/planning/events` — `STUDENT` — Récupération des sessions du planning pour FullCalendar.
- `POST /student/planning/generate` — `STUDENT` — Génération automatique du planning de révision.
- `POST /student/planning/{id}/mark-done` — `STUDENT` — Marquer une session comme terminée.
- `POST /student/planning/{id}/mark-missed` — `STUDENT` — Marquer une session comme manquée.
- `POST /student/planning/{id}/reschedule` — `STUDENT` — Replanifier une session.
- `PATCH /teacher/chapters/{id}/coefficient` — `TEACHER` — Modification du coefficient pédagogique d’un chapitre.

#### Exemple de scénario AWRO

1. L’étudiant accède à `/student/planning`.
2. Il clique sur la génération automatique du planning.
3. Le système calcule les chapitres prioritaires.
4. Des sessions `WORK`, `REVISION` ou `MICRO` sont créées.
5. Les sessions sont affichées dans FullCalendar.
6. L’étudiant peut marquer une session comme terminée ou manquée.
7. Une nouvelle révision peut être planifiée automatiquement.

---

### 11.8 Codes de retour possibles

- `200 OK` — Requête traitée avec succès.
- `302 Found` — Redirection après une action MVC.
- `400 Bad Request` — Données invalides.
- `401 Unauthorized` — Utilisateur non authentifié.
- `403 Forbidden` — Rôle insuffisant.
- `404 Not Found` — Ressource introuvable.
- `500 Internal Server Error` — Erreur serveur ou erreur API externe.

---

### 11.9 Exemples de réponses fonctionnelles

#### Exemple de session ISMS synchronisée

- Google Maps : `SUCCESS`.
- Lieu proposé : Bibliothèque de l'UFR Droit et Science politique de l'Université Paris-Nanterre.
- Adresse : Bâtiment Simone Veil, 200 Avenue de la République, 92000 Nanterre.
- Trajet depuis le campus : 19 min.
- Distance : 1355 m.
- Google Calendar : `SUCCESS`.

#### Exemple de planning AWRO

- Session : `MICRO`.
- Chapitre : Base de données.
- Durée : 20 minutes.
- Statut : `PLANNED`.
- Objectif : révision urgente après QCM échoué.

---
