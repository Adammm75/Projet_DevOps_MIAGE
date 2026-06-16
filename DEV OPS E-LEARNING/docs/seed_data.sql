-- ============================================================
-- SCRIPT DE DONNÉES FACTICES - BASE ELEARNING
-- Exécuter dans phpMyAdmin ou via MySQL CLI
-- ============================================================

SET FOREIGN_KEY_CHECKS = 0;
SET SQL_MODE = 'NO_AUTO_VALUE_ON_ZERO';

-- ============================================================
-- 1. NOUVEAUX UTILISATEURS
-- ============================================================
INSERT IGNORE INTO `users` (`id`, `email`, `password`, `first_name`, `last_name`, `created_at`, `phone`) VALUES
(23, 'sophie.dupont@elearning.com',    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkW', 'Sophie',  'Dupont',    '2026-01-15 08:00:00', '+33601234500'),
(24, 'marc.leblond@elearning.com',     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkW', 'Marc',    'Leblond',   '2026-01-15 08:00:00', '+33601234501'),
(25, 'julie.martin@student.fr',        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkW', 'Julie',   'Martin',    '2026-02-01 09:00:00', NULL),
(26, 'kevin.garcia@student.fr',        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkW', 'Kevin',   'Garcia',    '2026-02-01 09:00:00', NULL),
(27, 'noemie.lambert@student.fr',      '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkW', 'Noemie',  'Lambert',   '2026-02-01 09:00:00', NULL),
(28, 'theo.rousseau@student.fr',       '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkW', 'Theo',    'Rousseau',  '2026-02-01 09:00:00', NULL),
(29, 'camille.petit@student.fr',       '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkW', 'Camille', 'Petit',     '2026-02-01 09:00:00', NULL),
(30, 'lucas.bernard@student.fr',       '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkW', 'Lucas',   'Bernard',   '2026-02-01 09:00:00', NULL);

-- Roles
INSERT IGNORE INTO `user_roles` (`user_id`, `role_id`) VALUES
(23, 2),(24, 2),
(25, 3),(26, 3),(27, 3),(28, 3),(29, 3),(30, 3);

-- ============================================================
-- 2. QCM QUESTIONS & OPTIONS (pour qcms 2001, 2002, 2003)
-- ============================================================
INSERT IGNORE INTO `qcm_questions` (`id`, `qcm_id`, `texte`, `texte_question`, `type`, `type_question`, `points`, `ordre`, `position`) VALUES
(2112, 2001, 'Quel est le port par defaut de Spring Boot ?',          'Quel est le port par defaut de Spring Boot ?',          'CHOIX_SIMPLE', 'CHOIX_SIMPLE', 2.00, 1, 1),
(2113, 2001, 'Quelle annotation demarre une app Spring Boot ?',       'Quelle annotation demarre une app Spring Boot ?',       'CHOIX_SIMPLE', 'CHOIX_SIMPLE', 2.00, 2, 2),
(2114, 2001, 'Quel fichier contient la configuration Spring Boot ?',  'Quel fichier contient la configuration Spring Boot ?',  'CHOIX_SIMPLE', 'CHOIX_SIMPLE', 2.00, 3, 3),
(2115, 2002, 'Quel verbe HTTP cree une ressource ?',                  'Quel verbe HTTP cree une ressource ?',                  'CHOIX_SIMPLE', 'CHOIX_SIMPLE', 2.00, 1, 1),
(2116, 2002, 'Quel code HTTP signifie "Non trouve" ?',                'Quel code HTTP signifie "Non trouve" ?',                'CHOIX_SIMPLE', 'CHOIX_SIMPLE', 2.00, 2, 2),
(2117, 2002, 'Quelle annotation Spring mappe une requete GET ?',      'Quelle annotation Spring mappe une requete GET ?',      'CHOIX_SIMPLE', 'CHOIX_SIMPLE', 2.00, 3, 3),
(2118, 2003, 'Quelle commande SQL supprime une table ?',              'Quelle commande SQL supprime une table ?',              'CHOIX_SIMPLE', 'CHOIX_SIMPLE', 2.00, 1, 1),
(2119, 2003, 'Quel mot-cle SQL evite les doublons ?',                 'Quel mot-cle SQL evite les doublons ?',                 'CHOIX_SIMPLE', 'CHOIX_SIMPLE', 2.00, 2, 2),
(2120, 2003, 'Quelle clause SQL filtre les groupes ?',                'Quelle clause SQL filtre les groupes ?',                'CHOIX_SIMPLE', 'CHOIX_SIMPLE', 2.00, 3, 3);

INSERT IGNORE INTO `qcm_options` (`id`, `question_id`, `texte`, `texte_option`, `est_correcte`, `ordre`) VALUES
-- Q2112 port Spring Boot
(37, 2112, '3000', '3000', 0, 1),(38, 2112, '8080', '8080', 1, 2),(39, 2112, '8000', '8000', 0, 3),(40, 2112, '4200', '4200', 0, 4),
-- Q2113 annotation
(41, 2113, '@SpringBootApplication', '@SpringBootApplication', 1, 1),(42, 2113, '@EnableSpring', '@EnableSpring', 0, 2),(43, 2113, '@RunWith', '@RunWith', 0, 3),(44, 2113, '@Component', '@Component', 0, 4),
-- Q2114 fichier config
(45, 2114, 'config.xml', 'config.xml', 0, 1),(46, 2114, 'application.properties', 'application.properties', 1, 2),(47, 2114, 'spring.config', 'spring.config', 0, 3),(48, 2114, 'boot.yml', 'boot.yml', 0, 4),
-- Q2115 verbe HTTP
(49, 2115, 'GET', 'GET', 0, 1),(50, 2115, 'DELETE', 'DELETE', 0, 2),(51, 2115, 'POST', 'POST', 1, 3),(52, 2115, 'PUT', 'PUT', 0, 4),
-- Q2116 code 404
(53, 2116, '200', '200', 0, 1),(54, 2116, '301', '301', 0, 2),(55, 2116, '404', '404', 1, 3),(56, 2116, '500', '500', 0, 4),
-- Q2117 @GetMapping
(57, 2117, '@RequestMapping', '@RequestMapping', 0, 1),(58, 2117, '@GetMapping', '@GetMapping', 1, 2),(59, 2117, '@ResponseBody', '@ResponseBody', 0, 3),(60, 2117, '@PathVariable', '@PathVariable', 0, 4),
-- Q2118 DROP TABLE
(61, 2118, 'DELETE TABLE', 'DELETE TABLE', 0, 1),(62, 2118, 'REMOVE TABLE', 'REMOVE TABLE', 0, 2),(63, 2118, 'DROP TABLE', 'DROP TABLE', 1, 3),(64, 2118, 'TRUNCATE', 'TRUNCATE', 0, 4),
-- Q2119 DISTINCT
(65, 2119, 'UNIQUE', 'UNIQUE', 0, 1),(66, 2119, 'DISTINCT', 'DISTINCT', 1, 2),(67, 2119, 'FILTER', 'FILTER', 0, 3),(68, 2119, 'GROUP', 'GROUP', 0, 4),
-- Q2120 HAVING
(69, 2120, 'WHERE', 'WHERE', 0, 1),(70, 2120, 'FILTER BY', 'FILTER BY', 0, 2),(71, 2120, 'HAVING', 'HAVING', 1, 3),(72, 2120, 'GROUP BY', 'GROUP BY', 0, 4);

-- ============================================================
-- 3. QCM_CLASSES
-- ============================================================
INSERT IGNORE INTO `qcm_classes` (`id`, `qcm_id`, `classe_id`, `date_affectation`) VALUES
(7,  2001, 7, '2026-02-23 09:00:00'),
(8,  2001, 4, '2026-02-23 09:00:00'),
(9,  2002, 7, '2026-02-23 09:00:00'),
(10, 2002, 4, '2026-02-23 09:00:00'),
(11, 2003, 7, '2026-02-23 09:00:00'),
(12, 2003, 4, '2026-02-23 09:00:00'),
(13, 2004, 4, '2026-03-05 09:53:56');

-- ============================================================
-- 4. QCM_TENTATIVES supplementaires
-- ============================================================
INSERT IGNORE INTO `qcm_tentatives` (`id`, `qcm_id`, `etudiant_id`, `date_debut`, `date_fin`, `score`, `score_max`, `statut`) VALUES
(8008, 2001, 21, '2026-02-20 14:00:00', '2026-02-20 14:18:00', 16.00, 20.00, 'TERMINE'),
(8009, 2001, 4,  '2026-02-21 09:00:00', '2026-02-21 09:20:00', 14.00, 20.00, 'TERMINE'),
(8010, 2002, 4,  '2026-02-22 10:00:00', '2026-02-22 10:19:00', 12.00, 20.00, 'TERMINE'),
(8011, 2003, 10, '2026-02-23 14:00:00', '2026-02-23 14:22:00', 18.00, 20.00, 'TERMINE'),
(8012, 2003, 11, '2026-02-24 09:00:00', '2026-02-24 09:18:00', 13.00, 20.00, 'TERMINE'),
(8013, 2001, 5,  '2026-03-01 10:00:00', '2026-03-01 10:15:00', 17.00, 20.00, 'TERMINE'),
(8014, 2002, 6,  '2026-03-02 11:00:00', '2026-03-02 11:20:00', 15.00, 20.00, 'TERMINE');

-- ============================================================
-- 5. QCM_REPONSES
-- ============================================================
INSERT IGNORE INTO `qcm_reponses` (`id`, `tentative_id`, `question_id`, `option_id`, `reponse_texte`, `est_correcte`, `points_obtenus`) VALUES
-- tentative 8001 (etudiant 19, qcm 2001 -> questions 2112,2113,2114)
(1, 8001, 2112, 38, NULL, 1, 2.00),(2, 8001, 2113, 41, NULL, 1, 2.00),(3, 8001, 2114, 47, NULL, 0, 0.00),
-- tentative 8002 (etudiant 20, qcm 2001)
(4, 8002, 2112, 38, NULL, 1, 2.00),(5, 8002, 2113, 41, NULL, 1, 2.00),(6, 8002, 2114, 46, NULL, 1, 2.00),
-- tentative 8003 (etudiant 20, qcm 2002 -> questions 2115,2116,2117)
(7, 8003, 2115, 51, NULL, 1, 2.00),(8, 8003, 2116, 55, NULL, 1, 2.00),(9, 8003, 2117, 58, NULL, 1, 2.00),
-- tentative 8004 (etudiant 20, qcm 2003 -> questions 2118,2119,2120)
(10, 8004, 2118, 63, NULL, 1, 2.00),(11, 8004, 2119, 66, NULL, 1, 2.00),(12, 8004, 2120, 71, NULL, 1, 2.00),
-- tentative 8005 (etudiant 10, qcm 2001)
(13, 8005, 2112, 38, NULL, 1, 2.00),(14, 8005, 2113, 42, NULL, 0, 0.00),(15, 8005, 2114, 46, NULL, 1, 2.00),
-- tentative 8006 (etudiant 10, qcm 2002)
(16, 8006, 2115, 49, NULL, 0, 0.00),(17, 8006, 2116, 55, NULL, 1, 2.00),(18, 8006, 2117, 58, NULL, 1, 2.00),
-- tentative 8007 (etudiant 11, qcm 2001)
(19, 8007, 2112, 37, NULL, 0, 0.00),(20, 8007, 2113, 41, NULL, 1, 2.00),(21, 8007, 2114, 45, NULL, 0, 0.00),
-- tentative 8008 (etudiant 21, qcm 2001)
(22, 8008, 2112, 38, NULL, 1, 2.00),(23, 8008, 2113, 41, NULL, 1, 2.00),(24, 8008, 2114, 46, NULL, 1, 2.00),
-- tentative 8009 (etudiant 4, qcm 2001)
(25, 8009, 2112, 38, NULL, 1, 2.00),(26, 8009, 2113, 42, NULL, 0, 0.00),(27, 8009, 2114, 46, NULL, 1, 2.00),
-- tentative 8011 (etudiant 10, qcm 2003)
(28, 8011, 2118, 63, NULL, 1, 2.00),(29, 8011, 2119, 66, NULL, 1, 2.00),(30, 8011, 2120, 71, NULL, 1, 2.00),
-- tentative 8013 (etudiant 5, qcm 2001)
(31, 8013, 2112, 38, NULL, 1, 2.00),(32, 8013, 2113, 41, NULL, 1, 2.00),(33, 8013, 2114, 46, NULL, 1, 2.00),
-- tentative 8014 (etudiant 6, qcm 2002)
(34, 8014, 2115, 51, NULL, 1, 2.00),(35, 8014, 2116, 55, NULL, 1, 2.00),(36, 8014, 2117, 57, NULL, 0, 0.00);

-- ============================================================
-- 6. COURSE_PROGRESS
-- ============================================================
INSERT IGNORE INTO `course_progress` (`id`, `completed`, `last_updated`, `progress_percentage`, `qcm_average`, `course_id`, `user_id`) VALUES
(1,  b'0', '2026-03-10 10:00:00.000000', 65.5,  14.5, 1, 5),
(2,  b'0', '2026-03-08 09:00:00.000000', 40.0,  12.0, 1, 6),
(3,  b'1', '2026-03-01 12:00:00.000000', 100.0, 17.0, 2, 20),
(4,  b'0', '2026-03-05 15:00:00.000000', 75.0,  15.5, 1, 20),
(5,  b'0', '2026-03-04 14:00:00.000000', 50.0,  13.0, 2, 19),
(6,  b'0', '2026-03-06 11:00:00.000000', 80.0,  16.0, 4, 10),
(7,  b'0', '2026-03-05 10:00:00.000000', 55.0,  14.0, 4, 11),
(8,  b'1', '2026-03-21 22:45:00.000000', 100.0, 18.0, 8912585819139254770, 21),
(9,  b'0', '2026-03-05 10:00:00.000000', 30.0,   0.0, 8912585819139254771, 4),
(10, b'0', '2026-03-04 14:00:00.000000', 60.0,  15.0, 8912585819139254770, 10);

-- ============================================================
-- 7. USER_COURSE_STEPS
-- step_name: COURSE_CONTENT, KEY_POINTS, QUIZ, SUMMARY, COMPLETED
-- status: TODO, IN_PROGRESS, DONE
-- ============================================================
INSERT IGNORE INTO `user_course_steps` (`id`, `course_id`, `last_updated`, `status`, `step_name`, `user_id`) VALUES
-- etudiant 21, cours 1 (completé)
(1,  1, '2026-03-01 10:00:00.000000', 'DONE',        'COURSE_CONTENT', 21),
(2,  1, '2026-03-02 11:00:00.000000', 'DONE',        'KEY_POINTS',     21),
(3,  1, '2026-03-03 14:00:00.000000', 'DONE',        'QUIZ',           21),
(4,  1, '2026-03-04 10:00:00.000000', 'DONE',        'SUMMARY',        21),
(5,  1, '2026-03-05 09:00:00.000000', 'DONE',        'COMPLETED',      21),
-- etudiant 21, cours BDA1
(6,  8912585819139254770, '2026-03-10 10:00:00.000000', 'DONE', 'COURSE_CONTENT', 21),
(7,  8912585819139254770, '2026-03-11 11:00:00.000000', 'DONE', 'KEY_POINTS',     21),
(8,  8912585819139254770, '2026-03-12 14:00:00.000000', 'DONE', 'QUIZ',           21),
(9,  8912585819139254770, '2026-03-13 10:00:00.000000', 'DONE', 'SUMMARY',        21),
(10, 8912585819139254770, '2026-03-21 22:45:00.000000', 'DONE', 'COMPLETED',      21),
-- etudiant 20, cours 1 (en cours)
(11, 1, '2026-02-20 10:00:00.000000', 'DONE',        'COURSE_CONTENT', 20),
(12, 1, '2026-02-22 11:00:00.000000', 'DONE',        'KEY_POINTS',     20),
(13, 1, '2026-02-25 14:00:00.000000', 'IN_PROGRESS', 'QUIZ',           20),
(14, 1, NULL,                         'TODO',        'SUMMARY',        20),
(15, 1, NULL,                         'TODO',        'COMPLETED',      20),
-- etudiant 20, cours 2 (completé)
(16, 2, '2026-02-20 10:00:00.000000', 'DONE', 'COURSE_CONTENT', 20),
(17, 2, '2026-02-22 11:00:00.000000', 'DONE', 'KEY_POINTS',     20),
(18, 2, '2026-02-25 14:00:00.000000', 'DONE', 'QUIZ',           20),
(19, 2, '2026-03-01 10:00:00.000000', 'DONE', 'SUMMARY',        20),
(20, 2, '2026-03-01 12:00:00.000000', 'DONE', 'COMPLETED',      20),
-- etudiant 5, cours 1
(21, 1, '2026-02-15 09:00:00.000000', 'DONE',        'COURSE_CONTENT', 5),
(22, 1, '2026-02-18 11:00:00.000000', 'DONE',        'KEY_POINTS',     5),
(23, 1, '2026-02-22 14:00:00.000000', 'DONE',        'QUIZ',           5),
(24, 1, '2026-02-25 10:00:00.000000', 'IN_PROGRESS', 'SUMMARY',        5),
(25, 1, NULL,                         'TODO',        'COMPLETED',      5),
-- etudiant 10, cours BDA1
(26, 8912585819139254770, '2026-02-20 09:00:00.000000', 'DONE',        'COURSE_CONTENT', 10),
(27, 8912585819139254770, '2026-02-22 11:00:00.000000', 'DONE',        'KEY_POINTS',     10),
(28, 8912585819139254770, '2026-02-25 14:00:00.000000', 'DONE',        'QUIZ',           10),
(29, 8912585819139254770, '2026-03-01 10:00:00.000000', 'IN_PROGRESS', 'SUMMARY',        10),
(30, 8912585819139254770, NULL,                         'TODO',        'COMPLETED',      10),
-- etudiant 4, cours MAPC1
(31, 8912585819139254771, '2026-03-01 09:00:00.000000', 'DONE', 'COURSE_CONTENT', 4),
(32, 8912585819139254771, NULL, 'TODO', 'KEY_POINTS', 4),
(33, 8912585819139254771, NULL, 'TODO', 'QUIZ',       4),
(34, 8912585819139254771, NULL, 'TODO', 'SUMMARY',    4),
(35, 8912585819139254771, NULL, 'TODO', 'COMPLETED',  4),
-- etudiant 19, cours 2
(36, 2, '2026-02-10 10:00:00.000000', 'DONE',        'COURSE_CONTENT', 19),
(37, 2, '2026-02-15 11:00:00.000000', 'IN_PROGRESS', 'KEY_POINTS',     19),
(38, 2, NULL, 'TODO', 'QUIZ',      19),
(39, 2, NULL, 'TODO', 'SUMMARY',   19),
(40, 2, NULL, 'TODO', 'COMPLETED', 19);

-- ============================================================
-- 8. USER_COURSE_COMPLETION supplementaire
-- ============================================================
INSERT IGNORE INTO `user_course_completion` (`id`, `is_completed`, `completed_at`, `updated_at`, `course_id`, `user_id`) VALUES
(6005, b'0', NULL, '2026-03-10 10:00:00.000000', 1, 5),
(6006, b'0', NULL, '2026-03-08 09:00:00.000000', 1, 19),
(6007, b'0', NULL, '2026-03-06 11:00:00.000000', 4, 10),
(6008, b'0', NULL, '2026-03-04 14:00:00.000000', 4, 11);

-- ============================================================
-- 9. COLLABORATION_PROFILES
-- ============================================================
INSERT IGNORE INTO `collaboration_profiles` (`id`, `learning_goal`, `matching_enabled`, `max_travel_minutes`, `max_weekly_tutoring`, `preferred_group_size`, `preferred_place_mode`, `updated_at`, `student_id`) VALUES
(2, 'Ameliorer mes bases en SQL et algorithmique',        b'1', 45, 4, 3, 'REMOTE', '2026-02-15 10:00:00.000000', 21),
(3, 'Preparer les examens de Machine Learning',           b'1', 30, 2, 2, 'BOTH',   '2026-02-16 11:00:00.000000', 20),
(4, 'Reviser le droit constitutionnel',                   b'0', 60, 3, 4, 'CAMPUS', '2026-02-17 09:00:00.000000', 4),
(5, 'Progresser en developpement web Spring Boot',        b'1', 20, 5, 2, 'REMOTE', '2026-02-18 14:00:00.000000', 5),
(6, 'Decouvrir les bases de donnees avancees',            b'1', 30, 3, 3, 'BOTH',   '2026-02-19 10:00:00.000000', 19);

-- ============================================================
-- 10. STUDENT_AVAILABILITIES
-- ============================================================
INSERT IGNORE INTO `student_availabilities` (`id`, `active`, `created_at`, `day_of_week`, `end_time`, `place_mode`, `start_time`, `updated_at`, `student_id`) VALUES
(2,  b'1', '2026-02-15 10:00:00.000000', 'MONDAY',    '18:00:00.000000', 'REMOTE', '14:00:00.000000', '2026-02-15 10:00:00.000000', 21),
(3,  b'1', '2026-02-15 10:00:00.000000', 'WEDNESDAY', '17:00:00.000000', 'BOTH',   '09:00:00.000000', '2026-02-15 10:00:00.000000', 21),
(4,  b'1', '2026-02-16 11:00:00.000000', 'TUESDAY',   '20:00:00.000000', 'REMOTE', '16:00:00.000000', '2026-02-16 11:00:00.000000', 20),
(5,  b'1', '2026-02-16 11:00:00.000000', 'THURSDAY',  '18:00:00.000000', 'CAMPUS', '10:00:00.000000', '2026-02-16 11:00:00.000000', 20),
(6,  b'1', '2026-02-17 09:00:00.000000', 'MONDAY',    '19:00:00.000000', 'BOTH',   '15:00:00.000000', '2026-02-17 09:00:00.000000', 4),
(7,  b'1', '2026-02-17 09:00:00.000000', 'FRIDAY',    '17:00:00.000000', 'CAMPUS', '09:00:00.000000', '2026-02-17 09:00:00.000000', 4),
(8,  b'1', '2026-02-18 14:00:00.000000', 'TUESDAY',   '21:00:00.000000', 'REMOTE', '18:00:00.000000', '2026-02-18 14:00:00.000000', 5),
(9,  b'1', '2026-02-18 14:00:00.000000', 'SATURDAY',  '16:00:00.000000', 'BOTH',   '10:00:00.000000', '2026-02-18 14:00:00.000000', 5),
(10, b'1', '2026-02-19 10:00:00.000000', 'WEDNESDAY', '20:00:00.000000', 'REMOTE', '14:00:00.000000', '2026-02-19 10:00:00.000000', 19),
(11, b'1', '2026-02-20 09:00:00.000000', 'MONDAY',    '18:00:00.000000', 'BOTH',   '09:00:00.000000', '2026-02-20 09:00:00.000000', 6);

-- ============================================================
-- 11. STUDY_MATCH_SUGGESTIONS
-- ============================================================
INSERT IGNORE INTO `study_match_suggestions` (`id`, `availability_score`, `balance_score`, `common_slot_label`, `created_at`, `logistic_score`, `match_score`, `mode`, `pedagogical_score`, `place_mode`, `proposed_day_of_week`, `proposed_duration_minutes`, `proposed_location`, `proposed_start_time`, `reason`, `responded_at`, `status`, `course_id`, `requester_id`, `suggested_student_id`) VALUES
(1, 0.85, 0.72, 'Lundi 14h-16h',    '2026-03-01 10:00:00.000000', 0.90, 0.82, 'PEER_REVISION',  0.78, 'REMOTE', 'MONDAY',    90,  NULL,                                             '14:00:00.000000', 'Profils similaires, disponibilites compatibles',          '2026-03-02 09:00:00.000000', 'ACCEPTED', 1,                       21, 20),
(2, 0.70, 0.65, 'Mercredi 14h-16h', '2026-03-02 11:00:00.000000', 0.80, 0.72, 'PEER_TUTORING',  0.88, 'BOTH',   'WEDNESDAY', 60,  '200 Avenue de la Republique, 92000 Nanterre',    '14:00:00.000000', 'Tutoring recommande, niveau superieur detecte',           NULL,                         'PENDING',  2,                       5,  19),
(3, 0.60, 0.80, 'Jeudi 10h-12h',    '2026-03-03 09:00:00.000000', 0.75, 0.70, 'FLASH_SESSION',  0.65, 'REMOTE', 'THURSDAY',  45,  NULL,                                             '10:00:00.000000', 'Session courte avant examen',                             '2026-03-04 08:00:00.000000', 'REJECTED', 4,                       10, 11),
(4, 0.92, 0.88, 'Mardi 16h-18h',    '2026-03-05 14:00:00.000000', 0.85, 0.89, 'PEER_REVISION',  0.92, 'CAMPUS', 'TUESDAY',   120, '200 Avenue de la Republique, 92000 Nanterre',    '16:00:00.000000', 'Excellente compatibilite de profil et objectifs communs', NULL,                         'PENDING',  8912585819139254770, 4,  21),
(5, 0.55, 0.60, 'Samedi 10h-12h',   '2026-03-06 09:00:00.000000', 0.50, 0.55, 'TARGETED_GROUP', 0.65, 'REMOTE', 'SATURDAY',  90,  NULL,                                             '10:00:00.000000', 'Groupe cible pour revision Machine Learning',             NULL,                         'EXPIRED',  5,                       21, 5);

-- ============================================================
-- 12. STUDY_SESSIONS
-- ============================================================
INSERT IGNORE INTO `study_sessions` (`id`, `created_at`, `duration_minutes`, `learning_objective`, `location`, `meeting_link`, `mode`, `place_mode`, `scheduled_for`, `status`, `course_id`, `student_a_id`, `student_b_id`, `suggestion_id`) VALUES
(1, '2026-03-03 10:00:00.000000', 90,  'Reviser REST API et annotations Spring', NULL,                                          'https://meet.google.com/abc-def-ghi',       'PEER_REVISION',  'REMOTE', '2026-03-05 14:00:00.000000', 'DONE',      1,                       21, 20, 1),
(2, '2026-03-08 11:00:00.000000', 60,  'SQL complexe et indexes',                '200 Avenue de la Republique, 92000 Nanterre', NULL,                                        'PEER_TUTORING',  'CAMPUS', '2026-03-10 14:00:00.000000', 'PLANNED',   2,                       5,  19, NULL),
(3, '2026-03-10 09:00:00.000000', 120, 'Preparer examen Machine Learning',       NULL,                                          'https://teams.microsoft.com/l/meetup/xyz123','PEER_REVISION',  'REMOTE', '2026-03-15 10:00:00.000000', 'PLANNED',   5,                       21, 5,  NULL),
(4, '2026-03-12 14:00:00.000000', 45,  'Flash session avant QCM BDA',            NULL,                                          'https://meet.google.com/jkl-mno-pqr',       'FLASH_SESSION',  'REMOTE', '2026-03-14 09:00:00.000000', 'CANCELLED', 8912585819139254770, 4,  21, NULL);

-- ============================================================
-- 13. STUDY_SESSION_EXTERNAL_INTEGRATIONS
-- ============================================================
INSERT IGNORE INTO `study_session_external_integrations` (`id`, `calendar_enabled`, `calendar_event_created`, `calendar_event_id`, `calendar_html_link`, `created_at`, `integration_status`, `last_error`, `maps_enabled`, `maps_last_error`, `maps_status`, `route_distance_meters`, `route_duration_minutes`, `suggested_place_address`, `suggested_place_name`, `updated_at`, `session_id`) VALUES
(1, b'1', b'1', 'google_evt_001abc', 'https://calendar.google.com/event?eid=001abc', '2026-03-03 10:00:00.000000', 'SUCCESS',  NULL,                 b'0', NULL, 'DISABLED', NULL, NULL, NULL,                                          NULL,                        '2026-03-03 10:01:00.000000', 1),
(2, b'1', b'0', NULL,               NULL,                                            '2026-03-08 11:00:00.000000', 'PENDING',  'Token OAuth expire', b'1', NULL, 'SUCCESS',  1200, 18,   '200 Avenue de la Republique, 92000 Nanterre', 'Universite Paris Nanterre', '2026-03-08 11:05:00.000000', 2),
(3, b'0', b'0', NULL,               NULL,                                            '2026-03-10 09:00:00.000000', 'DISABLED', NULL,                 b'0', NULL, 'DISABLED', NULL, NULL, NULL,                                          NULL,                        '2026-03-10 09:00:00.000000', 3),
(4, b'1', b'1', 'google_evt_004xyz', 'https://calendar.google.com/event?eid=004xyz', '2026-03-12 14:00:00.000000', 'SUCCESS',  NULL,                 b'0', NULL, 'DISABLED', NULL, NULL, NULL,                                          NULL,                        '2026-03-12 14:00:00.000000', 4);

-- ============================================================
-- 14. GOOGLE_CALENDAR_CONNECTIONS
-- ============================================================
INSERT IGNORE INTO `google_calendar_connections` (`id`, `access_token`, `connected`, `created_at`, `expires_at`, `refresh_token`, `scope`, `updated_at`, `user_id`) VALUES
(1, 'ya29.FakeAccessToken_User21_abc123', b'1', '2026-03-01 08:00:00.000000', '2026-09-01 08:00:00.000000', '1//FakeRefreshToken_User21_xyz789', 'https://www.googleapis.com/auth/calendar', '2026-03-01 08:00:00.000000', 21),
(2, 'ya29.FakeAccessToken_User20_def456', b'1', '2026-03-02 09:00:00.000000', '2026-09-01 09:00:00.000000', '1//FakeRefreshToken_User20_uvw012', 'https://www.googleapis.com/auth/calendar', '2026-03-02 09:00:00.000000', 20),
(3, NULL,                                 b'0', '2026-03-03 10:00:00.000000', NULL,                          NULL,                                 NULL,                                      '2026-03-03 10:00:00.000000', 5),
(4, 'ya29.FakeAccessToken_User10_ghi789', b'1', '2026-03-04 08:00:00.000000', '2026-09-01 08:00:00.000000', '1//FakeRefreshToken_User10_rst345', 'https://www.googleapis.com/auth/calendar', '2026-03-04 08:00:00.000000', 10);

-- ============================================================
-- 15. ABSENCE_JUSTIFICATIONS
-- attendance IDs ABSENT: 6(etudiant21), 23(etudiant10), 24(etudiant11), 32(etudiant10)
-- ============================================================
INSERT IGNORE INTO `absence_justifications` (`id`, `admin_comment`, `file_url`, `reason`, `reviewed_at`, `status`, `submitted_at`, `attendance_id`, `reviewed_by`, `student_id`) VALUES
(1, 'Justificatif medical valide',    'https://elearning-miage-adam.s3.eu-north-1.amazonaws.com/justifs/certif_med_21.pdf',  'Maladie - certificat medical joint',     '2026-03-10 10:00:00.000000', 'APPROVED', '2026-03-06 09:00:00.000000', 6,  22, 21),
(2, 'Motif insuffisant',              NULL,                                                                                   'Probleme de transport, RER en greve',    '2026-03-11 14:00:00.000000', 'REJECTED', '2026-03-07 08:00:00.000000', 23, 22, 10),
(3, NULL,                             'https://elearning-miage-adam.s3.eu-north-1.amazonaws.com/justifs/convocation_11.pdf', 'Convocation administrative urgente',     NULL,                         'PENDING',  '2026-03-08 10:00:00.000000', 24, NULL, 11),
(4, 'Document accepte',               'https://elearning-miage-adam.s3.eu-north-1.amazonaws.com/justifs/arret_med_10.pdf',  'Arret de travail medical - 3 jours',     '2026-03-12 11:00:00.000000', 'APPROVED', '2026-03-09 09:00:00.000000', 32, 22, 10),
(5, NULL,                             NULL,                                                                                   'Rendez-vous medical specialiste',        NULL,                         'PENDING',  '2026-03-10 10:00:00.000000', 2,  NULL, 21);

-- ============================================================
-- 16. ASSIGNMENT_CLASSES (pour assignments 2001-2006)
-- ============================================================
INSERT IGNORE INTO `assignment_classes` (`id`, `assignment_id`, `classe_id`, `date_affectation`) VALUES
(15, 2001, 5, '2026-01-15 08:00:00'),
(16, 2001, 7, '2026-01-15 08:00:00'),
(17, 2002, 5, '2026-01-15 08:00:00'),
(18, 2002, 7, '2026-01-15 08:00:00'),
(19, 2003, 4, '2026-01-15 08:00:00'),
(20, 2003, 8, '2026-01-15 08:00:00'),
(21, 2004, 4, '2026-01-15 08:00:00'),
(22, 2004, 8, '2026-01-15 08:00:00'),
(23, 2005, 7, '2026-01-15 08:00:00'),
(24, 2006, 7, '2026-01-15 08:00:00');

-- ============================================================
-- 17. INSCRIPTIONS & ENROLLEMENTS pour nouveaux etudiants
-- ============================================================
INSERT IGNORE INTO `inscriptions_classes` (`id`, `classe_id`, `etudiant_id`, `date_inscription`, `statut`) VALUES
(42, 4, 25, '2026-03-01 09:00:00', 'ACTIF'),
(43, 4, 26, '2026-03-01 09:00:00', 'ACTIF'),
(44, 7, 27, '2026-03-01 09:00:00', 'ACTIF'),
(45, 7, 28, '2026-03-01 09:00:00', 'ACTIF'),
(46, 5, 29, '2026-03-01 09:00:00', 'ACTIF'),
(47, 5, 30, '2026-03-01 09:00:00', 'ACTIF');

INSERT IGNORE INTO `course_enrollments` (`id`, `course_id`, `student_id`, `enrolled_at`, `status`) VALUES
(32, 1, 25, '2026-03-01 09:00:00', 'ACTIVE'),
(33, 2, 25, '2026-03-01 09:00:00', 'ACTIVE'),
(34, 1, 26, '2026-03-01 09:00:00', 'ACTIVE'),
(35, 3, 27, '2026-03-01 09:00:00', 'ACTIVE'),
(36, 4, 27, '2026-03-01 09:00:00', 'ACTIVE'),
(37, 2, 28, '2026-03-01 09:00:00', 'ACTIVE'),
(38, 5, 29, '2026-03-01 09:00:00', 'ACTIVE'),
(39, 3, 30, '2026-03-01 09:00:00', 'ACTIVE');

-- ============================================================
-- 18. NOTES COURS pour nouveaux etudiants
-- ============================================================
INSERT IGNORE INTO `notes_cours` (`id`, `cours_id`, `etudiant_id`, `note_finale`, `note_max`, `mention`, `statut`, `date_calcul`, `created_at`) VALUES
(35, 1, 25, 15.00, 20.00, 'B',  'VALIDE',     '2026-03-15 10:00:00', '2026-03-01 09:00:00'),
(36, 2, 25, NULL,  20.00, NULL, 'PROVISOIRE',  NULL,                  '2026-03-01 09:00:00'),
(37, 1, 26, 12.50, 20.00, 'AB', 'PROVISOIRE',  '2026-03-15 10:00:00', '2026-03-01 09:00:00'),
(38, 3, 27, NULL,  20.00, NULL, 'PROVISOIRE',  NULL,                  '2026-03-01 09:00:00'),
(39, 4, 27, NULL,  20.00, NULL, 'PROVISOIRE',  NULL,                  '2026-03-01 09:00:00'),
(40, 2, 28, 14.00, 20.00, 'B',  'PROVISOIRE',  '2026-03-15 10:00:00', '2026-03-01 09:00:00'),
(41, 5, 29, NULL,  20.00, NULL, 'PROVISOIRE',  NULL,                  '2026-03-01 09:00:00'),
(42, 3, 30, NULL,  20.00, NULL, 'PROVISOIRE',  NULL,                  '2026-03-01 09:00:00');

-- ============================================================
-- 19. ASSIGNMENT_SUBMISSIONS supplementaires
-- ============================================================
INSERT IGNORE INTO `assignment_submissions` (`id`, `assignment_id`, `student_id`, `submitted_at`, `file_url`, `grade`, `feedback`, `graded_at`, `graded_by`) VALUES
(22, 1001, 25, '2026-03-05 10:00:00', 'https://elearning-miage-adam.s3.eu-north-1.amazonaws.com/assignments/julie_tp1.pdf',     15.00, 'Bon travail, quelques ameliorations possibles', '2026-03-06 10:00:00', 22),
(23, 1001, 26, '2026-03-06 11:00:00', 'https://elearning-miage-adam.s3.eu-north-1.amazonaws.com/assignments/kevin_tp1.pdf',     NULL,  NULL,                                           NULL,                  NULL),
(24, 2001, 27, '2026-03-05 14:00:00', 'https://elearning-miage-adam.s3.eu-north-1.amazonaws.com/assignments/noemie_droit.pdf',  13.50, 'Analyse correcte',                             '2026-03-07 10:00:00', 22),
(25, 2003, 28, '2026-03-06 09:00:00', 'https://elearning-miage-adam.s3.eu-north-1.amazonaws.com/assignments/theo_eco.pdf',      NULL,  NULL,                                           NULL,                  NULL),
(26, 2005, 29, '2026-03-07 10:00:00', 'https://elearning-miage-adam.s3.eu-north-1.amazonaws.com/assignments/camille_ml.pdf',    16.00, 'Excellent modele ML !',                        '2026-03-08 11:00:00', 22),
(27, 2001, 30, '2026-03-05 16:00:00', 'https://elearning-miage-adam.s3.eu-north-1.amazonaws.com/assignments/lucas_droit.pdf',   10.00, 'Travail a ameliorer',                          '2026-03-07 14:00:00', 22);

-- ============================================================
-- 20. COURSE_SESSIONS supplementaires
-- ============================================================
INSERT IGNORE INTO `course_sessions` (`id`, `course_id`, `title`, `session_date`, `description`, `recording_url`, `created_at`) VALUES
(11, 1, '[CM] Spring Security et JWT',      '2026-03-12 10:00:00', 'Spring Security, JWT et authentification', NULL, '2026-03-12 10:00:00'),
(12, 2, '[TD] Indexes et Arbres B+',        '2026-03-13 14:00:00', 'TD sur les structures d indexation',       NULL, '2026-03-13 14:00:00'),
(13, 5, '[CM] Reseaux de Neurones',         '2026-03-14 10:00:00', 'Introduction aux reseaux de neurones',     NULL, '2026-03-14 10:00:00'),
(14, 3, '[TD] Droit Civil - Applications',  '2026-03-15 08:00:00', 'Applications pratiques droit civil',       NULL, '2026-03-15 08:00:00');

-- ============================================================
-- 21. SESSION_TRANSCRIPTIONS supplementaires
-- ============================================================
INSERT IGNORE INTO `session_transcriptions` (`id`, `session_id`, `audio_url`, `transcript_url`, `transcript_text`, `summary_text`, `keywords`, `storage_provider`, `created_at`) VALUES
(3, 3,  NULL, NULL, 'Bonjour a tous, aujourd hui nous allons etudier les patterns MAPC...', 'Resume: introduction aux patterns de conception MAPC.', 'patterns, MAPC, conception', 'LOCAL', '2026-03-05 09:56:00'),
(4, 11, NULL, NULL, 'Dans cette session nous abordons Spring Security avec JWT...',           'Resume: securisation API REST avec JWT et Spring Security.',  'spring security, jwt, auth',  'LOCAL', '2026-03-12 11:00:00'),
(5, 12, NULL, NULL, 'Les arbres B+ sont des structures de donnees fondamentales...',          'Resume: indexes, arbres B+, optimisation requetes.',           'index, b-tree, sql',         'LOCAL', '2026-03-13 15:00:00');

-- ============================================================
-- 22. TEACHER_COMMENTS supplementaires
-- ============================================================
INSERT IGNORE INTO `teacher_comments` (`id`, `content`, `created_at`, `is_pinned`, `tag`, `updated_at`, `visibility`, `course_id`, `student_id`, `teacher_id`) VALUES
(6, 'Tres bonne progression depuis le debut du semestre', '2026-03-10 10:00:00.000000', b'1', 'MOTIVATION',         NULL, 'TEACHER_ADMIN', 1,                       20, 22),
(7, 'Absences repetees a surveiller',                     '2026-03-11 09:00:00.000000', b'0', 'SOUVENT_EN_RETARD',  NULL, 'TEACHER_ADMIN', 4,                       10, 22),
(8, 'Excellent niveau en algorithmique',                  '2026-03-12 14:00:00.000000', b'1', 'PARTICIPATION_ACTIVE',NULL, 'TEACHER_ADMIN', 8912585819139254770, 10, 22),
(9, 'A besoin d aide supplementaire en SQL',              '2026-03-13 10:00:00.000000', b'0', 'DIFFICULTES',        NULL, 'TEACHER_ADMIN', 2,                       19, 22);

-- ============================================================
-- 23. MESSAGES supplementaires
-- ============================================================
INSERT IGNORE INTO `messages` (`id`, `sender_id`, `recipient_id`, `course_id`, `subject`, `content`, `sent_at`, `is_read`) VALUES
(12, 25, 22, 1,    'Question TP1 Spring Boot',      'Bonjour, j ai une question sur la partie auth du TP1.',             '2026-03-06 10:30:00', 0),
(13, 22, 25, 1,    'Re: Question TP1',              'Bonjour Julie, la partie auth utilise Spring Security avec BCrypt.', '2026-03-06 11:00:00', 1),
(14, 29, 10, 5,    'Aide Scikit-learn',             'Bonjour, je bloque sur le TP. Pouvez-vous m aider ?',              '2026-03-07 09:00:00', 0),
(15, 10, 29, 5,    'Re: Aide Scikit-learn',         'Bonjour Camille, verifiez les hyperparametres de votre modele.',    '2026-03-07 10:00:00', 1),
(16, 21, 20, NULL, 'Session revision Spring',       'Salut, tu es dispo lundi pour reviser Spring Boot ?',              '2026-03-08 14:00:00', 1),
(17, 20, 21, NULL, 'Re: Session revision Spring',   'Oui bien sur ! On se retrouve a 14h sur Google Meet.',             '2026-03-08 15:00:00', 1);

-- ============================================================
-- 24. NOTIFICATIONS supplementaires
-- ============================================================
INSERT IGNORE INTO `notifications` (`id`, `user_id`, `type`, `title`, `content`, `is_read`, `created_at`, `related_course_id`, `related_alert_id`) VALUES
(48, 25, 'ASSIGNMENT', 'Nouveau devoir disponible', 'TP1 - API REST disponible dans Spring Boot.',             0, '2026-03-01 09:30:00', 1,    NULL),
(49, 26, 'ASSIGNMENT', 'Nouveau devoir disponible', 'TP1 - API REST disponible dans Spring Boot.',             0, '2026-03-01 09:30:00', 1,    NULL),
(50, 25, 'GRADE',      'Note disponible',           'Votre TP1 a ete note : 15/20 - Bon travail !',           0, '2026-03-06 10:30:00', NULL, NULL),
(51, 29, 'GRADE',      'Note disponible',           'Votre projet ML final a ete note : 16/20 - Excellent !', 0, '2026-03-08 11:30:00', NULL, NULL),
(52, 30, 'GRADE',      'Note disponible',           'Votre dissertation Droit a ete notee : 10/20.',          0, '2026-03-07 14:30:00', NULL, NULL),
(53, 21, 'QCM',        'Nouveau QCM disponible',    'Le QCM Spring Boot est maintenant disponible.',           1, '2026-03-01 10:00:00', 1,    NULL),
(54, 20, 'QCM',        'Nouveau QCM disponible',    'Le QCM REST API est maintenant disponible.',              1, '2026-03-01 10:00:00', 1,    NULL),
(55, 10, 'ASSIGNMENT', 'Devoir corrige',            'Votre TP Dev a ete corrige : 12/20.',                    0, '2026-03-05 23:46:00', NULL, NULL),
(56, 27, 'ASSIGNMENT', 'Nouveau devoir',            'Dissertation Droit disponible.',                          0, '2026-03-01 09:30:00', 3,    NULL),
(57, 29, 'ASSIGNMENT', 'Nouveau devoir',            'TP Scikit-learn disponible.',                             1, '2026-03-01 09:30:00', 5,    NULL);

-- ============================================================
-- 25. STUDENT_ACTIVITY supplementaire
-- ============================================================
INSERT IGNORE INTO `student_activity` (`id`, `student_id`, `course_id`, `activity_type`, `activity_time`, `metadata`) VALUES
(7016, 25, 1, 'LOGIN',              '2026-03-06 10:00:00', NULL),
(7017, 25, 1, 'RESOURCE_VIEW',      '2026-03-06 10:10:00', '{"resource_id": 5001}'),
(7018, 25, 1, 'SUBMIT_ASSIGNMENT',  '2026-03-06 10:30:00', '{"assignment_id": 1001}'),
(7019, 26, 1, 'LOGIN',              '2026-03-06 11:00:00', NULL),
(7020, 29, 5, 'QCM_ATTEMPT',        '2026-03-07 09:30:00', '{"qcm_id": 2003}'),
(7021, 29, 5, 'SUBMIT_ASSIGNMENT',  '2026-03-07 10:00:00', '{"assignment_id": 2005}'),
(7022, 27, 3, 'RESOURCE_VIEW',      '2026-03-07 14:00:00', '{"resource_id": 5006}'),
(7023, 30, 3, 'VIEW_COURSE',        '2026-03-08 09:00:00', '{"page": "course-details"}'),
(7024, 21, 1, 'QCM_ATTEMPT',        '2026-06-13 19:00:00', '{"qcm_id": 2001}'),
(7025, 28, 2, 'RESOURCE_VIEW',      '2026-03-08 14:00:00', '{"resource_id": 5004}');

-- ============================================================
-- 26. RESOURCE_CONSULTATIONS supplementaires
-- ============================================================
INSERT IGNORE INTO `resource_consultations` (`id`, `consulted_at`, `last_seen_at`, `view_count`, `resource_id`, `student_id`) VALUES
(9027, '2026-03-06 10:10:00.000000', '2026-03-06 10:10:00.000000', 1, 5001, 25),
(9028, '2026-03-06 10:15:00.000000', '2026-03-06 10:15:00.000000', 1, 5002, 25),
(9029, '2026-03-07 14:00:00.000000', '2026-03-07 14:00:00.000000', 1, 5006, 27),
(9030, '2026-03-07 14:30:00.000000', '2026-03-07 14:30:00.000000', 1, 5007, 27),
(9031, '2026-03-08 09:00:00.000000', '2026-03-08 09:00:00.000000', 1, 5006, 30),
(9032, '2026-03-08 11:00:00.000000', '2026-03-08 11:00:00.000000', 1, 5010, 29),
(9033, '2026-03-09 10:00:00.000000', '2026-03-09 11:00:00.000000', 2, 5011, 29),
(9034, '2026-03-09 11:00:00.000000', '2026-03-09 11:00:00.000000', 1, 5004, 28);

-- ============================================================
-- 27. STUDENT_POINTS supplementaires
-- ============================================================
INSERT IGNORE INTO `student_points` (`id`, `academic_level`, `total_points`, `updated_at`, `course_id`, `student_id`) VALUES
(37, 'DECOUVERTE', 45, '2026-03-06 10:30:00.000000', 1, 25),
(38, 'DECOUVERTE', 35, '2026-03-08 11:00:00.000000', 5, 29),
(39, 'DECOUVERTE', 15, '2026-03-07 14:00:00.000000', 3, 27),
(40, 'DECOUVERTE', 10, '2026-03-08 09:00:00.000000', 3, 30),
(41, 'DECOUVERTE', 10, '2026-03-06 11:00:00.000000', 1, 26),
(42, 'DECOUVERTE', 10, '2026-03-08 14:00:00.000000', 2, 28);

-- ============================================================
-- 28. POINT_TRANSACTIONS supplementaires
-- ============================================================
INSERT IGNORE INTO `point_transactions` (`id`, `earned_at`, `points`, `reason`, `reference_id`, `course_id`, `student_id`) VALUES
(182, '2026-03-06 10:10:00.000000', 5,  'RESOURCE_CONSULTED',    5001, 1, 25),
(183, '2026-03-06 10:15:00.000000', 5,  'RESOURCE_CONSULTED',    5002, 1, 25),
(184, '2026-03-06 10:30:00.000000', 15, 'ASSIGNMENT_SUBMITTED',  1001, 1, 25),
(185, '2026-03-06 11:00:00.000000', 20, 'ASSIGNMENT_GRADED',     22,   1, 25),
(186, '2026-03-07 14:00:00.000000', 5,  'RESOURCE_CONSULTED',    5006, 3, 27),
(187, '2026-03-07 10:00:00.000000', 15, 'ASSIGNMENT_SUBMITTED',  2005, 5, 29),
(188, '2026-03-08 11:00:00.000000', 5,  'RESOURCE_CONSULTED',    5010, 5, 29),
(189, '2026-03-08 11:30:00.000000', 20, 'ASSIGNMENT_GRADED',     26,   5, 29),
(190, '2026-03-08 14:00:00.000000', 5,  'RESOURCE_CONSULTED',    5004, 2, 28),
(191, '2026-03-08 09:00:00.000000', 5,  'RESOURCE_CONSULTED',    5006, 3, 30);

-- ============================================================
-- 29. STUDENT_BADGES supplementaires
-- ============================================================
INSERT IGNORE INTO `student_badges` (`id`, `earned_at`, `badge_id`, `course_id`, `student_id`) VALUES
(38, '2026-03-06 10:35:00.000000', 1, 1, 25),
(39, '2026-03-08 11:05:00.000000', 1, 5, 29),
(40, '2026-03-07 14:05:00.000000', 1, 3, 27);

-- ============================================================
-- 30. INACTIVITY_ALERTS supplementaires
-- ============================================================
INSERT IGNORE INTO `inactivity_alerts` (`id`, `student_id`, `course_id`, `days_inactive`, `last_activity_at`, `status`, `created_at`, `closed_at`, `handled_by`) VALUES
(20, 26, 1, 10, '2026-03-06 11:00:00', 'OPEN',   '2026-03-16 02:00:00', NULL,                 NULL),
(21, 28, 2, 9,  '2026-03-07 10:00:00', 'OPEN',   '2026-03-16 02:00:00', NULL,                 NULL),
(22, 30, 3, 8,  '2026-03-08 09:00:00', 'CLOSED', '2026-03-16 02:00:00', '2026-03-17 09:00:00', 22);

-- ============================================================
-- 31. AUDIT_LOGS supplementaires
-- ============================================================
INSERT IGNORE INTO `audit_logs` (`id`, `actor_id`, `action`, `entity_type`, `entity_id`, `before_data`, `after_data`, `ip_address`, `created_at`) VALUES
(22, 22, 'GRADE_SUBMITTED',    'ASSIGNMENT', 22,   NULL, 'Note 15/20 pour Julie Martin - TP1',               '0:0:0:0:0:0:0:1', '2026-03-06 10:00:00'),
(23, 22, 'GRADE_SUBMITTED',    'ASSIGNMENT', 24,   NULL, 'Note 13.5/20 pour Noemie Lambert - Droit',         '192.168.1.10',    '2026-03-07 10:00:00'),
(24, 22, 'GRADE_SUBMITTED',    'ASSIGNMENT', 26,   NULL, 'Note 16/20 pour Camille Petit - ML',               '192.168.1.10',    '2026-03-08 11:00:00'),
(25, 1,  'USER_CREATED',       'USER',       25,   NULL, 'Creation compte Julie Martin',                     '127.0.0.1',       '2026-03-01 08:00:00'),
(26, 1,  'USER_CREATED',       'USER',       26,   NULL, 'Creation compte Kevin Garcia',                     '127.0.0.1',       '2026-03-01 08:00:00'),
(27, 22, 'QCM_PUBLISHED',      'QCM',        2001, NULL, 'Publication QCM Spring Boot pour classes 4 et 7',  '0:0:0:0:0:0:0:1', '2026-02-23 09:30:00'),
(28, 22, 'INACTIVITY_CLOSED',  'ALERT',      22,   NULL, 'Alerte inactivite fermee pour etudiant Lucas Bernard', '0:0:0:0:0:0:0:1', '2026-03-17 09:00:00');

-- ============================================================
-- 32. CHAPITRES (chapters)
-- Chapitre 1 existe déjà (bda1). IDs 2-14 pour cours 1-5.
-- ============================================================
INSERT IGNORE INTO `chapters`
  (`id`, `coefficient`, `created_at`, `description`, `estimated_duration_minutes`,
   `notions_cles`, `ordre`, `title`, `updated_at`, `course_id`)
VALUES
-- Cours 1 : Développement Web avec Spring Boot
(2,  1.0, '2026-01-15 08:00:00.000000',
 'Présentation du framework Spring Boot : injection de dépendances, auto-configuration et structure d''un projet Maven.',
 90, 'IoC, DI, auto-configuration, Spring Initializr, @SpringBootApplication', 1,
 'Introduction à Spring Boot', NULL, 1),
(3,  1.2, '2026-01-15 08:00:00.000000',
 'Création d''APIs RESTful avec Spring MVC : contrôleurs, @RestController, @GetMapping, gestion des statuts HTTP et DTOs.',
 120, 'REST, @RestController, @RequestMapping, ResponseEntity, DTO, @PathVariable, @RequestBody', 2,
 'REST API avec Spring MVC', NULL, 1),
(4,  1.5, '2026-01-15 08:00:00.000000',
 'Sécurisation des APIs : Spring Security, authentification stateless par JWT, gestion des rôles et CORS.',
 150, 'Spring Security, JWT, BCryptPasswordEncoder, CORS, @PreAuthorize, SecurityFilterChain', 3,
 'Spring Security et JWT', NULL, 1),
-- Cours 2 : Bases de Données Avancées
(5,  1.0, '2026-01-15 08:00:00.000000',
 'Modélisation conceptuelle et logique des données : MCD, MLD, cardinalités et formes normales.',
 90, 'MCD, MLD, cardinalité, clé primaire, clé étrangère, 1FN, 2FN, 3FN, dépendance fonctionnelle', 1,
 'Modélisation et MCD/MLD', NULL, 2),
(6,  1.3, '2026-01-15 08:00:00.000000',
 'Requêtes SQL complexes : jointures avancées, sous-requêtes corrélées, fonctions d''agrégation et EXPLAIN.',
 120, 'INNER/LEFT/RIGHT JOIN, GROUP BY, HAVING, sous-requête corrélée, vue, EXPLAIN, ANALYZE', 2,
 'SQL Avancé et Optimisation', NULL, 2),
(7,  1.5, '2026-01-15 08:00:00.000000',
 'Structures d''indexation internes : arbres B+, hachage extensible, gestion du buffer pool et coût E/S disque.',
 150, 'B+Tree, hachage extensible, index clustered, buffer pool, pages disque, split de page', 3,
 'Arbres B+ et Hachage Extensible', NULL, 2),
-- Cours 3 : Introduction au Droit Constitutionnel
(8,  1.0, '2026-01-15 08:00:00.000000',
 'Sources du droit : Constitution de 1958, lois organiques, règlements et hiérarchie des normes.',
 90, 'Constitution, loi organique, règlement, hiérarchie des normes, bloc de constitutionnalité', 1,
 'Sources du Droit et Hiérarchie des Normes', NULL, 3),
(9,  1.2, '2026-01-15 08:00:00.000000',
 'Institutions de la Ve République : séparation des pouvoirs, Président, Parlement, Conseil Constitutionnel et QPC.',
 120, 'Ve République, Président, Premier ministre, Parlement, Conseil Constitutionnel, QPC', 2,
 'Institutions de la Ve République', NULL, 3),
-- Cours 4 : Économie Internationale
(10, 1.0, '2026-01-15 08:00:00.000000',
 'Fondements de la macroéconomie : PIB, inflation, chômage, politiques monétaire et budgétaire.',
 90, 'PIB, inflation, chômage, politique monétaire, politique budgétaire, IS-LM, multiplicateur keynésien', 1,
 'Fondements de la Macroéconomie', NULL, 4),
(11, 1.2, '2026-01-15 08:00:00.000000',
 'Commerce international : avantages comparatifs, balance des paiements, OMC, FMI et mondialisation.',
 120, 'avantage comparatif, balance des paiements, OMC, FMI, libre-échange, protectionnisme', 2,
 'Commerce International et Mondialisation', NULL, 4),
-- Cours 5 : Machine Learning
(12, 1.0, '2026-01-15 08:00:00.000000',
 'Concepts fondamentaux du ML : types d''apprentissage, pipeline ML, biais-variance, métriques et validation croisée.',
 90, 'apprentissage supervisé, non supervisé, features, labels, overfitting, biais-variance, k-fold', 1,
 'Introduction au Machine Learning', NULL, 5),
(13, 1.3, '2026-01-15 08:00:00.000000',
 'Architecture des réseaux de neurones : perceptron, rétropropagation, fonctions d''activation et deep learning.',
 120, 'perceptron, MLP, rétropropagation, gradient descent, ReLU, Softmax, CNN, deep learning', 2,
 'Réseaux de Neurones et Deep Learning', NULL, 5),
(14, 1.2, '2026-01-15 08:00:00.000000',
 'Scikit-learn : pipelines, SVM, arbres de décision, forêts aléatoires et optimisation par GridSearchCV.',
 120, 'Scikit-learn, Pipeline, SVM, DecisionTree, RandomForest, GridSearchCV, cross_val_score', 3,
 'Scikit-learn et Algorithmes Classiques', NULL, 5);


-- ============================================================
-- 33. MISE À JOUR DES QCMs : lier les QCMs à leurs chapitres
-- ============================================================
UPDATE `qcms` SET `chapter_id` = 2 WHERE `id` = 2001;
UPDATE `qcms` SET `chapter_id` = 3 WHERE `id` = 2002;
UPDATE `qcms` SET `chapter_id` = 6 WHERE `id` = 2003;
UPDATE `qcms` SET `chapter_id` = 1 WHERE `id` = 2004;


-- ============================================================
-- 34. EXAMENS (exams)
-- ============================================================
INSERT IGNORE INTO `exams`
  (`id`, `created_at`, `date_exam`, `description`, `duration_minutes`,
   `title`, `updated_at`, `course_id`, `created_by`)
VALUES
(1, '2026-01-15 08:00:00.000000', '2026-03-20 09:00:00.000000',
 'Examen final couvrant les 3 chapitres : introduction Spring Boot, REST API et Spring Security avec JWT.',
 120, 'Examen Final — Développement Web Spring Boot', NULL, 1, 22),
(2, '2026-01-15 08:00:00.000000', '2026-03-19 14:00:00.000000',
 'Examen couvrant la modélisation BDD, les requêtes SQL avancées et les structures d''indexation.',
 120, 'Examen Final — Bases de Données Avancées', NULL, 2, 22),
(3, '2026-01-15 08:00:00.000000', '2026-03-21 09:00:00.000000',
 'Partiel portant sur les sources du droit et les institutions de la Ve République.',
 90,  'Partiel — Droit Constitutionnel', NULL, 3, 22),
(4, '2026-01-15 08:00:00.000000', '2026-03-22 14:00:00.000000',
 'Partiel portant sur la macroéconomie et le commerce international.',
 90,  'Partiel — Économie Internationale', NULL, 4, 22),
(5, '2026-01-15 08:00:00.000000', '2026-04-05 10:00:00.000000',
 'Examen final ML : classification, réseaux de neurones, Scikit-learn et optimisation d''hyperparamètres.',
 150, 'Examen Final — Machine Learning', NULL, 5, 22);


-- ============================================================
-- 35. CHAPITRES D'EXAMENS (exam_chapters)
-- ============================================================
INSERT IGNORE INTO `exam_chapters` (`exam_id`, `chapter_id`) VALUES
(1, 2), (1, 3), (1, 4),   -- Exam Spring Boot   → chap 2, 3, 4
(2, 5), (2, 6), (2, 7),   -- Exam BDD            → chap 5, 6, 7
(3, 8), (3, 9),            -- Exam Droit          → chap 8, 9
(4, 10), (4, 11),          -- Exam Éco            → chap 10, 11
(5, 12), (5, 13), (5, 14); -- Exam ML             → chap 12, 13, 14


-- ============================================================
-- 36. PROGRESSION PAR CHAPITRE (chapter_progress)
-- Gestion automatique des colonnes SM-2 :
--   • Si Hibernate les a ajoutées → on met un DEFAULT puis on insère
--   • Si elles n'existent pas encore → on insère sans elles
-- ============================================================

-- Étape 1 : ajouter DEFAULT aux colonnes SM-2 si elles existent déjà
SET @sm2_exists = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'chapter_progress'
  AND COLUMN_NAME = 'sm2_repetitions'
);
SET @sql_sm2 = IF(@sm2_exists > 0,
  'ALTER TABLE `chapter_progress`
     MODIFY `sm2_repetitions`     int    NOT NULL DEFAULT 0,
     MODIFY `sm2_interval_days`   int    NOT NULL DEFAULT 1,
     MODIFY `sm2_easiness_factor` double NOT NULL DEFAULT 2.5',
  'SELECT 1 -- colonnes SM-2 absentes, pas besoin de DEFAULT');
PREPARE stmt_sm2 FROM @sql_sm2;
EXECUTE stmt_sm2;
DEALLOCATE PREPARE stmt_sm2;

-- Étape 2 : insérer les données (sans colonnes SM-2 — DEFAULT appliqué si elles existent)
INSERT IGNORE INTO `chapter_progress`
  (`id`, `first_access_date`, `last_access_date`, `mastery_level`, `status`,
   `total_time_spent_minutes`, `updated_at`, `chapter_id`, `student_id`)
VALUES
-- ── Lina Moreau (5) – Cours 1 (65% avancement) ──────────────────────────────
(1,  '2026-01-10 09:05:00.000000', '2026-03-04 14:00:00.000000', 0.85, 'COMPLETED',    90, '2026-03-04 14:00:00.000000',  2,  5),
(2,  '2026-01-24 09:00:00.000000', '2026-03-04 15:20:00.000000', 0.75, 'COMPLETED',   110, '2026-03-04 15:20:00.000000',  3,  5),
(3,  '2026-02-06 09:00:00.000000', '2026-03-10 10:00:00.000000', 0.45, 'IN_PROGRESS',  60, '2026-03-10 10:00:00.000000',  4,  5),
-- ── Rayan Fischer (6) – Cours 1 (40% avancement) ────────────────────────────
(4,  '2026-01-10 09:10:00.000000', '2026-03-08 09:00:00.000000', 0.72, 'COMPLETED',    85, '2026-03-08 09:00:00.000000',  2,  6),
(5,  '2026-02-07 09:00:00.000000', '2026-03-08 10:15:00.000000', 0.40, 'IN_PROGRESS',  45, '2026-03-08 10:15:00.000000',  3,  6),
(6,  NULL,                          NULL,                          0.0,  'NOT_STARTED',   0, NULL,                           4,  6),
-- ── Pierre Bernard (4) – Cours 1 (accès partiel) ─────────────────────────────
(7,  '2026-01-16 14:00:00.000000', '2026-03-05 23:00:00.000000', 0.30, 'IN_PROGRESS',  35, '2026-03-05 23:00:00.000000',  2,  4),
(8,  NULL,                          NULL,                          0.0,  'NOT_STARTED',   0, NULL,                           3,  4),
-- ── Alice Dubois (10) – Cours 4 Éco (80%) + bda1 ─────────────────────────────
(9,  '2026-01-12 08:05:00.000000', '2026-03-06 09:30:00.000000', 0.88, 'COMPLETED',    95, '2026-03-06 09:30:00.000000', 10, 10),
(10, '2026-01-26 08:00:00.000000', '2026-03-06 10:45:00.000000', 0.82, 'COMPLETED',   110, '2026-03-06 10:45:00.000000', 11, 10),
(11, '2026-01-14 09:00:00.000000', '2026-03-21 22:44:12.000000', 0.65, 'IN_PROGRESS',  75, '2026-03-21 22:44:12.000000',  1, 10),
-- ── Bob Leroy (11) – Cours 4 Éco (55%) + bda1 ───────────────────────────────
(12, '2026-01-12 08:10:00.000000', '2026-03-01 09:00:00.000000', 0.78, 'COMPLETED',    90, '2026-03-01 09:00:00.000000', 10, 11),
(13, '2026-02-06 08:00:00.000000', '2026-03-01 11:00:00.000000', 0.42, 'IN_PROGRESS',  50, '2026-03-01 11:00:00.000000', 11, 11),
(14, '2026-01-14 09:00:00.000000', '2026-03-01 11:30:00.000000', 0.60, 'IN_PROGRESS',  65, '2026-03-01 11:30:00.000000',  1, 11),
-- ── mk ad (19) – Cours 1 (50%) + Cours 2 (50%) ──────────────────────────────
(15, '2026-01-10 09:00:00.000000', '2026-03-05 09:00:00.000000', 0.68, 'COMPLETED',    80, '2026-03-05 09:00:00.000000',  2, 19),
(16, '2026-01-24 09:00:00.000000', '2026-03-05 10:15:00.000000', 0.50, 'IN_PROGRESS',  55, '2026-03-05 10:15:00.000000',  3, 19),
(17, NULL,                          NULL,                          0.0,  'NOT_STARTED',   0, NULL,                           4, 19),
(18, '2026-01-22 10:00:00.000000', '2026-03-04 14:00:00.000000', 0.70, 'COMPLETED',    85, '2026-03-04 14:00:00.000000',  5, 19),
(19, '2026-02-10 10:00:00.000000', '2026-03-04 15:30:00.000000', 0.48, 'IN_PROGRESS',  60, '2026-03-04 15:30:00.000000',  6, 19),
(20, NULL,                          NULL,                          0.0,  'NOT_STARTED',   0, NULL,                           7, 19),
-- ── test 2 (20) – Cours 1 (75%) + Cours 2 (100%) + Cours 4 ─────────────────
(21, '2026-01-10 09:00:00.000000', '2026-03-05 11:00:00.000000', 0.90, 'COMPLETED',    95, '2026-03-05 11:00:00.000000',  2, 20),
(22, '2026-01-24 10:00:00.000000', '2026-03-05 12:00:00.000000', 0.88, 'COMPLETED',   115, '2026-03-05 12:00:00.000000',  3, 20),
(23, '2026-02-06 09:00:00.000000', '2026-03-05 15:00:00.000000', 0.60, 'IN_PROGRESS',  70, '2026-03-05 15:00:00.000000',  4, 20),
(24, '2026-01-20 10:00:00.000000', '2026-03-01 10:00:00.000000', 0.95, 'COMPLETED',   100, '2026-03-01 10:00:00.000000',  5, 20),
(25, '2026-01-22 10:00:00.000000', '2026-03-01 11:00:00.000000', 0.92, 'COMPLETED',   120, '2026-03-01 11:00:00.000000',  6, 20),
(26, '2026-02-05 10:00:00.000000', '2026-03-01 12:00:00.000000', 0.88, 'COMPLETED',   130, '2026-03-01 12:00:00.000000',  7, 20),
(27, '2026-01-12 08:00:00.000000', '2026-03-04 10:00:00.000000', 0.80, 'COMPLETED',    90, '2026-03-04 10:00:00.000000', 10, 20),
(28, '2026-01-26 08:00:00.000000', '2026-03-04 11:00:00.000000', 0.72, 'COMPLETED',   100, '2026-03-04 11:00:00.000000', 11, 20),
-- ── Corleone (21) – Cours 1 (complet), Cours 3, Cours 5, bda1 ──────────────
(29, '2026-03-01 10:00:00.000000', '2026-03-05 09:00:00.000000', 0.92, 'COMPLETED',    90, '2026-03-05 09:00:00.000000',  2, 21),
(30, '2026-03-02 11:00:00.000000', '2026-03-05 10:00:00.000000', 0.88, 'COMPLETED',   100, '2026-03-05 10:00:00.000000',  3, 21),
(31, '2026-03-03 14:00:00.000000', '2026-03-05 11:00:00.000000', 0.85, 'COMPLETED',   110, '2026-03-05 11:00:00.000000',  4, 21),
(32, '2026-01-20 10:00:00.000000', '2026-03-05 14:00:00.000000', 0.55, 'IN_PROGRESS',  75, '2026-03-05 14:00:00.000000',  8, 21),
(33, '2026-01-21 10:00:00.000000', '2026-03-04 09:00:00.000000', 0.48, 'IN_PROGRESS',  60, '2026-03-04 09:00:00.000000',  9, 21),
(34, '2026-01-15 14:00:00.000000', '2026-03-01 10:00:00.000000', 0.72, 'COMPLETED',    80, '2026-03-01 10:00:00.000000', 12, 21),
(35, '2026-01-22 14:00:00.000000', '2026-03-01 11:00:00.000000', 0.60, 'IN_PROGRESS',  65, '2026-03-01 11:00:00.000000', 13, 21),
(36, '2026-02-05 09:00:00.000000', '2026-03-01 15:00:00.000000', 0.35, 'IN_PROGRESS',  45, '2026-03-01 15:00:00.000000', 14, 21),
(37, '2026-01-14 09:00:00.000000', '2026-03-21 22:44:00.000000', 0.88, 'COMPLETED',   100, '2026-03-21 22:44:00.000000',  1, 21),
-- ── Julie Martin (25) – Cours 1 + Cours 2 ───────────────────────────────────
(38, '2026-03-06 10:10:00.000000', '2026-06-14 10:00:00.000000', 0.75, 'COMPLETED',    85, '2026-06-14 10:00:00.000000',  2, 25),
(39, '2026-03-06 11:00:00.000000', '2026-06-14 11:00:00.000000', 0.60, 'IN_PROGRESS',  55, '2026-06-14 11:00:00.000000',  3, 25),
(40, NULL,                          NULL,                          0.0,  'NOT_STARTED',   0, NULL,                           4, 25),
(41, '2026-03-06 10:30:00.000000', '2026-06-14 10:30:00.000000', 0.65, 'IN_PROGRESS',  60, '2026-06-14 10:30:00.000000',  5, 25),
-- ── Noémie Lambert (27) – Cours 3 + Cours 4 ─────────────────────────────────
(42, '2026-03-07 14:00:00.000000', '2026-06-13 14:00:00.000000', 0.68, 'COMPLETED',    80, '2026-06-13 14:00:00.000000',  8, 27),
(43, '2026-03-07 15:00:00.000000', '2026-06-13 15:00:00.000000', 0.45, 'IN_PROGRESS',  50, '2026-06-13 15:00:00.000000',  9, 27),
(44, '2026-03-07 09:00:00.000000', '2026-06-13 09:00:00.000000', 0.55, 'IN_PROGRESS',  60, '2026-06-13 09:00:00.000000', 10, 27),
(45, NULL,                          NULL,                          0.0,  'NOT_STARTED',   0, NULL,                          11, 27),
-- ── Camille Petit (29) – Cours 5 ML ─────────────────────────────────────────
(46, '2026-03-08 11:00:00.000000', '2026-06-13 11:00:00.000000', 0.80, 'COMPLETED',    90, '2026-06-13 11:00:00.000000', 12, 29),
(47, '2026-03-09 10:00:00.000000', '2026-06-13 10:00:00.000000', 0.65, 'COMPLETED',    80, '2026-06-13 10:00:00.000000', 13, 29),
(48, '2026-03-09 14:00:00.000000', '2026-06-13 14:00:00.000000', 0.55, 'IN_PROGRESS',  60, '2026-06-13 14:00:00.000000', 14, 29);


-- ============================================================
-- 37. NOTIONS RATÉES (failed_notions)
-- Basées sur les mauvaises réponses dans qcm_reponses
-- ============================================================
INSERT IGNORE INTO `failed_notions`
  (`id`, `failed_at`, `notion`, `revised`, `revised_at`,
   `chapter_id`, `student_id`, `tentative_id`)
VALUES
-- Tentative 8001 : mk ad (19) — question 2114 wrong (fichier config Spring Boot)
(1, '2026-02-10 10:20:00.000000',
 'Quel fichier contient la configuration principale d''une application Spring Boot ?',
 b'1', '2026-02-15 09:00:00.000000', 2, 19, 8001),
-- Tentative 8005 : Alice (10) — question 2113 wrong (annotation @SpringBootApplication)
(2, '2026-02-10 09:15:00.000000',
 'Quelle annotation est utilisée pour démarrer une application Spring Boot ?',
 b'1', '2026-02-12 10:00:00.000000', 2, 10, 8005),
-- Tentative 8006 : Alice (10) — question 2115 wrong (verbe POST)
(3, '2026-02-12 09:17:00.000000',
 'Quel verbe HTTP est utilisé pour créer une nouvelle ressource (convention REST) ?',
 b'0', NULL, 3, 10, 8006),
-- Tentative 8007 : Bob (11) — questions 2112 et 2114 wrong
(4, '2026-02-11 10:23:00.000000',
 'Quel est le port d''écoute par défaut d''une application Spring Boot ?',
 b'1', '2026-02-14 09:00:00.000000', 2, 11, 8007),
(5, '2026-02-11 10:23:00.000000',
 'Quel fichier contient la configuration principale d''une application Spring Boot ?',
 b'1', '2026-02-14 09:00:00.000000', 2, 11, 8007),
-- Tentative 8009 : Pierre Bernard (4) — question 2113 wrong
(6, '2026-02-21 09:20:00.000000',
 'Quelle annotation est utilisée pour démarrer une application Spring Boot ?',
 b'0', NULL, 2, 4, 8009),
-- Tentative 8014 : Rayan Fischer (6) — question 2117 wrong (@GetMapping)
(7, '2026-03-02 11:20:00.000000',
 'Quelle annotation Spring MVC mappe une requête HTTP GET sur une méthode ?',
 b'0', NULL, 3, 6, 8014);


-- ============================================================
-- 38. HISTORIQUE DE RÉVISION (revision_history)
-- Types : DEEP | MICRO | QUIZ | READING
-- ============================================================
INSERT IGNORE INTO `revision_history`
  (`id`, `interval_jours_depuis_precedente`, `revision_date`, `score_obtained`,
   `type`, `chapter_id`, `student_id`)
VALUES
-- ── Lina Moreau (5) ──────────────────────────────────────────────────────────
(1,  NULL, '2026-01-10 09:30:00.000000', 0.60, 'READING',  2, 5),
(2,  7,    '2026-01-17 09:00:00.000000', 0.72, 'QUIZ',     2, 5),
(3,  14,   '2026-01-31 10:00:00.000000', 0.80, 'MICRO',    2, 5),
(4,  7,    '2026-02-07 10:00:00.000000', 0.85, 'DEEP',     2, 5),
(5,  NULL, '2026-01-24 09:00:00.000000', 0.55, 'READING',  3, 5),
(6,  10,   '2026-02-03 10:00:00.000000', 0.70, 'QUIZ',     3, 5),
-- ── Alice Dubois (10) ────────────────────────────────────────────────────────
(7,  NULL, '2026-01-12 08:10:00.000000', 0.65, 'READING', 10, 10),
(8,  7,    '2026-01-19 08:00:00.000000', 0.75, 'QUIZ',    10, 10),
(9,  7,    '2026-01-26 08:00:00.000000', 0.85, 'DEEP',    10, 10),
(10, NULL, '2026-01-26 09:00:00.000000', 0.60, 'READING', 11, 10),
(11, 7,    '2026-02-02 09:00:00.000000', 0.80, 'QUIZ',    11, 10),
(12, NULL, '2026-01-14 09:00:00.000000', 0.55, 'READING',  1, 10),
(13, 14,   '2026-01-28 09:00:00.000000', 0.72, 'QUIZ',     1, 10),
-- ── mk ad (19) ───────────────────────────────────────────────────────────────
(14, NULL, '2026-01-10 09:00:00.000000', 0.50, 'READING',  2, 19),
(15, 14,   '2026-01-24 09:00:00.000000', 0.65, 'QUIZ',     2, 19),
(16, NULL, '2026-01-22 10:00:00.000000', 0.55, 'READING',  5, 19),
(17, 10,   '2026-02-01 10:00:00.000000', 0.68, 'QUIZ',     5, 19),
(18, 7,    '2026-02-08 10:00:00.000000', 0.72, 'MICRO',    5, 19),
-- ── test 2 (20) ──────────────────────────────────────────────────────────────
(19, NULL, '2026-01-20 10:00:00.000000', 0.70, 'READING',  5, 20),
(20, 7,    '2026-01-27 10:00:00.000000', 0.82, 'QUIZ',     5, 20),
(21, 7,    '2026-02-03 10:00:00.000000', 0.90, 'DEEP',     5, 20),
(22, NULL, '2026-01-22 10:00:00.000000', 0.68, 'READING',  6, 20),
(23, 7,    '2026-01-29 10:00:00.000000', 0.80, 'QUIZ',     6, 20),
(24, 7,    '2026-02-05 10:00:00.000000', 0.92, 'DEEP',     6, 20),
(25, NULL, '2026-02-05 10:00:00.000000', 0.65, 'READING',  7, 20),
(26, 7,    '2026-02-12 10:00:00.000000', 0.78, 'QUIZ',     7, 20),
(27, 7,    '2026-02-19 10:00:00.000000', 0.88, 'DEEP',     7, 20),
-- ── Corleone (21) ────────────────────────────────────────────────────────────
(28, NULL, '2026-01-20 10:00:00.000000', 0.45, 'READING',  8, 21),
(29, 10,   '2026-01-30 10:00:00.000000', 0.58, 'QUIZ',     8, 21),
(30, NULL, '2026-01-15 14:00:00.000000', 0.60, 'READING', 12, 21),
(31, 7,    '2026-01-22 14:00:00.000000', 0.72, 'QUIZ',    12, 21),
(32, NULL, '2026-01-14 09:00:00.000000', 0.70, 'READING',  1, 21),
(33, 7,    '2026-01-21 09:00:00.000000', 0.82, 'QUIZ',     1, 21),
(34, 7,    '2026-01-28 09:00:00.000000', 0.88, 'DEEP',     1, 21),
(35, 15,   '2026-02-12 09:00:00.000000', 0.92, 'MICRO',    1, 21),
-- ── Camille Petit (29) ───────────────────────────────────────────────────────
(36, NULL, '2026-03-08 11:00:00.000000', 0.65, 'READING', 12, 29),
(37, 7,    '2026-03-15 11:00:00.000000', 0.78, 'QUIZ',    12, 29),
(38, NULL, '2026-03-09 10:00:00.000000', 0.60, 'READING', 13, 29),
(39, 7,    '2026-03-16 10:00:00.000000', 0.72, 'QUIZ',    13, 29),
-- ── Noémie Lambert (27) ──────────────────────────────────────────────────────
(40, NULL, '2026-03-07 14:00:00.000000', 0.50, 'READING',  8, 27),
(41, 14,   '2026-03-21 14:00:00.000000', 0.68, 'QUIZ',     8, 27),
-- ── Julie Martin (25) ────────────────────────────────────────────────────────
(42, NULL, '2026-03-06 10:00:00.000000', 0.60, 'READING',  2, 25),
(43, 7,    '2026-03-13 10:00:00.000000', 0.75, 'QUIZ',     2, 25);


-- ============================================================
-- 39. CRÉNEAUX EMPLOI DU TEMPS (timetable_slots)
-- ============================================================
INSERT IGNORE INTO `timetable_slots`
  (`id`, `classe_id`, `cours_id`, `teacher_id`,
   `jour_semaine`, `heure_debut`, `heure_fin`, `salle`,
   `type_seance`, `date_debut`, `date_fin`, `created_at`)
VALUES
-- ── Classe 4 (L2 Éco Groupe 2) ───────────────────────────────────────────────
(1,  4, 1, 22, 'LUNDI',    '09:00:00', '11:00:00', 'Salle A101',     'CM', '2026-01-06', '2026-06-30', '2026-01-06 08:00:00.000000'),
(2,  4, 1, 22, 'MERCREDI', '14:00:00', '16:00:00', 'Salle TP1',      'TD', '2026-01-06', '2026-06-30', '2026-01-06 08:00:00.000000'),
(3,  4, 2, 22, 'MARDI',    '09:00:00', '11:00:00', 'Salle A102',     'CM', '2026-01-06', '2026-06-30', '2026-01-06 08:00:00.000000'),
(4,  4, 2, 22, 'JEUDI',    '14:00:00', '16:00:00', 'Salle TP2',      'TD', '2026-01-06', '2026-06-30', '2026-01-06 08:00:00.000000'),
(5,  4, 3, 22, 'VENDREDI', '09:00:00', '11:00:00', 'Amphithéâtre B', 'CM', '2026-01-06', '2026-06-30', '2026-01-06 08:00:00.000000'),
(6,  4, 4, 22, 'LUNDI',    '14:00:00', '16:00:00', 'Salle A103',     'CM', '2026-01-06', '2026-06-30', '2026-01-06 08:00:00.000000'),
(7,  4, 4, 22, 'JEUDI',    '09:00:00', '11:00:00', 'Salle A103',     'TD', '2026-01-06', '2026-06-30', '2026-01-06 08:00:00.000000'),
-- ── Classe 5 (M2 Droit Public) ───────────────────────────────────────────────
(8,  5, 3, 22, 'LUNDI',    '10:00:00', '12:00:00', 'Amphithéâtre C', 'CM', '2026-01-06', '2026-06-30', '2026-01-06 08:00:00.000000'),
(9,  5, 3, 22, 'MERCREDI', '10:00:00', '12:00:00', 'Salle B201',     'TD', '2026-01-06', '2026-06-30', '2026-01-06 08:00:00.000000'),
-- ── Classe 7 (test2) ─────────────────────────────────────────────────────────
(10, 7, 1, 22, 'LUNDI',    '14:00:00', '16:00:00', 'Salle C101',     'CM', '2026-01-06', '2026-06-30', '2026-01-06 08:00:00.000000'),
(11, 7, 2, 22, 'MARDI',    '14:00:00', '16:00:00', 'Salle C102',     'CM', '2026-01-06', '2026-06-30', '2026-01-06 08:00:00.000000'),
(12, 7, 5, 22, 'JEUDI',    '10:00:00', '12:00:00', 'Salle TP3',      'CM', '2026-01-06', '2026-06-30', '2026-01-06 08:00:00.000000'),
(13, 7, 5, 22, 'VENDREDI', '14:00:00', '16:00:00', 'Salle TP3',      'TD', '2026-01-06', '2026-06-30', '2026-01-06 08:00:00.000000'),
-- ── Classe 8 (stmg) ──────────────────────────────────────────────────────────
(14, 8, 3, 22, 'MARDI',    '09:00:00', '11:00:00', 'Salle D101',     'CM', '2026-01-06', '2026-06-30', '2026-01-06 08:00:00.000000'),
(15, 8, 4, 22, 'MERCREDI', '14:00:00', '16:00:00', 'Salle D102',     'CM', '2026-01-06', '2026-06-30', '2026-01-06 08:00:00.000000'),
(16, 8, 4, 22, 'VENDREDI', '09:00:00', '11:00:00', 'Salle D102',     'TD', '2026-01-06', '2026-06-30', '2026-01-06 08:00:00.000000');


-- ============================================================
-- 40. COLLABORATION_PROFILES (complément pour étudiants manquants)
-- IDs 1 à 6 déjà insérés dans la section 9 ci-dessus
-- ============================================================
INSERT IGNORE INTO `collaboration_profiles`
  (`id`, `learning_goal`, `matching_enabled`, `max_travel_minutes`, `max_weekly_tutoring`,
   `preferred_group_size`, `preferred_place_mode`, `updated_at`, `student_id`)
VALUES
(7,  'Approfondir les algorithmes ML et pratiquer Scikit-learn en groupe', b'1', 30, 4, 3, 'REMOTE', '2026-03-07 09:00:00.000000', 10),
(8,  'Réviser la macroéconomie et préparer le partiel Éco',               b'1', 45, 3, 2, 'CAMPUS', '2026-03-07 10:00:00.000000', 11),
(9,  'Maîtriser Spring Boot et les APIs REST pour le projet tutoré',      b'1', 20, 5, 2, 'REMOTE', '2026-03-08 09:00:00.000000', 25),
(10, 'Consolider les bases en développement web',                          b'0', 30, 2, 2, 'BOTH',   '2026-03-08 09:00:00.000000', 26),
(11, 'Progresser en droit constitutionnel avant le partiel',               b'1', 40, 3, 3, 'CAMPUS', '2026-03-08 10:00:00.000000', 27),
(12, 'Réviser SQL et les bases de données avancées',                       b'1', 25, 3, 2, 'BOTH',   '2026-03-08 11:00:00.000000', 28),
(13, 'Préparer l''examen de Machine Learning en binôme',                   b'1', 30, 4, 2, 'REMOTE', '2026-03-08 12:00:00.000000', 29),
(14, 'Comprendre les sources du droit et les institutions',                b'1', 50, 2, 4, 'CAMPUS', '2026-03-08 13:00:00.000000', 30);


-- ============================================================
-- 41. STUDENT_AVAILABILITIES (complément pour étudiants manquants)
-- IDs 1 à 11 déjà insérés dans la section 10 ci-dessus
-- ============================================================
INSERT IGNORE INTO `student_availabilities`
  (`id`, `active`, `created_at`, `day_of_week`, `end_time`, `place_mode`, `start_time`, `updated_at`, `student_id`)
VALUES
-- Alice (10)
(12, b'1', '2026-03-07 09:00:00.000000', 'TUESDAY',   '18:00:00.000000', 'REMOTE', '14:00:00.000000', '2026-03-07 09:00:00.000000', 10),
(13, b'1', '2026-03-07 09:00:00.000000', 'THURSDAY',  '17:00:00.000000', 'BOTH',   '09:00:00.000000', '2026-03-07 09:00:00.000000', 10),
-- Bob (11)
(14, b'1', '2026-03-07 10:00:00.000000', 'WEDNESDAY', '20:00:00.000000', 'CAMPUS', '16:00:00.000000', '2026-03-07 10:00:00.000000', 11),
(15, b'1', '2026-03-07 10:00:00.000000', 'FRIDAY',    '17:00:00.000000', 'BOTH',   '09:00:00.000000', '2026-03-07 10:00:00.000000', 11),
-- Julie Martin (25)
(16, b'1', '2026-03-08 09:00:00.000000', 'MONDAY',    '18:00:00.000000', 'REMOTE', '14:00:00.000000', '2026-03-08 09:00:00.000000', 25),
(17, b'1', '2026-03-08 09:00:00.000000', 'THURSDAY',  '21:00:00.000000', 'BOTH',   '18:00:00.000000', '2026-03-08 09:00:00.000000', 25),
-- Kevin Garcia (26)
(18, b'1', '2026-03-08 09:00:00.000000', 'TUESDAY',   '20:00:00.000000', 'BOTH',   '17:00:00.000000', '2026-03-08 09:00:00.000000', 26),
-- Noémie Lambert (27)
(19, b'1', '2026-03-08 10:00:00.000000', 'MONDAY',    '17:00:00.000000', 'CAMPUS', '13:00:00.000000', '2026-03-08 10:00:00.000000', 27),
(20, b'1', '2026-03-08 10:00:00.000000', 'FRIDAY',    '19:00:00.000000', 'BOTH',   '15:00:00.000000', '2026-03-08 10:00:00.000000', 27),
-- Theo Rousseau (28)
(21, b'1', '2026-03-08 11:00:00.000000', 'WEDNESDAY', '21:00:00.000000', 'REMOTE', '18:00:00.000000', '2026-03-08 11:00:00.000000', 28),
-- Camille Petit (29)
(22, b'1', '2026-03-08 12:00:00.000000', 'SATURDAY',  '18:00:00.000000', 'REMOTE', '10:00:00.000000', '2026-03-08 12:00:00.000000', 29),
(23, b'1', '2026-03-08 12:00:00.000000', 'TUESDAY',   '22:00:00.000000', 'REMOTE', '19:00:00.000000', '2026-03-08 12:00:00.000000', 29),
-- Lucas Bernard (30)
(24, b'1', '2026-03-08 13:00:00.000000', 'THURSDAY',  '19:00:00.000000', 'CAMPUS', '14:00:00.000000', '2026-03-08 13:00:00.000000', 30);


-- ============================================================
-- RESET AUTO_INCREMENT
-- ============================================================
ALTER TABLE `chapters`              AUTO_INCREMENT = 15;
ALTER TABLE `chapter_progress`      AUTO_INCREMENT = 49;
ALTER TABLE `exams`                 AUTO_INCREMENT = 6;
ALTER TABLE `failed_notions`        AUTO_INCREMENT = 8;
ALTER TABLE `revision_history`      AUTO_INCREMENT = 44;
ALTER TABLE `timetable_slots`       AUTO_INCREMENT = 17;
ALTER TABLE `collaboration_profiles` AUTO_INCREMENT = 15;
ALTER TABLE `student_availabilities` AUTO_INCREMENT = 25;

-- ============================================================
-- RESET
-- ============================================================
SET FOREIGN_KEY_CHECKS = 1;
