# discovery-service

Serveur **Eureka** (Spring Cloud Netflix) : registre de services. Chaque microservice s'y inscrit au démarrage sous son **nom logique** (`spring.application.name`) avec son adresse IP et son port, puis lui envoie un *heartbeat* (signal de vie) toutes les 30 s. La Gateway et les clients OpenFeign interrogent ce registre pour résoudre un nom comme `catalogue-service` en adresse réelle.

| | |
|---|---|
| Port | 8761 |
| Tableau de bord | http://localhost:8761 |
| Image Docker | `discovery-service:1.0` |
| Dépend de | — (démarre en premier) |

## Dépendances principales

- `spring-cloud-starter-netflix-eureka-server`
- `spring-boot-starter-web`, `spring-boot-starter-actuator`

## Configuration (`src/main/resources/application.properties`)

```properties
spring.application.name=discovery-service
server.port=8761
eureka.client.register-with-eureka=false   # le serveur ne s'inscrit pas auprès de lui-même
eureka.client.fetch-registry=false         # ni ne télécharge le registre
management.endpoints.web.exposure.include=health,info
```

Ce service ne lit pas le Config Server : il doit pouvoir démarrer avant tous les autres.

## Endpoints

| Méthode | Chemin | Description |
|---|---|---|
| GET | `/` | Tableau de bord Eureka (instances inscrites) |
| GET | `/eureka/apps` | Registre au format XML/JSON |
| GET | `/actuator/health` | État de santé (utilisé par le healthcheck Docker) |

## Construire et lancer

```bash
# depuis la racine du dépôt
./mvnw clean package -pl discovery-service
java -jar discovery-service/target/discovery-service-1.0.jar

# image Docker
docker build -t discovery-service:1.0 discovery-service
docker run -d --name discovery-service -p 8761:8761 discovery-service:1.0
```

## Vérification

Ouvrir http://localhost:8761. Une fois les autres services lancés, on doit voir CATALOGUE-SERVICE, COMMANDE-SERVICE, PAIEMENT-SERVICE et GATEWAY-SERVICE à l'état UP. discovery-service et config-service n'y figurent pas : le premier ne s'inscrit pas lui-même, le second n'a pas de client Eureka.
