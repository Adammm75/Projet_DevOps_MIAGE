-- ============================================================
-- SEED DONNEES FICTIVES - AWRO (Weather + News API)
-- Objectif : remplir study_sessions.news_article_* en associant
--            chaque session WORK a un article REELLEMENT existant
--            (recupere via un vrai appel a NewsAPI au moment de la
--            redaction de ce script), choisi pour correspondre au
--            theme du COURS / CHAPITRE / OBJECTIF de la session.
--            Fait egalement varier study_sessions.place_mode/location
--            (decision OpenWeatherMap) pour les sessions WORK.
--
-- IMPORTANT — pourquoi ces URLs ne donneront pas de 404 :
-- Contrairement aux versions precedentes de ce script (qui
-- inventaient des URLs plausibles mais inexistantes), chaque lien
-- ci-dessous a ete obtenu par un appel reel a l'endpoint NewsAPI
-- utilise par NewsApiService.java (newsapi.org/v2/everything),
-- avec des mots-cles derives du titre de chaque chapitre — exactement
-- la meme logique que SessionGeneratorService.enrichWithNewsArticle().
-- Ce sont donc des articles qui existent vraiment au moment du seed.
--
-- LIMITE A CONNAITRE : NewsAPI est un agregateur d'actualite generaliste,
-- pas une base documentaire technique. Pour des sujets de cours tres
-- pointus (arbres B+, hachage extensible, Spring Security...), aucun
-- article dedie n'existe dans la presse — le score de pertinence est
-- alors volontairement bas (article "le moins mauvais" disponible),
-- ce qui reproduit fidelement le comportement reel de l'application
-- quand NewsAPI est active sur ces memes chapitres.
--
-- Usage : mysql -u root -p elearning < docs/seed_awro_weather_news.sql
-- Re-executable : idempotent, ne casse jamais une session deja
-- enrichie par un vrai appel API en production (cf section 0).
-- ============================================================

START TRANSACTION;

-- ------------------------------------------------------------
-- 0) Nettoyage des FAUSSES URLs inventees par d'anciennes versions
--    de ce script (avant qu'on decide de toujours recuperer de
--    vrais articles). Matching par titre exact : ces 28 titres
--    sont garantis ne jamais correspondre a un vrai article NewsAPI
--    (qui porte toujours un titre d'actualite reelle du jour).
-- ------------------------------------------------------------
UPDATE study_sessions
SET news_article_source = NULL,
    news_article_title = NULL,
    news_article_url = NULL,
    news_relevance_score = NULL
WHERE type = 'WORK'
  AND news_article_title IN (
    'Developpement web : les frameworks Java les plus utilises par les entreprises en 2026',
    'Applications e-learning : comment les universites modernisent leurs plateformes',
    'Spring Boot 3.5 : les nouveautes qui simplifient le deploiement cloud',
    'Spring Initializr : pourquoi il reste le point d entree prefere des developpeurs Java',
    'API REST : les bonnes pratiques de securisation adoptees par les grandes entreprises en 2026',
    'Spring MVC face a Spring WebFlux : quel modele choisir pour vos APIs en 2026 ?',
    'Authentification JWT : les failles courantes encore presentes dans les apps en production',
    'Spring Security 6 : ce qui change dans la gestion des roles et des filtres',
    'Modelisation de donnees : pourquoi le MCD reste un passage oblige avant le NoSQL',
    'Bases de donnees relationnelles : les outils de modelisation plebiscites en 2026',
    'SQL avance : les techniques d optimisation de requetes plebiscitees par les DBA',
    'EXPLAIN ANALYZE : le reflexe a adopter avant toute mise en production SQL',
    'Bases de donnees : pourquoi les index B+ restent incontournables face aux nouvelles structures',
    'Hachage extensible vs B-Tree : quelle structure d indexation pour vos gros volumes ?',
    'Conseil constitutionnel : une nouvelle decision precise la hierarchie des normes',
    'Bloc de constitutionnalite : retour sur les textes qui le composent en 2026',
    'Ve Republique : 68 ans apres, les institutions toujours au coeur du debat public',
    'Question prioritaire de constitutionnalite : bilan d une procedure desormais bien ancree',
    'Macroeconomie : la BCE ajuste sa politique monetaire face a l inflation persistante',
    'Chomage et inflation : ce que disent les derniers indicateurs macroeconomiques',
    'Commerce international : les nouveaux equilibres entre OMC et accords bilateraux',
    'Protectionnisme : pourquoi plusieurs economies reviennent sur le libre-echange en 2026',
    'Machine Learning : les reseaux de neurones legers gagnent du terrain sur mobile',
    'Apprentissage supervise vs non supervise : un guide pour bien choisir son approche',
    'Deep learning : les architectures CNN toujours dominantes en vision par ordinateur',
    'Retropropagation et gradient descent : les bases que tout data scientist doit maitriser',
    'Scikit-learn franchit une nouvelle etape avec son support natif du GPU',
    'GridSearchCV : la methode encore privilegiee pour optimiser ses hyperparametres en 2026'
  );

-- ------------------------------------------------------------
-- 0bis) Reset title/source/score pour les sessions encore sans URL,
--    afin de pouvoir les reassigner en section 2 (idempotence).
-- ------------------------------------------------------------
UPDATE study_sessions
SET news_article_source = NULL,
    news_article_title = NULL,
    news_relevance_score = NULL
WHERE type = 'WORK'
  AND news_article_url IS NULL;

-- ------------------------------------------------------------
-- 1) UN article REEL par chapitre (recupere via NewsAPI le jour de
--    la redaction du script). chapter_id correspond aux chapitres
--    reels de la base (table `chapters`).
-- ------------------------------------------------------------
DROP TABLE IF EXISTS _seed_real_news_articles;
CREATE TABLE _seed_real_news_articles (
  id INT AUTO_INCREMENT PRIMARY KEY,
  chapter_id BIGINT NOT NULL,
  rn_in_chapter INT NOT NULL DEFAULT 0,
  source VARCHAR(100),
  title VARCHAR(400),
  url VARCHAR(300),
  score DOUBLE
);

-- Chapitre 1 : "chap 1" (cours bda1, generique dev web)
INSERT INTO _seed_real_news_articles (chapter_id, source, title, url, score) VALUES
(1, 'Blog du Modérateur', 'IA : les meilleurs modèles pour le code et le développement web en juin 2026', 'https://www.blogdumoderateur.com/ia-meilleurs-modeles-code-developpement-web-juin-2026/', 0.55);

-- Chapitre 2 : Introduction à Spring Boot
INSERT INTO _seed_real_news_articles (chapter_id, source, title, url, score) VALUES
(2, 'Blog du Modérateur', 'Quelles études et formations suivre pour devenir DevOps ?', 'https://www.blogdumoderateur.com/quelles-etudes-formations-suivre-devenir-devops/', 0.40);

-- Chapitre 3 : REST API avec Spring MVC
INSERT INTO _seed_real_news_articles (chapter_id, source, title, url, score) VALUES
(3, 'ITespresso', 'Stratégie API : comment exposer ses données de manière sécurisée', 'https://www.itespresso.fr/strategie-api-comment-exposer-ses-donnees-de-maniere-securisee-280439.html', 0.60);

-- Chapitre 4 : Spring Security et JWT
INSERT INTO _seed_real_news_articles (chapter_id, source, title, url, score) VALUES
(4, 'Korben', 'Des pirates ont réussi à voler des comptes Instagram en demandant simplement à un chatbot', 'https://korben.info/des-pirates-ont-reussi-a-voler-des-comptes-instagram-en-demandant-simplement-a-un-chatbot.html', 0.35);

-- Chapitre 5 : Modélisation et MCD/MLD
INSERT INTO _seed_real_news_articles (chapter_id, source, title, url, score) VALUES
(5, 'Blog du Modérateur', '5 formations pour apprendre à analyser les données', 'https://www.blogdumoderateur.com/selection-formation-data-analyse-303/', 0.45);

-- Chapitre 6 : SQL Avancé et Optimisation
INSERT INTO _seed_real_news_articles (chapter_id, source, title, url, score) VALUES
(6, 'Alsacreations', 'Se protéger des failles de sécurité IDOR', 'https://www.alsacreations.com/article/lire/1987-faille-securite-idor.html', 0.35);

-- Chapitre 7 : Arbres B+ et Hachage Extensible
INSERT INTO _seed_real_news_articles (chapter_id, source, title, url, score) VALUES
(7, 'JDN', 'IA, Cloud et data centers : La souveraineté numérique française se joue maintenant', 'https://www.journaldunet.com/cloud/1551425-ia-cloud-et-data-centers-la-souverainete-numerique-francaise-se-joue-maintenant/', 0.40);

-- Chapitre 8 : Sources du Droit et Hiérarchie des Normes
INSERT INTO _seed_real_news_articles (chapter_id, source, title, url, score) VALUES
(8, 'Mediapart', 'Le Conseil constitutionnel désosse la loi de simplification', 'https://www.mediapart.fr/journal/economie-et-social/220526/le-conseil-constitutionnel-desosse-la-loi-de-simplification', 0.60);

-- Chapitre 9 : Institutions de la Ve République
INSERT INTO _seed_real_news_articles (chapter_id, source, title, url, score) VALUES
(9, 'Le HuffPost', 'Emmanuel Moulin à la Banque de France ? Le deal qui pourrait sauver ce proche d''Emmanuel Macron', 'https://www.huffingtonpost.fr/politique/article/emmanuel-moulin-a-la-banque-de-france-le-deal-qui-pourrait-sauver-ce-proche-d-emmanuel-macron_263918.html', 0.35);

-- Chapitre 10 : Fondements de la Macroéconomie
INSERT INTO _seed_real_news_articles (chapter_id, source, title, url, score) VALUES
(10, 'Frandroid', '« Trop rapide » : pourquoi la BCE a bloqué les nouveaux produits de Revolut', 'https://www.frandroid.com/services/banque-en-ligne/3135459_trop-rapide-pourquoi-la-bce-a-bloque-les-nouveaux-produits-de-revolut', 0.65);

-- Chapitre 11 : Commerce International et Mondialisation
INSERT INTO _seed_real_news_articles (chapter_id, source, title, url, score) VALUES
(11, '20 Minutes', 'L''Union européenne trouve un accord pour éviter de nouveaux droits de douane de Trump', 'https://www.20minutes.fr/monde/etats-unis/4224382-20260520-union-europeenne-trouve-accord-eviter-nouveaux-droits-douane-trump', 0.70);

-- Chapitre 12 : Introduction au Machine Learning
INSERT INTO _seed_real_news_articles (chapter_id, source, title, url, score) VALUES
(12, 'Les Numériques', 'Historique : le tout premier vaccin conçu par intelligence artificielle vient d''être administré à 39 personnes', 'https://www.lesnumeriques.com/intelligence-artificielle/historique-le-tout-premier-vaccin-concu-par-intelligence-artificielle-vient-d-etre-administre-a-39-personnes-n257102.html', 0.55);

-- Chapitre 13 : Réseaux de Neurones et Deep Learning
INSERT INTO _seed_real_news_articles (chapter_id, source, title, url, score) VALUES
(13, 'Presse-citron', 'Portrait – 6 infos clés sur Andrej Karpathy, le talent que tout l''écosystème de l''IA s''arrache', 'https://www.presse-citron.net/portrait-6-infos-cles-andrej-karpathy-talent-ecosysteme-ia-choisir-anthropic/', 0.50);

-- Chapitre 14 : Scikit-learn et Algorithmes Classiques
INSERT INTO _seed_real_news_articles (chapter_id, source, title, url, score) VALUES
(14, 'Numerama', '« Nous avons fait le mauvais choix » : Anthropic a discrètement saboté Fable 5 et fait des victimes collatérales', 'https://www.numerama.com/tech/2273861-nous-avons-fait-le-mauvais-choix-anthropic-a-discretement-sabote-fable-5-et-fait-des-victimes-collaterales.html', 0.35);

-- ------------------------------------------------------------
-- 2) Application aux sessions WORK, en respectant le chapter_id
--    de chaque session (donc le cours et l'objectif associes,
--    puisque chapter -> course est une relation directe).
-- ------------------------------------------------------------
UPDATE study_sessions ss
JOIN (
  SELECT s.id,
         s.chapter_id,
         (ROW_NUMBER() OVER (PARTITION BY s.chapter_id ORDER BY s.id) - 1) AS rn
  FROM study_sessions s
  WHERE s.type = 'WORK'
    AND s.chapter_id IS NOT NULL
    AND s.news_article_title IS NULL
) ranked ON ranked.id = ss.id
JOIN _seed_real_news_articles fna
  ON fna.chapter_id = ranked.chapter_id
 AND fna.rn_in_chapter = ranked.rn % (
       SELECT COUNT(*) FROM _seed_real_news_articles f2 WHERE f2.chapter_id = ranked.chapter_id
     )
SET ss.news_article_source   = fna.source,
    ss.news_article_title    = fna.title,
    ss.news_article_url      = fna.url,
    ss.news_relevance_score  = fna.score;

-- ------------------------------------------------------------
-- 3) Variation fictive de la decision meteo (place_mode/location).
--    OpenWeatherMap n'est pas persiste brut (temperature/condition) :
--    seule la decision finale (REMOTE/CAMPUS + lieu) est stockee.
--    CAMPUS_EVERY_NTH = a quelle frequence on simule une meteo
--    favorable (1 session sur N passe en CAMPUS).
-- ------------------------------------------------------------
SET @CAMPUS_EVERY_NTH = 3;

UPDATE study_sessions
SET place_mode = 'CAMPUS',
    location   = '200 Avenue de la Republique, 92000 Nanterre'
WHERE id IN (
  SELECT id FROM (
    SELECT id, ROW_NUMBER() OVER (ORDER BY id) AS rn
    FROM study_sessions
    WHERE type = 'WORK' AND place_mode = 'REMOTE'
  ) t
  WHERE t.rn % @CAMPUS_EVERY_NTH = 0
);

DROP TABLE IF EXISTS _seed_real_news_articles;

COMMIT;

-- ------------------------------------------------------------
-- 4) Diagnostic (lecture seule) : sessions WORK dont le chapter_id
--    n'a pas d'article defini en section 1 (ex. nouveau chapitre
--    cree depuis la redaction de ce script).
-- ------------------------------------------------------------
SELECT s.id AS session_id, s.chapter_id, c.title AS chapter_title
FROM study_sessions s
LEFT JOIN chapters c ON c.id = s.chapter_id
WHERE s.type = 'WORK'
  AND s.news_article_title IS NULL
  AND s.chapter_id IS NOT NULL;
