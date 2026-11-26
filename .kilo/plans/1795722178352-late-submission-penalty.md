# C2 — Notification SMS (simulée) à la publication d'une note

## Contexte
C1 est poussé (commit `544951c` sur `main` de `RantoniainaAmbi/hei-kilasy.git`, vérifié via `git ls-remote`).
`SubmissionController.grade` (PUT `/submissions/{id}/grade`) : valide les points → `jdbcTemplate.update` (note publiée) → calcule la note pénalisée → envoie l'e-mail. Le client veut **aussi** un SMS simulé vers le numéro du profil.

## Critères d'acceptation → décisions
1. **E-mail + SMS simulé** : après l'e-mail, appeler un `SmsSender` qui journalise `[SMS] <numéro> : <message>`.
2. **Échec SMS ⇒ note publiée quand même** : la note est déjà en base (update en amont). L'appel SMS est dans un `try/catch` : on journalise un avertissement, on **ne remonte pas** l'exception → endpoint 200, e-mail déjà parti, note conservée.
3. **Changer de fournisseur sans toucher à la notation** : interface `SmsSender` + implémentation `@Component`. La notation dépend de l'interface ; changer de fournisseur = remplacer le bean.
4. **Test de panne** : test Mockito avec un `SmsSender` qui lève une exception → vérifier que `update` a été appelé (note publiée) et qu'aucune exception ne remonte.

## Détails d'implémentation
Ordre cible dans `grade` (après validation des points) :
1. `jdbcTemplate.update(...)` — publication (inchangé).
2. calcul `grade` pénalisée + e-mail (inchangé).
3. **Nouveau** : si `phone` non vide → `try { smsSender.send(phone, texte); } catch (Exception ex) { System.err.println("Échec de l'envoi SMS au " + phone + " : " + ex.getMessage()); }`.

- `texte` = `Votre note pour « <title> » est disponible : <grade>/20.` avec `grade` = même `BigDecimal` que l'e-mail, formaté avec virgule (`grade.toPlainString().replace('.', ',')`) pour coller à l'exemple.
- `LoggingSmsSender` ajoute le préfixe `[SMS] <to> : ` → `[SMS] +261 34 00 000 03 : Votre note pour « Tri à bulles » est disponible : 11,2/20.`
- Cas limites : `phone` null/vide → pas de SMS, pas d'erreur ; ré-notation → renvoie un SMS (acceptable) ; échec e-mail → non géré (comportement existant, hors périmètre), la note reste publiée.

## Tâches
1. **`src/main/java/hei/school/SmsSender.java`** (nouveau) : `public interface SmsSender { void send(String to, String message); }`.
2. **`src/main/java/hei/school/LoggingSmsSender.java`** (nouveau) : `@Component`, `System.out.println("[SMS] " + to + " : " + message)`.
3. **`SubmissionController.java`** : `@Autowired private SmsSender smsSender;` + bloc SMS (étape 3 ci-dessus) après `mailSender.send(...)`.
4. **`src/test/java/hei/school/SubmissionControllerGradeNotificationTest.java`** (nouveau) : `@ExtendWith(MockitoExtension.class)`, `@Mock JdbcTemplate`, `@Mock JavaMailSender`, `@Mock SmsSender`, `@InjectMocks SubmissionController`.
   - Ligne mockée (`Map<String,Object>`) avec : `max_points`=20 (BigDecimal), `deadline`=`java.sql.Date.valueOf("2026-11-10")`, `submitted_at`=`Timestamp.valueOf("2026-11-13 10:00:00")`, `full_name`="Clara", `email`="clara@...", `title`="Tri à bulles", `phone`="+261 34 00 000 03".
   - Stub `jdbcTemplate.queryForList(anyString(), any())` → `[row]` ; `mailSender.send(any())` → no-op.
   - **Succès** : `grade(1L, Map.of("points",15,"feedback","ok"))` → `verify` `update` (note publiée), `mailSender.send`, `smsSender.send` ; `assertDoesNotThrow`.
   - **Panne** : `doThrow(new RuntimeException("SMS down")).when(smsSender).send(anyString(), anyString())` → `assertDoesNotThrow`, `verify` `update` appelé, `verify` `smsSender.send` appelé, réponse OK.
5. **`JOURNAL_IA.md`** : demande C2, propositions IA, gardé/corrigé/refusé, fichiers modifiés.
6. **Vérification** : `mvn test` vert, puis **commit `C2`** + **push** vers `https://github.com/RantoniainaAmbi/hei-kilasy.git` branche `main`.

## Validation
- `mvn test` vert (C1 + tests SMS).
- Critère 1 : log `[SMS] ...` + e-mail Mailpit.
- Critère 2 : test panne → `update` appelé, 200, e-mail envoyé.
- Critère 3 : changement de fournisseur = nouveau bean, zéro modification de `SubmissionController`.

## Risques / hors périmètre
- Pas de vrai fournisseur SMS (logs).
- Pas d'authentification, pas de changement `schema.sql` / `data.sql`.
- Échec e-mail non géré (existant).
- `StudentController.java` garde l'artefact d'espacement C1.

## À exécuter par un agent capable d'implémenter
Implique éditions de sources + commandes mutantes (`mvn`, `git commit/push`) : à faire en mode implémentation, pas en mode plan.