# gateway-service

**Spring Cloud Gateway** (variante *server webmvc*, basée sur les servlets) : **point d'entrée unique** de l'application. Le client n'appelle que le port 9000 ; la Gateway choisit le service cible selon le chemin de l'URL et transmet la requête. Elle ne contient aucun code métier.

| | |
|---|---|
| Port | 9000 (seul port à exposer aux clients) |
| Nom logique (Eureka) | `gateway-service` |
| Image Docker | `gateway-service:1.0` |
| Dépend de | config-service, discovery-service |

## Routes (fournies par config-service, `configurations/gateway-service.properties`)

| Chemin entrant | Destination |
|---|---|
| `/api/v1/produits`, `/api/v1/produits/**` | `lb://catalogue-service` |
| `/api/v1/commandes`, `/api/v1/commandes/**` | `lb://commande-service` |
| `/api/v1/paiements`, `/api/v1/paiements/**` | `lb://paiement-service` |

Le préfixe `lb://` (*load balancer*) indique un nom logique : la Gateway demande à Eureka les instances disponibles et répartit les requêtes entre elles. Ajouter une instance d'un service ne demande donc aucune modification de la Gateway.

```properties
spring.cloud.gateway.server.webmvc.routes[0].id=catalogue
spring.cloud.gateway.server.webmvc.routes[0].uri=lb://catalogue-service
spring.cloud.gateway.server.webmvc.routes[0].predicates[0]=Path=/api/v1/produits,/api/v1/produits/**
```

## Dépendances principales

`spring-cloud-starter-gateway-server-webmvc`, `spring-boot-starter-actuator`, `spring-cloud-starter-config`, `spring-cloud-starter-netflix-eureka-client`.

## Configuration locale

```properties
spring.application.name=gateway-service
spring.config.import=configserver:${CONFIG_URL:http://localhost:8888}
```

Variables : `CONFIG_URL`, `EUREKA_URL`.

## Construire et lancer

```bash
./mvnw clean package -pl gateway-service
java -jar gateway-service/target/gateway-service-1.0.jar

docker build -t gateway-service:1.0 gateway-service
```

## Vérification

```bash
for r in produits commandes paiements; do curl -i http://localhost:9000/api/v1/$r; echo; done
```

Remarque : juste après un démarrage, la Gateway peut répondre `500` pendant quelques dizaines de secondes, le temps que les services s'inscrivent dans Eureka et que la Gateway rafraîchisse son cache du registre. Le même `500` apparaît si le service cible est arrêté (pas de *fallback* configuré).
