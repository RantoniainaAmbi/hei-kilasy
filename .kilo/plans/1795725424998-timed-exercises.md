# C3 — Exercices minutés

## Contexte
C1/C2 poussés. Ajout d'une durée optionnelle par exercice et d'un démarrage de décompte par étudiant.

## Décisions
- `exercise.duration_minutes INTEGER` nullable ; `deadline DATE` devient nullable (au moins l'un des deux requis).
- Table `exercise_session (exercise_id, student_id, started_at)` avec contrainte unique, pour tracer le démarrage.
- `GradeCalculator.penalizedGrade` accepte `deadline` nullable (pas de pénalité si null).
- `POST /exercises/{id}/start` avec body `{studentId}` crée/renvoie la session (premier démarrage conservé).
- Soumission après `started_at + duration` → HTTP 422 avec message explicite.
- Exercices sans durée inchangés ; pénalité C1 s'applique si deadline présente.
- Relevé/CSV : temps utilisé (minutes) pour exercices minutés.

## Tâches
1. `schema.sql` : `deadline` nullable, `duration_minutes INTEGER`, table `exercise_session`.
2. `Exercise.java` : champs `deadline` (nullable) + `durationMinutes`.
3. `ExerciseController` : list/get null-safe ; create valide au moins deadline ou durée ; endpoint start.
4. `SubmissionController.submit` : vérification durée/démarrage/expiration (422) ; late penalty null-safe.
5. `SubmissionController.grade` + `get` : null-safe deadline.
6. `GradeReport.build` + `CsvExport.export` : null-safe, temps utilisé.
7. `GradeCalculator` : deadline nullable.
8. Tests + `mvn test`, commit C3, push.

## Risques
- Migration : `docker compose down` puis `up` requis.
- Exercices sans démarrage pour un exercice minuté : refuser la soumission (422).
- Deadline null dans ORDER BY / comparaisons.