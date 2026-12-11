# incidents-labo-api — Backend

![Backend CI/CD](https://github.com/ProjetFinal-Haroune-Yassine-Salah/incidents-labo-backend/actions/workflows/ci.yml/badge.svg)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=ProjetFinal-Haroune-Yassine-Salah_incidents-labo-backend&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=ProjetFinal-Haroune-Yassine-Salah_incidents-labo-backend)

API REST (Spring Boot 4, Java 25) de signalement et de suivi des incidents sur les postes informatiques des locaux du Cégep.

Frontend associé : [incidents-labo-frontend](https://github.com/ProjetFinal-Haroune-Yassine-Salah/incidents-labo-frontend)

## Architecture

```
Navigateur ──► Ingress NGINX (AKS)
                 ├── /      ──► frontend (React + Nginx)
                 └── /api   ──► backend (Spring Boot, port 8080)
```

| Package | Rôle |
|---|---|
| `model` | Entités (`Local`, `Poste`, `Incident`, `ChangementStatut`) et enums (`Statut`, `Priorite`, `EtatPoste`) |
| `dto` | Corps des requêtes REST (`IncidentRequest`, `StatutRequest`, `PosteRequest`, …) |
| `repository` | Accès aux données en mémoire (`Map`), avec données d'exemple préchargées |
| `service` | Logique métier, validation, filtrage, export CSV |
| `controller` | Points d'entrée REST (`@RestController`) |
| `exception` | Exceptions métier et gestion centralisée des erreurs (`@RestControllerAdvice`) |

## Démarrer en local

```bash
./mvnw spring-boot:run
```

L'API démarre sur `http://localhost:8080`. Swagger : `http://localhost:8080/swagger-ui.html`.

## Tests et couverture

```bash
./mvnw clean test
```

Le rapport JaCoCo est généré dans `target/site/jacoco/index.html`.

## Points d'entrée principaux

| Méthode | URL | Description |
|---|---|---|
| GET | `/api/locaux` | Liste des locaux |
| POST / PUT / DELETE | `/api/locaux/{id}` | Créer, modifier, supprimer un local |
| GET | `/api/postes?localId=` | Liste des postes (filtre optionnel par local) |
| PATCH | `/api/postes/{id}/etat` | Changer l'état d'un poste |
| GET | `/api/incidents` | Liste des incidents, filtres optionnels : `localId`, `priorite`, `statut`, `dateDebut`, `dateFin`, `recherche` |
| GET | `/api/incidents/export` | Télécharger les incidents en CSV (mêmes filtres) |
| GET | `/api/incidents/{id}` | Détail d'un incident |
| POST | `/api/incidents` | Signaler un incident |
| PUT | `/api/incidents/{id}` | Modifier un incident |
| PATCH | `/api/incidents/{id}/statut` | Changer le statut |
| PATCH | `/api/incidents/{id}/assigner` | Assigner un technicien |
| GET | `/api/incidents/{id}/historique` | Historique horodaté des changements de statut |
| DELETE | `/api/incidents/{id}` | Supprimer un incident |

## Bogues corrigés

| Bogue | Correction |
|---|---|
| Un incident pouvait être créé ou modifié avec un `posteId` inexistant | Le service vérifie l'existence du poste (404 sinon) |
| Un incident `FERME` pouvait encore changer de statut | `changerStatut` lance `IllegalStateException` (409) |
| Assigner un technicien rouvrait un incident fermé | `assignerTechnicien` refuse un incident `FERME` (409) |
| Un `posteId` ou `localId` manquant dans le JSON provoquait une `NullPointerException` (500) | Validation explicite, réponse 400 |
| Les messages d'erreur n'étaient pas affichés par le frontend (clé `erreur` au lieu de `message`) | Les réponses d'erreur contiennent maintenant `message` |

## Code smells réusinés

| Smell | Réusinage |
|---|---|
| Primitive Obsession (`statut`, `priorite`, `etat` en `String`) | Enums `Statut`, `Priorite`, `EtatPoste` |
| Long Method (`assignerTechnicien`) | Découpage : `validerNomTechnicien`, `formaterNomTechnicien`, `determinerStatutApresAssignation` |
| Nombres magiques et conditionnel répété (`calculerDelaiCibleHeures`) | Plafonds et facteurs déplacés dans l'enum `Priorite` |
| Validation dupliquée entre `creer` et `modifier` | Méthode `validerChampsIncident` |
| `Map<String, Object>` comme corps de requête | DTOs (`record`) dans le package `dto` |
| `System.out.println` | Logger SLF4J |

## Fonctionnalités ajoutées (backlog)

| # | Fonctionnalité | Détail |
|---|---|---|
| 1 | Historique des statuts | Chaque transition est horodatée — `GET /api/incidents/{id}/historique` |
| 3 | Filtrage et recherche | Paramètres optionnels sur `GET /api/incidents` |
| 5 | Mise hors service automatique | Un poste passe `HORS_SERVICE` quand il atteint le seuil d'incidents `HAUTE` non résolus (`incidents.seuil-hors-service`, 3 par défaut, configurable par ConfigMap) |
| 6 | Export CSV | `GET /api/incidents/export`, séparateur `;` et BOM UTF-8 pour Excel |

## CI/CD

Le pipeline `.github/workflows/ci.yml` s'exécute sur chaque PR et push vers `main`/`develop` :
build Maven + tests + rapport JaCoCo → analyse SonarCloud → image Docker scannée par Trivy.
Sur `main` et sur un tag `vX.Y.Z`, l'image est publiée sur GHCR
(`ghcr.io/projetfinal-haroune-yassine-salah/incidents-labo-backend`) et une Release GitHub est créée.

## Déploiement sur AKS (Helm)

Prérequis : un cluster AKS, `kubectl`, `helm` et un contrôleur Ingress NGINX installé.

```bash
az aks get-credentials --resource-group <groupe> --name <cluster>
helm upgrade --install incidents-labo ./helm/incidents-labo \
  --set backend.image.tag=<version> \
  --set frontend.image.tag=<version>
kubectl get pods
kubectl get ingress
```

L'application est accessible à l'adresse IP de l'Ingress. Le seuil de mise hors service se change avec
`--set backend.config.seuilHorsService=5`. Les manifestes Kubernetes bruts sont aussi disponibles dans `k8s/`.

## Gitflow

`main` (versions publiées) ← `release/*` ← `develop` ← `feature/*`. Aucun push direct sur `main` ou `develop` :
chaque changement passe par une PR revue par un coéquipier, avec un CI vert.
Voir [CHANGELOG.md](CHANGELOG.md) pour l'historique des versions.