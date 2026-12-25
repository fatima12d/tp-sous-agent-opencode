# Consignes du projet

- Projet Java 17 ou 21 avec Maven.
- Utiliser une architecture en couches.
- Respecter l’encapsulation et les principes SOLID.
- Les classes doivent avoir une responsabilité claire.
- Les noms de classes et de méthodes doivent être explicites.
- Les règles métier doivent être testables.
- Utiliser JUnit 5 pour les tests.
- Ne pas ajouter de dépendance sans justification.
- Ne pas modifier les fichiers d’un autre périmètre sans le signaler au Tech Lead.
- Toujours exécuter les tests après une modification.
- Ne jamais affirmer qu’un test passe sans l’avoir exécuté.

Ce fichier sert à communiquer des règles communes aux agents qui travaillent sur le projet.

## Workflow du projet

L'agent principal coordonne les sous-agents et ne modifie pas lui-même le code.
Il suit les étapes ci-dessous dans l'ordre et attend le résultat d'une étape avant
de lancer la suivante.

### Correspondance des rôles

Les noms d'agents utilisables sont les noms des fichiers sous `.opencode/agents`,
sans l'extension `.md`.

- `backend-developer` assure le rôle de planificateur en mode planification,
  le rôle de développeur backend en mode implémentation, et le rôle de correcteur
  en mode correction ciblée. Ce sont des missions distinctes, à demander dans des
  appels séparés.
- `database-specialist` intervient uniquement sur la persistance, après validation
  des interfaces.
- `frontend` développe l'interface Angular, si une application Angular existe ou
  si sa création est explicitement demandée.
- `test-engineer` écrit les tests et exécute les tests concernés.
- `code-reviewer` effectue la revue en lecture seule.
- `deployeur` publie le frontend uniquement après validation explicite de l'humain.

### Étapes obligatoires

1. **PLAN** — Demander à `backend-developer`, en mode planification uniquement,
   un plan court avec les fichiers à créer ou modifier et les interfaces à respecter
   (notamment routes API et formats JSON, si concernés). Il ne doit modifier aucun
   fichier pendant cette étape.
2. **CODE** — Suivre le plan validé. Confier à `backend-developer` un seul fichier
   backend à la fois et à `frontend` un seul composant Angular à la fois. Attendre
   la fin de chaque intervention avant d'en confier une autre. Faire intervenir
   `database-specialist` pour la persistance, avec les mêmes règles de périmètre.
3. **TEST** — Demander à `test-engineer` d'ajouter ou d'adapter les tests, puis
   d'exécuter réellement `mvn test` et de rapporter le résultat observé sans le
   reformuler en succès si la commande échoue. Pour un frontend, exécuter aussi
   uniquement les tests prévus par sa configuration existante.
4. **CORRECTION** — Si un test échoue, confier uniquement l'erreur signalée et
   le fichier concerné à l'agent responsable, en mode correction ciblée. Reprendre
   à l'étape TEST après la correction.
5. **REVUE** — Demander à `code-reviewer` une revue en lecture seule. Si un
   problème est signalé, le transmettre à l'agent responsable en correction
   ciblée, puis reprendre à l'étape TEST et refaire la revue.
6. **VALIDATION** — Présenter à l'humain le résumé, les fichiers modifiés, les
   résultats des tests et les points restant à résoudre. Attendre son accord
   explicite avant de poursuivre.
7. **DEPLOIEMENT** — Après l'accord explicite de l'humain seulement, demander à
   `deployeur` de publier le frontend, en suivant la procédure de déploiement
   existante. Si aucune application frontend ou configuration de déploiement
   n'existe, ne rien publier et signaler le blocage.

### Règles d'exécution

- Un seul agent travaille sur un fichier à la fois.
- Ne pas inventer de routes, formats, commandes de test, environnements ou cibles
  de déploiement : faire préciser les éléments manquants.
- Ne jamais déployer sans validation explicite de l'humain.
- La tâche reste en attente tant que l'humain n'a pas validé le résultat.
