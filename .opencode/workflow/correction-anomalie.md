# Workflow de correction d'une anomalie

## Objectif

Suivre les étapes de `AGENTS.md` pour corriger une anomalie sans introduire de
changements hors périmètre.

## Étapes

1. Reproduire le problème et établir le comportement attendu. Demander un plan à
   `backend-developer` en mode planification, sans modification de fichier.
2. Demander à `test-engineer` un test de non-régression, puis l'exécution réelle
   de `mvn test`.
3. En cas d'échec, confier uniquement l'erreur observée au spécialiste de la
   couche concernée (`backend-developer`, `database-specialist` ou `frontend`),
   un fichier à la fois.
4. Reprendre à l'étape des tests après chaque correction.
5. Quand les tests sont validés, demander la revue en lecture seule à
   `code-reviewer`. Toute observation à corriger repasse par correction, tests,
   puis revue.
6. Présenter le résultat à l'humain et attendre sa validation.

## Conditions de fin

- La cause de l'anomalie et la correction sont expliquées.
- Le test de non-régression et les tests du projet ont été exécutés.
- Les résultats réels, les fichiers modifiés et toute limite restante sont rapportés.
- Aucun déploiement n'est effectué avant validation humaine explicite.
