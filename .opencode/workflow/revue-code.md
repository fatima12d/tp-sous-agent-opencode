# Workflow de revue de code

## Objectif

Évaluer un diff sans le modifier et fournir des observations vérifiables et priorisées.

## Étapes

1. Délimiter le diff et lire les règles du projet dans `AGENTS.md`.
2. Confier l'examen à `code-reviewer`, qui ne doit modifier aucun fichier.
3. Vérifier que chaque observation cite le fichier et le contexte, décrit le risque et distingue les faits des hypothèses.
4. Classer les observations par gravité et proposer une correction pour chacune.
5. Transmettre les problèmes à corriger à l'agent responsable, en correction ciblée.
   Après les corrections, reprendre les tests puis refaire la revue.
6. Ne pas déclarer les tests réussis s'ils n'ont pas été exécutés. Rapporter le
   résultat exact de `mvn test` lorsqu'il est exécuté.

## Conditions de fin

- Le rapport distingue les problèmes avérés des suggestions.
- Les observations sont limitées au diff et à ses effets directs.
- Aucun fichier n'a été modifié dans le cadre de la revue.
