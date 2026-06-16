# Tester AWRO avec OpenWeatherMap et NewsAPI

## 1. Configurer les variables

Le fichier `src/main/resources/application.yml` importe automatiquement `.env`.

Dans `.env`, ajoute ou verifie :

```properties
OPENWEATHER_API_KEY=ta_cle_openweathermap
OPENWEATHER_ENABLED=true
OPENWEATHER_CITY=Paris

NEWSAPI_KEY=ta_cle_newsapi
NEWSAPI_ENABLED=true
NEWSAPI_LANGUAGE=fr
NEWSAPI_PAGE_SIZE=5
```

Les autres integrations restent desactivees par defaut sauf si tu les actives :

```properties
GOOGLE_CALENDAR_ENABLED=false
GOOGLE_MAPS_ENABLED=false
```

## 2. Lancer l'application

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat bootRun
```

Puis ouvrir :

```text
http://localhost:8080
```

## 3. Tester la generation AWRO dans l'interface

1. Connecte-toi avec un compte etudiant.
2. Va sur `http://localhost:8080/student/planning`.
3. Clique sur le bouton de generation automatique des sessions.
4. Verifie que jusqu'a 5 sessions sont creees.
5. Pour les sessions `WORK`, verifie que les champs article NewsAPI sont remplis si NewsAPI retourne un article pertinent.

## 4. Tester par endpoint

Depuis une session navigateur connectee, l'action utilise :

```text
POST /student/planning/generate
```

Le controleur appelle :

```text
SessionGeneratorService.generateSessions(student, 5)
```

## 5. Verifications attendues

- OpenWeatherMap est appele une seule fois avant la boucle de generation.
- Si la meteo est favorable, les sessions sont en `CAMPUS` avec un lieu type `Bibliotheque`.
- Si la meteo est mauvaise ou l'API echoue, les sessions passent en fallback `A domicile` / `REMOTE` / score `0.5`.
- NewsAPI est appelee uniquement pour les sessions `WORK`.
- Si NewsAPI echoue, la session est tout de meme creee sans article.

## 6. Tests automatiques

```powershell
.\gradlew.bat test
```

Les tests AWRO couvrent :

- scoring meteo,
- fallback OpenWeatherMap,
- fallback NewsAPI,
- selection du meilleur article,
- appel meteo unique et NewsAPI seulement pour `WORK`.
