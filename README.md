# univ-microservices — Application e-commerce en microservices

Migration du projet Maven monolithique [`slamalotfi/univ`](https://github.com/slamalotfi/univ) vers **six applications Spring Boot autonomes**, conteneurisées avec Docker et orchestrées avec Docker Compose (TD n°1), puis déployées sur Kubernetes / Minikube (TD n°2).

- Dépôt GitHub : `https://github.com/dinaaak18/univ-microservices`
- Images Docker Hub : `https://hub.docker.com/u/dinaaak`

## Architecture

```
                 Client (curl, navigateur)
                           │  :9000
                   ┌───────▼────────┐
                   │ gateway-service│  routage /api/v1/**  (lb://nom-logique)
                   └───┬────┬────┬──┘
          ┌────────────┘    │    └─────────────┐
 ┌────────▼────────┐ ┌──────▼──────────┐ ┌─────▼────────────┐
 │catalogue-service│◄─┤commande-service │◄─┤ paiement-service │   OpenFeign (appels synchrones)
 │      :8081      │ │      :8082      │ │      :8083       │
 └────────┬────────┘ └──────┬──────────┘ └─────┬────────────┘
   catalogue_db        commande_db         paiement_db          1 base PostgreSQL par service

 discovery-service (Eureka, :8761)  : registre où chaque service s'inscrit sous son nom logique
 config-service (Config Server, :8888) : configuration centralisée lue au démarrage par chaque service
```

| Service | Rôle | Port | Image Docker | Base de données |
|---|---|---|---|---|
| [discovery-service](discovery-service/README.md) | Serveur Eureka (découverte de services) | 8761 | `discovery-service:1.0` | — |
| [config-service](config-service/README.md) | Spring Cloud Config Server (profil `native`) | 8888 | `config-service:1.0` | — |
| [catalogue-service](catalogue-service/README.md) | Gestion des produits | 8081 | `catalogue-service:1.0` | `catalogue_db` |
| [commande-service](commande-service/README.md) | Gestion des commandes, appelle catalogue | 8082 | `commande-service:1.0` | `commande_db` |
| [paiement-service](paiement-service/README.md) | Gestion des paiements, appelle commande | 8083 | `paiement-service:1.0` | `paiement_db` |
| [gateway-service](gateway-service/README.md) | Spring Cloud Gateway (point d'entrée unique) | 9000 | `gateway-service:1.0` | — |

**Ordre de démarrage :** PostgreSQL → discovery-service et config-service → catalogue, commande, paiement → gateway.

## Prérequis

- JDK 25, Maven (ou le Maven Wrapper `./mvnw` fourni), Git
- Docker Desktop (Docker Engine + Docker Compose v2)

## Structure du dépôt

```
univ-microservices/
├── pom.xml                  POM parent (Spring Boot 4.1.2, Spring Cloud 2025.1.2, Java 25)
├── docker-compose.yml       orchestration locale des 9 conteneurs
├── .env.example             modèle du fichier .env (mot de passe des bases)
├── discovery-service/       ┐
├── config-service/          │  chaque dossier = une application Spring Boot autonome :
├── catalogue-service/       │  pom.xml, classe principale, ressources, Dockerfile, README
├── commande-service/        │
├── paiement-service/        │
└── gateway-service/         ┘
```

Le POM parent ne sert qu'à mutualiser les versions (Spring Boot, Spring Cloud). Chaque module déclare ses propres dépendances et produit son propre JAR exécutable.

## Démarrage rapide (Docker Compose)

```bash
cp .env.example .env            # puis définir DB_PASSWORD
./mvnw clean package            # compile les 6 JARs et exécute les tests unitaires
docker compose up -d --build    # construit les 6 images et lance les 9 conteneurs
docker compose ps               # attendre l'état "healthy"
```

Vérifications :

```bash
open http://localhost:8761                                  # tableau de bord Eureka
curl http://localhost:8888/catalogue-service/default        # Config Server
curl -i http://localhost:9000/api/v1/produits               # API via la Gateway
curl -i http://localhost:9000/api/v1/commandes
curl -i http://localhost:9000/api/v1/paiements
```

Scénario complet (produit → commande → paiement) :

```bash
curl -i -X POST http://localhost:9000/api/v1/produits -H "Content-Type: application/json" \
  -d '{"nom":"Clavier","description":"Clavier mecanique","prix":50.0,"quantiteStock":10}'
curl -i -X POST http://localhost:9000/api/v1/commandes -H "Content-Type: application/json" \
  -d '{"lignes":[{"produitId":1,"quantite":2}]}'
curl -i -X POST http://localhost:9000/api/v1/paiements -H "Content-Type: application/json" \
  -d '{"commandeId":1,"modePaiement":"CARTE_BANCAIRE"}'
```

Résultat attendu : `201` à chaque appel, `montantTotal` = 100.0 pour la commande et `montant` = 100.0 pour le paiement.

Arrêt sans perte de données (les volumes sont conservés) :

```bash
docker compose down        # ne pas ajouter -v, qui supprimerait les volumes
```

## Démarrage sans Docker (développement)

Un terminal par application, depuis la racine, avec un PostgreSQL local sur le port 5433 contenant les bases `catalogue_db`, `commande_db` et `paiement_db` :

```bash
docker run -d --name pg-univ -p 5433:5432 -e POSTGRES_PASSWORD=root postgres:17
for db in catalogue_db commande_db paiement_db; do docker exec pg-univ psql -U postgres -c "CREATE DATABASE $db;"; done

./mvnw clean package
java -jar discovery-service/target/discovery-service-1.0.jar
java -jar config-service/target/config-service-1.0.jar
java -jar catalogue-service/target/catalogue-service-1.0.jar
java -jar commande-service/target/commande-service-1.0.jar
java -jar paiement-service/target/paiement-service-1.0.jar
java -jar gateway-service/target/gateway-service-1.0.jar
```

## Variables d'environnement

Chaque valeur a une valeur par défaut adaptée au lancement local ; Docker Compose les surcharge pour utiliser les noms DNS des conteneurs.

| Variable | Utilisée par | Défaut (local) | Valeur dans Docker Compose |
|---|---|---|---|
| `CONFIG_URL` | catalogue, commande, paiement, gateway | `http://localhost:8888` | `http://config-service:8888` |
| `EUREKA_URL` | catalogue, commande, paiement, gateway | `http://localhost:8761/eureka/` | `http://discovery-service:8761/eureka/` |
| `EUREKA_INSTANCE_PREFERIPADDRESS` | idem | `false` | `true` (inscription avec l'IP du conteneur) |
| `DB_URL` | catalogue, commande, paiement | `jdbc:postgresql://localhost:5433/<service>_db` | `jdbc:postgresql://<service>-db:5432/<service>_db` |
| `DB_USER` | idem | `postgres` | `postgres` |
| `DB_PASSWORD` | idem + bases PostgreSQL | `root` | lu dans `.env` |

## Tests

```bash
./mvnw test                       # tous les modules
./mvnw test -pl commande-service  # un seul module
```

Les tests unitaires (JUnit 5 + Mockito) testent la couche `service` avec des *mocks* (objets simulés) du repository et des clients Feign : ni base de données ni Eureka ne sont nécessaires.

## Publication des images (Docker Hub)

```bash
docker login
U=VOTRE_USER_DOCKERHUB
for s in discovery config catalogue commande paiement gateway; do
  docker buildx build --platform linux/amd64,linux/arm64 -t $U/$s-service:1.0 --push ./$s-service
done
```
