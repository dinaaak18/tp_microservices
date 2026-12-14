# catalogue-service

Microservice métier de **gestion des produits** (nom, description, prix, stock). Il est appelé par commande-service via OpenFeign pour obtenir le nom et le prix d'un produit.

| | |
|---|---|
| Port | 8081 |
| Nom logique (Eureka) | `catalogue-service` |
| Base de données | PostgreSQL `catalogue_db`, table `produits` |
| Image Docker | `catalogue-service:1.0` |
| Dépend de | config-service, discovery-service, catalogue-db |

## Organisation du code (`com.ecommerce.univ.catalogue`)

| Paquet | Contenu |
|---|---|
| `controller` | `ProduitController` : API REST versionnée `/api/v1/produits` |
| `service` | `ProduitService` : logique métier |
| `domain` | `Produit` : entité JPA |
| `repository` | `ProduitRepository` : Spring Data JPA |
| `dto` | `ProduitRequestDTO`, `ProduitResponseDTO`, `ProduitMapper` (conversion entité ↔ DTO) |
| `exception` | `GlobalExceptionHandler` (`@RestControllerAdvice`), `ResourceNotFoundException` |

## API

| Méthode | Chemin | Corps | Réponse |
|---|---|---|---|
| GET | `/api/v1/produits` | — | `200` liste des produits |
| GET | `/api/v1/produits/{id}` | — | `200` produit, `404` si inconnu |
| POST | `/api/v1/produits` | `ProduitRequestDTO` | `201` produit créé, `400` si invalide |
| PUT | `/api/v1/produits/{id}` | `ProduitRequestDTO` | `200` produit modifié, `404` si inconnu |
| DELETE | `/api/v1/produits/{id}` | — | `204`, `404` si inconnu |

Exemple de corps :

```json
{"nom": "Clavier", "description": "Clavier mecanique", "prix": 50.0, "quantiteStock": 10}
```

**Validation** (Bean Validation, `@Valid`) : `nom` non vide (`@NotBlank`), `prix` obligatoire et > 0 (`@Positive`), `quantiteStock` obligatoire et ≥ 0 (`@PositiveOrZero`).

**Erreurs** : réponses JSON uniformes `{timestamp, status, error, message}` ; pour la validation, `errors` contient un message par champ invalide.

## Dépendances principales

`spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, `spring-boot-starter-actuator`, `spring-cloud-starter-config`, `spring-cloud-starter-netflix-eureka-client`, `postgresql`, `spring-boot-starter-test` (tests).

## Configuration

`application.properties` local : nom du service et import de la configuration distante.

```properties
spring.application.name=catalogue-service
spring.config.import=configserver:${CONFIG_URL:http://localhost:8888}
```

Le reste (port, datasource, JPA, Eureka) est fourni par config-service. Variables : `CONFIG_URL`, `EUREKA_URL`, `DB_URL`, `DB_USER`, `DB_PASSWORD` (voir le README racine).

## Construire, tester, lancer

```bash
./mvnw clean package -pl catalogue-service     # inclut les tests unitaires
java -jar catalogue-service/target/catalogue-service-1.0.jar

docker build -t catalogue-service:1.0 catalogue-service
```

Test unitaire : `ProduitServiceTest` vérifie qu'un produit inconnu lève `ResourceNotFoundException` (→ `404`).

## Vérification

```bash
curl -i http://localhost:8081/api/v1/produits        # en direct
curl -i http://localhost:9000/api/v1/produits        # via la Gateway
curl -i http://localhost:9000/api/v1/produits/999    # 404 "Produit introuvable: 999"
```
