# commande-service

Microservice métier de **gestion des commandes**. À la création d'une commande, il interroge catalogue-service via **OpenFeign** pour chaque ligne afin d'obtenir le nom et le prix unitaire du produit, puis calcule le montant total. Il n'accède jamais à la base du catalogue : seule l'API REST sert d'interface entre les deux services.

| | |
|---|---|
| Port | 8082 |
| Nom logique (Eureka) | `commande-service` |
| Base de données | PostgreSQL `commande_db`, tables `commandes` et `lignes_commande` |
| Image Docker | `commande-service:1.0` |
| Dépend de | config-service, discovery-service, commande-db ; appelle catalogue-service |

## Organisation du code (`com.ecommerce.univ.commande`)

| Paquet | Contenu |
|---|---|
| `controller` | `CommandeController` : `/api/v1/commandes` |
| `service` | `CommandeService` : création, calcul du total, changement de statut |
| `domain` | `Commande`, `LigneCommande` (entités JPA, relation 1–N) |
| `repository` | `CommandeRepository` |
| `dto` | DTO de requête/réponse, `ProduitDTO` (copie locale du contrat du catalogue), `CommandeMapper` |
| `client` | `CatalogueClient` : interface `@FeignClient(name = "catalogue-service")` |
| `exception` | `GlobalExceptionHandlerCommande` (gère aussi `FeignException`), `ResourceNotFoundException` |

## API

| Méthode | Chemin | Corps / paramètres | Réponse |
|---|---|---|---|
| GET | `/api/v1/commandes` | — | `200` liste |
| GET | `/api/v1/commandes/{id}` | — | `200`, `404` si inconnue |
| POST | `/api/v1/commandes` | `CommandeRequestDTO` | `201` commande créée (statut `EN_ATTENTE`) |
| PATCH | `/api/v1/commandes/{id}/statut?statut=CONFIRMEE` | `statut` ∈ `EN_ATTENTE`, `CONFIRMEE`, `EXPEDIEE`, `LIVREE`, `ANNULEE` | `200` |
| DELETE | `/api/v1/commandes/{id}` | — | `204`, `404` si inconnue |

Exemple de corps :

```json
{"lignes": [{"produitId": 1, "quantite": 2}]}
```

**Validation** : `lignes` non vide (`@NotEmpty`) et chaque ligne validée (`@Valid`) ; `produitId` obligatoire ; `quantite` obligatoire et > 0.

## Communication interservices

```java
@FeignClient(name = "catalogue-service")
public interface CatalogueClient {
    @GetMapping("/api/v1/produits/{id}")
    ProduitDTO getProduitById(@PathVariable("id") Long id);
}
```

`catalogue-service` est un **nom logique** : Feign le résout via Eureka et Spring Cloud LoadBalancer en l'adresse d'une instance disponible. Si le catalogue est indisponible, le `GlobalExceptionHandlerCommande` renvoie `503 Service Communication Error` au lieu d'une erreur brute.

## Dépendances principales

Celles de catalogue-service + `spring-cloud-starter-openfeign`. La classe principale porte `@EnableFeignClients`.

## Construire, tester, lancer

```bash
./mvnw clean package -pl commande-service
java -jar commande-service/target/commande-service-1.0.jar

docker build -t commande-service:1.0 commande-service
```

Test unitaire : `CommandeServiceTest` simule (*mock*) `CatalogueClient` avec un prix de 50.0 et vérifie qu'une commande de 3 unités vaut 150.0.

## Vérification

```bash
curl -i -X POST http://localhost:9000/api/v1/commandes -H "Content-Type: application/json" \
  -d '{"lignes":[{"produitId":1,"quantite":2}]}'
```
