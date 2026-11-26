# Journal IA — Kilasy

Outil utilisé : Kilo (assistant IA), dans l'environnement de développement.


## Échanges

### Demande C1 — Pénalité de retard
Demande client : les soumissions rendues après l'échéance perdent 10 % de la note par jour de retard entamé, plafond −50 %, note jamais négative, et note pénalisée identique dans la correction, le relevé et l'export CSV.

Ce que l'IA propose :
- Créer une classe utilitaire `GradeCalculator` (source unique de vérité) : `penalizedGrade(raw, max, deadline, submittedAt)` et `daysLate(...)`.
- Calcul à la volée (pas de migration SQL), avec arrondi unique HALF_UP à 1 décimale et borne ≥ 0.
- Faire pointer les 4 calculs existants vers cette fonction.

Ce qui est gardé :
- Les 4 remplacements (grade + e-mail, GET soumission, relevé, CSV) utilisent `GradeCalculator`.
- `late` (booléen) et le reste du comportement inchangés.
- Pas de modification de `schema.sql` / `data.sql`.

### Tests
Ce que l'IA propose :
- Ajouter la dépendance `spring-boot-starter-test` (scope test) dans `pom.xml`.
- Écrire des tests unitaires sur `GradeCalculator`, la source unique de vérité.

Ce qui est gardé :
- `src/test/java/hei/school/GradeCalculatorTest.java` : 10 tests couvrant à l'heure (16), 2 h → 1 jour (14,4), 3 jours (11,2), 8 jours → plafond (8,0), soumission le jour de l'échéance, note jamais négative, barème 10, arrondi HALF_UP et `daysLate`.
- `mvn test` passe (10/10).

## Bilan
- Fichiers modifiés :
  - `pom.xml` (dépendance de test)
  - `src/main/java/hei/school/GradeCalculator.java` (nouveau)
  - `src/main/java/hei/school/SubmissionController.java`
  - `src/main/java/hei/school/GradeReport.java`
  - `src/main/java/hei/school/CsvExport.java`
  - `src/test/java/hei/school/GradeCalculatorTest.java` (nouveau)
  - `JOURNAL_IA.md`

### Demande C2 — Notification SMS (simulée) à la publication d'une note
Demande client : après la publication d'une note, envoyer un SMS simulé au numéro du profil de l'étudiant, en plus de l'e-mail. L'échec de l'envoi SMS ne doit pas empêcher la publication ni l'envoi de l'e-mail.

Ce que l'IA propose :
- Créer une interface `SmsSender` et une implémentation `@Component LoggingSmsSender` qui journalise `[SMS] <numéro> : <message>`.
- Injecter `SmsSender` dans `SubmissionController` et appeler `send(...)` dans un `try/catch` après `mailSender.send(...)`.
- Ignorer silencieusement les numéros null/vides, ne pas remonter l'exception.

Ce qui est gardé :
- `SmsSender.java` (nouveau) et `LoggingSmsSender.java` (nouveau).
- `SubmissionController.grade` : bloc SMS best-effort après l'e-mail.
- Le même `BigDecimal grade` pénalisé que l'e-mail, formaté avec virgule.
- Pas de modification de `schema.sql` / `data.sql`.

### Tests
Ce que l'IA propose :
- Test Mockito `SubmissionControllerGradeNotificationTest` avec `SmsSender` qui lève une exception.

Ce qui est gardé :
- `src/test/java/hei/school/SubmissionControllerGradeNotificationTest.java` : 2 tests (succès + panne) — `update` appelé, e-mail envoyé, SMS envoyé ; en panne, aucune exception ne remonte.
- `mvn test` passe (12/12).

## Bilan
- Fichiers modifiés :
  - `src/main/java/hei/school/SmsSender.java` (nouveau)
  - `src/main/java/hei/school/LoggingSmsSender.java` (nouveau)
  - `src/main/java/hei/school/SubmissionController.java`
  - `src/test/java/hei/school/SubmissionControllerGradeNotificationTest.java` (nouveau)
  - `JOURNAL_IA.md`

### Demande C3 — Exercices minutés
Demande client : certains exercices deviennent minutés (durée en minutes) ; le décompte démarre à l'ouverture ; soumission après la fin refusée (HTTP 422) ; exercices sans durée inchangés ; pénalité C1 si échéance aussi ; relevé indique le temps utilisé.

Ce que l'IA propose :
- Rendre `deadline` nullable et ajouter `duration_minutes` + table `exercise_session` (started_at).
- Endpoint `POST /exercises/{id}/start` pour démarrer le décompte.
- Vérification d'expiration dans `submit` (422) ; `GradeCalculator` null-safe.
- Relevé/CSV : temps utilisé pour exercices minutés.

Ce qui est gardé :
- `schema.sql`, `Exercise.java`, `ExerciseController.java`, `SubmissionController.java`, `GradeReport.java`, `CsvExport.java`, `GradeCalculator.java`.
- `mvn test` passe (12/12).

## Bilan
- Fichiers modifiés :
  - `src/main/resources/schema.sql`
  - `src/main/java/hei/school/Exercise.java`
  - `src/main/java/hei/school/ExerciseController.java`
  - `src/main/java/hei/school/SubmissionController.java`
  - `src/main/java/hei/school/GradeReport.java`
  - `src/main/java/hei/school/CsvExport.java`
  - `src/main/java/hei/school/GradeCalculator.java`
  - `JOURNAL_IA.md`
