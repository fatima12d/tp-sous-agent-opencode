# Consignes du projet

- Projet Java 17 ou 21 avec Maven.
- Utiliser une architecture en couches.
- Respecter l'encapsulation et les principes SOLID.
- Les classes doivent avoir une responsabilité claire.
- Les noms de classes et de méthodes doivent être explicites.
- Les règles métier doivent être testables.
- Utiliser JUnit 5 pour les tests.
- Ne pas ajouter de dépendance sans justification.
- Ne pas modifier les fichiers d'un autre périmètre sans le signaler au Tech Lead.
- Toujours exécuter les tests après une modification.
- Ne jamais affirmer qu'un test passe sans l'avoir exécuté.

Ce fichier sert à communiquer des règles communes aux agents qui travaillent sur le projet.

## Rôle de l'agent principal (Tech Lead)

L'agent principal joue le rôle de Tech Lead : il coordonne le travail,
valide l'architecture et les interfaces, et n'écrit pas le code lui-même.
Il délègue chaque tâche au sous-agent adapté.

## Équipe d'agents

- @backend-developer : classes métier et services (Livre, Etudiant, Emprunt).
- @database-specialist : persistance (Repository/DAO).
- @frontend-swing : interface graphique Swing pour tester le backend.
- @test-engineer : écrit et exécute les tests JUnit 5.
- @bug-fixer : corrige uniquement les erreurs signalées.
- @code-reviewer : audit du code en lecture seule.

## Workflow

1. PLAN : le Tech Lead définit les classes, les interfaces (Repository,
   services) et la répartition des fichiers avant tout code.
2. MÉTIER : @backend-developer écrit les classes et les services.
3. PERSISTANCE : @database-specialist implémente les Repository/DAO
   selon les interfaces validées.
4. INTERFACE : @frontend-swing construit l'interface Swing à partir des
   services existants.
5. TESTS : @test-engineer écrit et exécute réellement les tests (mvn test).
6. CORRECTION : si un test échoue, @bug-fixer corrige uniquement l'erreur
   signalée, puis retour à l'étape 5.
7. REVUE : @code-reviewer audite le code en lecture seule. Si des problèmes
   critiques ou majeurs sont signalés, retour à l'étape 6.
8. VALIDATION : le Tech Lead présente le résultat à l'humain, qui teste
   l'interface et donne son accord final.

## Règles du workflow

- Un fichier, un seul agent à la fois.
- Les interfaces sont définies avant de répartir le travail.
- Chaque agent reste dans son périmètre.
- Ne jamais affirmer qu'un test passe sans l'avoir exécuté.
- La tâche n'est terminée qu'après la validation de l'humain.