# Changelog

Toutes les modifications notables de ce projet sont documentées ici.
Format inspiré de [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/), versions selon [SemVer](https://semver.org/lang/fr/).

## [1.1.1] - 2026-12-10

### Corrigé
- Pipeline CI/CD : permissions restreintes par job, actions v5, exécution de SonarCloud avec `sonar-maven-plugin` et couverture JaCoCo, alignement des tags GHCR (`vX.Y.Z`) — CORRECTIF (PATCH)
- Ajout du badge Quality Gate SonarCloud dans `README.md`

## [1.1.0] - 2026-12-07

### Ajouté
- Historique horodaté des changements de statut et endpoint `GET /api/incidents/{id}/historique` (Feature 1) — MINEUR
- Filtrage et recherche des incidents sur `GET /api/incidents` (Feature 3) — MINEUR
- Statistiques par local avec `GET /api/locaux/{id}/statistiques` (Feature 4) — MINEUR
- Mise hors service automatique d'un poste selon un seuil configurable d'incidents `HAUTE` non résolus (Feature 5) — MINEUR
- Export CSV des incidents avec `GET /api/incidents/export` (Feature 6) — MINEUR
- Manifestes Kubernetes (`k8s/`) et chart Helm (`helm/incidents-labo`) pour le déploiement sur AKS (images multi-arch `amd64`/`arm64`)

## [1.0.0] - 2026-12-06

### Corrigé
- Validation de l'existence du `posteId` à la création et à la modification d'un incident
- Un incident `FERME` ne peut plus changer de statut ni être réassigné
- Plus de `NullPointerException` (500) quand un id est manquant dans le JSON : réponse 400
- Les réponses d'erreur contiennent le champ `message` lu par le frontend

### Modifié (réusinage, comportement préservé)
- Enums `Statut`, `Priorite`, `EtatPoste` au lieu de chaînes
- DTOs pour les corps de requête au lieu de `Map<String, Object>`
- Découpage de `assignerTechnicien` et factorisation de la validation des incidents
- Logique du délai cible déplacée dans l'enum `Priorite` (fin des nombres magiques)
- Logger SLF4J au lieu de `System.out.println`

### Ajouté
- Tests unitaires et d'intégration (services, repositories, contrôleurs avec MockMvc) et couverture JaCoCo
- Pipeline CI/CD GitHub Actions : Maven, JaCoCo, SonarCloud, Trivy, GHCR, Release
- Dockerfile multi-stage