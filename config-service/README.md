# config-service

**Spring Cloud Config Server** : fournit la configuration de tous les autres services par HTTP. Au démarrage, chaque service demande ses propriétés à `GET /{nom-du-service}/{profil}` au lieu de les embarquer toutes dans son JAR. Une modification de configuration (port, URL de base, routes) se fait ainsi à un seul endroit.

Le profil **`native`** signifie que les fichiers sont lus dans le *classpath* (les ressources incluses dans le JAR), et non dans un dépôt Git. Ils sont donc embarqués dans l'image Docker.

| | |
|---|---|
| Port | 8888 |
| Image Docker | `config-service:1.0` |
| Dépend de | — (n'est pas inscrit dans Eureka ; les clients l'appellent directement par son adresse) |

## Dépendances principales

- `spring-cloud-config-server`
- `spring-boot-starter-web`, `spring-boot-starter-actuator`

## Configuration propre (`src/main/resources/application.properties`)

```properties
spring.application.name=config-service
server.port=8888
spring.profiles.active=native
spring.cloud.config.server.native.search-locations=classpath:/configurations/
```

## Configurations distribuées (`src/main/resources/configurations/`)

| Fichier | Servi à | Contenu |
|---|---|---|
| `application.properties` | tous les clients | URL Eureka (`${EUREKA_URL:...}`), exposition Actuator `health,info` |
| `catalogue-service.properties` | catalogue-service | port 8081, `catalogue_db`, JPA |
| `commande-service.properties` | commande-service | port 8082, `commande_db`, JPA |
| `paiement-service.properties` | paiement-service | port 8083, `paiement_db`, JPA |
| `gateway-service.properties` | gateway-service | port 9000, trois routes `/api/v1/**` |

Les valeurs de la forme `${VARIABLE:défaut}` sont résolues **côté client** : un même fichier fonctionne en local (valeur par défaut) et en conteneur (variable d'environnement définie par Docker Compose ou Kubernetes).

## Endpoints

| Méthode | Chemin | Description |
|---|---|---|
| GET | `/{application}/{profil}` | Configuration d'un service, ex. `/catalogue-service/default` |
| GET | `/actuator/health` | État de santé |

## Construire et lancer

```bash
./mvnw clean package -pl config-service
java -jar config-service/target/config-service-1.0.jar

docker build -t config-service:1.0 config-service
docker run -d --name config-service -p 8888:8888 config-service:1.0
```

## Vérification

```bash
curl http://localhost:8888/catalogue-service/default
```

La réponse JSON contient deux `propertySources` : `catalogue-service.properties` (port 8081, URL de `catalogue_db`) et `application.properties` (URL Eureka).
