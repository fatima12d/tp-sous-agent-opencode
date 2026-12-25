# Workflow de développement d'une fonctionnalité

## Objectif

Suivre le workflow obligatoire décrit dans `AGENTS.md`. Ce fichier précise les
consignes propres au développement d'une fonctionnalité.

## Étapes

1. **PLAN** — Demander à `backend-developer` un plan uniquement, sans modification,
   avec les fichiers et interfaces concernés.
2. **CODE** — Faire réaliser le backend par `backend-developer`, un fichier à la
   fois. Faire intervenir `frontend`, un composant à la fois, uniquement si le
   besoin concerne une application Angular présente ou explicitement demandée.
   Pour la persistance, faire intervenir `database-specialist` sur les interfaces
   convenues.
3. **TEST** — Demander à `test-engineer` d'écrire ou d'adapter les tests puis
   d'exécuter `mvn test`. Utiliser uniquement les commandes de test frontend déjà
   configurées.
4. **CORRECTION** — En cas d'échec, demander à l'agent responsable une correction
   limitée au problème signalé, puis reprendre à TEST.
5. **REVUE** — Demander une revue en lecture seule à `code-reviewer`. Pour tout
   problème relevé, corriger de façon ciblée, reprendre à TEST puis refaire la revue.
6. **VALIDATION** — Présenter les résultats à l'humain et attendre son accord.
7. **DEPLOIEMENT** — Après accord explicite seulement, faire intervenir
   `deployeur`, si une cible et une procédure de déploiement existent.

## Conditions de fin

- Le rapport indique les fichiers modifiés et les résultats réellement observés.
- Sans validation humaine, la tâche reste en attente et aucun déploiement n'est lancé.
