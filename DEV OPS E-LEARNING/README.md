# DEV OPS E-LEARNING
![CI](https://github.com/Adammm75/Projet_DevOps_MIAGE/actions/workflows/ci.yml/badge.svg)
![Docs](https://github.com/Adammm75/Projet_DevOps_MIAGE/actions/workflows/doc.yml/badge.svg)
[![Feature 11 - ISMS](https://img.shields.io/badge/Feature%2011-ISMS%20v1.1-brightgreen)](https://github.com/YassineGOUASMII/last_devops/releases/tag/v1.1)
[![Feature 12 - AWRO](https://img.shields.io/badge/Feature%2012-AWRO%20v2.0-brightgreen)](https://github.com/YassineGOUASMII/last_devops/releases/tag/v2.0)

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.7-brightgreen)
![Gradle](https://img.shields.io/badge/Build-Gradle-blue)
![Docker](https://img.shields.io/badge/Docker-Compose-blue)
![Database](https://img.shields.io/badge/Database-MySQL-lightgrey)

## Présentation du projet

**DEV OPS E-LEARNING** est une plateforme web d’e-learning développée dans le cadre du projet DevOps MIAGE.

L’objectif du projet est de proposer une plateforme moderne, modulaire et sécurisée permettant aux étudiants, enseignants et administrateurs de gérer un environnement d’apprentissage en ligne.

La plateforme permet notamment :

- la gestion des utilisateurs ;
- la gestion des rôles étudiant, enseignant et administrateur ;
- la gestion des cours et ressources pédagogiques ;
- la gestion des quiz et devoirs ;
- le suivi de la progression des étudiants ;
- la détection d’inactivité ;
- l’ajout de fonctionnalités intelligentes et collaboratives ;
- l’exécution du projet dans un environnement reproductible avec Docker.

Le projet repose sur une architecture Spring Boot organisée en couches : contrôleurs, services, repositories, entités JPA et vues Thymeleaf.

---

## Fonctionnalités principales

### Fonctionnalités e-learning

La plateforme propose les fonctionnalités classiques d’un environnement d’apprentissage :

- inscription et connexion des utilisateurs ;
- gestion des rôles avec Spring Security ;
- tableau de bord étudiant ;
- tableau de bord enseignant ;
- gestion des cours ;
- gestion des ressources pédagogiques ;
- gestion des quiz ;
- gestion des devoirs ;
- suivi de progression ;
- notifications ;
- commentaires pédagogiques ;
- rappels enseignants ;
- badges et niveaux.

---

## Nouvelles user stories avancées

Deux nouvelles user stories avancées ont été ajoutées afin de renforcer la valeur pédagogique et intelligente du projet.

---

## Feature 11 — Intelligent Study Matchmaking System — ISMS

L’**Intelligent Study Matchmaking System (ISMS)** est une fonctionnalité de collaboration intelligente entre étudiants.

Son objectif est de proposer automatiquement des partenaires d’étude compatibles à partir :

- des profils de collaboration ;
- des disponibilités ;
- des cours suivis ;
- des préférences de travail ;
- du mode de collaboration souhaité.

### Fonctionnement général

Le fonctionnement de l’ISMS repose sur les étapes suivantes :

1. L’étudiant configure son profil de collaboration.
2. Il ajoute ses disponibilités.
3. Il sélectionne un cours pour lequel il souhaite collaborer.
4. Le moteur de matching recherche des partenaires compatibles.
5. Une suggestion de collaboration est générée.
6. L’étudiant suggéré peut accepter ou refuser la suggestion.
7. Si la suggestion est acceptée, une session d’étude est créée.
8. La session peut être enrichie avec Google Maps.
9. La session peut être synchronisée avec Google Calendar.
10. L’enseignant peut consulter les collaborations liées à ses cours.

### Intégrations ISMS

L’ISMS utilise plusieurs intégrations externes :

- **Google Calendar API** pour synchroniser les sessions d’étude ;
- **Google OAuth 2.0** pour connecter le compte Google de l’étudiant ;
- **Google Places API (New)** pour proposer un lieu d’étude réel ;
- **Google Routes API** pour calculer la distance et la durée de trajet.

### Classes principales ISMS

Entités :

- `CollaborationProfile`
- `StudentAvailability`
- `StudyMatchSuggestion`
- `StudySession`
- `GoogleCalendarConnection`
- `StudySessionExternalIntegration`

Services :

- `CollaborationProfileService`
- `StudentAvailabilityService`
- `MatchingScoreService`
- `StudyMatchingEngineService`
- `StudySessionService`
- `CollaborationNotificationService`
- `GoogleCalendarOAuthService`
- `GoogleCalendarEventService`
- `GoogleMapsStudyLocationService`

Contrôleurs :

- `StudentCollaborationController`
- `TeacherCollaborationController`
- `CollaborationRestController`
- `GoogleCalendarController`

---

## Feature 12 — Adaptive Workload & Revision Orchestrator — AWRO

L’**Adaptive Workload & Revision Orchestrator (AWRO)** est un moteur intelligent de planification du travail étudiant.

Son objectif est d’aider les étudiants à organiser leurs révisions de manière progressive afin d’éviter les révisions de dernière minute, appelées aussi **cramming**.

### Fonctionnement général

Le fonctionnement du moteur AWRO repose sur les étapes suivantes :

1. L’étudiant accède à son planning depuis `/student/planning`.
2. Il génère automatiquement son planning de révision.
3. Le système récupère les cours, chapitres, échéances et données de progression.
4. Un score de priorité est calculé pour chaque chapitre.
5. Les chapitres prioritaires sont sélectionnés.
6. Des sessions de travail sont générées automatiquement.
7. Les sessions sont affichées dans un calendrier FullCalendar.
8. L’étudiant peut marquer une session comme terminée ou manquée.
9. Une session terminée déclenche une nouvelle révision espacée.
10. Une session manquée peut être replanifiée.
11. Un QCM échoué peut déclencher une session urgente de micro-révision.

### Calcul de priorité

Le moteur AWRO utilise la formule suivante :

```text
priorityScore =
0.35 × urgence
+ 0.25 × difficulté
+ 0.20 × oubli
+ 0.20 × coefficient_pédagogique
```

Les critères pris en compte sont :

- l’urgence ;
- la difficulté ;
- l’oubli ;
- le coefficient pédagogique défini par l’enseignant.

### Types de sessions générées

Le moteur peut générer plusieurs types de sessions :

- `WORK` : session de travail approfondi ;
- `REVISION` : session de révision ciblée ;
- `MICRO` : session courte de rappel rapide.

### Classes principales AWRO

Entités :

- `StudySession`
- `ChapterProgress`
- `Chapter`
- `RevisionHistory`
- `FailedNotion`
- `StudySessionExternalIntegration`
- `GoogleCalendarConnection`
- `Notification`

Services :

- `SessionGeneratorService`
- `PriorityScoreService`
- `SpacedRepetitionService`
- `StudentQcmService`
- `ChapterProgressService`
- `GoogleCalendarEventService`
- `GoogleCalendarOAuthService`
- `GoogleMapsStudyLocationService`

Contrôleurs :

- `StudentPlanningController`
- `TeacherChapterController`

Vue :

- `student/planning.html`

---

## Technologies utilisées

| Composant | Technologie |
|---|---|
| Backend | Spring Boot 3.5.7 |
| Langage | Java 21 |
| Build | Gradle |
| Sécurité | Spring Security |
| Frontend | HTML, CSS, JavaScript, Thymeleaf |
| Base de données | MySQL |
| ORM | JPA / Hibernate |
| Conteneurisation | Docker, Docker Compose |
| Calendrier | Google Calendar API |
| Cartographie | Google Maps Platform, Places API, Routes API |
| Planning interactif | FullCalendar |
| Versioning | Git, GitHub |

---

## Architecture du projet

Le projet suit une architecture en couches :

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

Les responsabilités sont séparées ainsi :

- `controllers/` : gestion des routes HTTP ;
- `services/` : logique métier ;
- `repositories/` : accès aux données avec Spring Data JPA ;
- `entities/` : entités persistées en base ;
- `config/` : configuration applicative ;
- `security/` : configuration de Spring Security ;
- `resources/templates/` : vues Thymeleaf ;
- `resources/static/` : fichiers CSS, JavaScript et ressources statiques.

---

## Prérequis

Avant de lancer le projet, il faut installer :

- Java 21 ;
- Gradle ou utiliser le wrapper Gradle fourni ;
- Docker ;
- Docker Compose ;
- Git ;
- un navigateur web.

---

## Installation

Cloner le dépôt :

```bash
git clone https://github.com/YassineGOUASMII/last_devops.git
```

Entrer dans le projet :

```bash
cd last_devops/"DEV OPS E-LEARNING"
```

---

## Configuration

La configuration principale se trouve dans :

```text
src/main/resources/application.properties
```

Exemple de configuration locale :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/devops_learning
spring.datasource.username=root
spring.datasource.password=root
spring.jpa.hibernate.ddl-auto=update

server.port=8080
```

---

## Configuration Google Calendar et Google Maps

Les fonctionnalités Google Calendar et Google Maps utilisent des clés externes.

Exemple sans valeurs sensibles :

```properties
# Google Calendar
isms.google.calendar-enabled=true
isms.google.client-id=YOUR_GOOGLE_CLIENT_ID
isms.google.client-secret=YOUR_GOOGLE_CLIENT_SECRET
isms.google.redirect-uri=http://localhost:8080/student/collaboration/google/callback
isms.google.event-reminder-minutes=30

# Google Maps / Places / Routes
isms.google.maps-enabled=true
isms.google.maps-api-key=YOUR_GOOGLE_MAPS_API_KEY
isms.google.default-campus-address=200 Avenue de la République, 92000 Nanterre, France
```

Les vraies clés API ne doivent pas être publiées dans le dépôt GitHub.

---

## Lancement avec Docker

Depuis le dossier du projet :

```bash
docker compose up --build
```

Ou en arrière-plan :

```bash
docker compose up -d
```

Pour arrêter les conteneurs :

```bash
docker compose down
```

Pour consulter les logs :

```bash
docker compose logs -f
```

---

## Lancement local avec Gradle

Sous Linux ou macOS :

```bash
./gradlew bootRun
```

Sous Windows PowerShell :

```powershell
.\gradlew bootRun
```

L’application est ensuite accessible à l’adresse :

```text
http://localhost:8080
```

---

## Commandes utiles

Compiler le projet sans lancer les tests :

```bash
./gradlew clean build -x test
```

Sous Windows :

```powershell
.\gradlew clean build -x test
```

Lancer les tests :

```bash
./gradlew test
```

Sous Windows :

```powershell
.\gradlew test
```

Nettoyer le projet :

```bash
./gradlew clean
```

---

## Accès principaux

| Page | URL |
|---|---|
| Accueil | `http://localhost:8080` |
| Connexion | `http://localhost:8080/login` |
| Dashboard étudiant | `http://localhost:8080/student/dashboard` |
| Dashboard enseignant | `http://localhost:8080/teacher/dashboard` |
| Collaboration ISMS étudiant | `http://localhost:8080/student/collaboration` |
| Collaboration ISMS enseignant | `http://localhost:8080/teacher/collaboration` |
| Planning AWRO étudiant | `http://localhost:8080/student/planning` |

---

## Endpoints principaux

### ISMS

```text
GET   /student/collaboration
POST  /student/collaboration/profile
POST  /student/collaboration/availability
POST  /student/collaboration/suggestions/generate
POST  /student/collaboration/suggestions/{id}/accept
POST  /student/collaboration/suggestions/{id}/reject
POST  /student/collaboration/sessions/{id}/cancel
POST  /student/collaboration/sessions/{id}/complete
GET   /teacher/collaboration
GET   /teacher/collaboration/course/{courseId}/suggestions
```

### Google Calendar

```text
GET   /student/collaboration/google/connect
GET   /student/collaboration/google/callback
POST  /student/collaboration/calendar/sync
```

### Google Maps

```text
POST  /student/collaboration/maps/sync
```

### AWRO

```text
GET   /student/planning
GET   /student/planning/events
POST  /student/planning/generate
POST  /student/planning/{id}/mark-done
POST  /student/planning/{id}/mark-missed
POST  /student/planning/{id}/reschedule
PATCH /teacher/chapters/{id}/coefficient
```

---

## Documentation

La documentation principale du projet se trouve dans :

```text
docs/report.md
docs/report.pdf
```

Les diagrammes UML sont stockés dans :

```text
docs/assets/
docs/uml/
```

Pour générer le PDF avec Docker depuis le dossier `docs` :

```powershell
docker run --rm -v "${PWD}:/data" -w /data pandoc/latex:latest -f markdown-yaml_metadata_block report.md -o report.pdf --pdf-engine=xelatex -V geometry:margin=1.5cm -V fontsize=10pt
```

---

## Tests réalisés

Les tests et validations portent principalement sur :

- la compilation du projet ;
- le lancement de l’application ;
- la connexion utilisateur ;
- l’accès aux pages étudiant et enseignant ;
- la génération des suggestions ISMS ;
- l’acceptation et le refus des suggestions ;
- la création de sessions d’étude ;
- la synchronisation Google Calendar ;
- la recherche de lieux avec Google Maps ;
- la génération du planning AWRO ;
- l’affichage du planning avec FullCalendar ;
- la replanification des sessions manquées.

---

## Valeur ajoutée du projet

Le projet apporte une valeur ajoutée importante par rapport à une plateforme e-learning classique.

L’ISMS ajoute une dimension collaborative :

- entraide entre étudiants ;
- matching automatique ;
- sessions d’étude planifiées ;
- suivi enseignant ;
- intégration Google Calendar et Google Maps.

L’AWRO ajoute une dimension organisationnelle et pédagogique :

- planification intelligente ;
- répétition espacée ;
- prévention du cramming ;
- prise en compte des résultats de QCM ;
- génération automatique de sessions de travail.

Ces fonctionnalités transforment la plateforme en outil d’accompagnement intelligent pour les étudiants.

---

## Limites actuelles

Certaines limites restent présentes :

- certaines fonctionnalités sont encore principalement validées par tests manuels ;
- les clés Google Calendar et Google Maps doivent être configurées manuellement ;
- l’intégration Google Calendar dépend d’un compte Google autorisé ;
- la vérification automatique des conflits Google Calendar peut être améliorée ;
- la génération AWRO utilise encore certains créneaux par défaut ;
- l’ISMS propose principalement un matching entre deux étudiants ;
- les tests automatisés peuvent être renforcés.

---

## Auteurs

- GOUASMI Yassine
- SAKHO Moussa
- MEKKIOU Adam

Formation : Master 1 MIAGE  
Encadrant : Pascal Poizat

---

## Licence

Projet réalisé dans un cadre universitaire.
