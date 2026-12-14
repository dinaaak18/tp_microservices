# paiement-service

Microservice métier de **gestion des paiements**. À la création d'un paiement, il interroge commande-service via **OpenFeign** pour récupérer le montant total de la commande : le client n'envoie jamais le montant lui-même. Le paiement est enregistré avec le statut `ACCEPTE`.

| | |
|---|---|
| Port | 8083 |
| Nom logique (Eureka) | `paiement-service` |
| Base de données | PostgreSQL `paiement_db`, table `paiements` |
| Image Docker | `paiement-service:1.0` |
| Dépend de | config-service, discovery-service, paiement-db ; appelle commande-service |

## Organisation du code (`com.ecommerce.univ.paiement`)

| Paquet | Contenu |
|---|---|
| `controller` | `PaiementController` : `/api/v1/paiements` |
| `service` | `PaiementService` |
| `domain` | `Paiement` (entité JPA, énumérations `ModePaiement` et `StatutPaiement`) |
| `repository` | `PaiementRepository` |
| `dto` | DTO de requête/réponse, `CommandeDTO` (copie locale du contrat de commande), `PaiementMapper` |
| `client` | `CommandeClient` : `@FeignClient(name = "commande-service")` |
| `exception` | `GlobalExceptionHandlerPaiment` (gère aussi `FeignException`), `ResourceNotFoundException` |

## API

| Méthode | Chemin | Corps | Réponse |
|---|---|---|---|
| GET | `/api/v1/paiements` | — | `200` liste |
| GET | `/api/v1/paiements/{id}` | — | `200`, `404` si inconnu |
| GET | `/api/v1/paiements/commande/{commandeId}` | — | `200` paiements d'une commande |
| POST | `/api/v1/paiements` | `PaiementRequestDTO` | `201` paiement créé |
| DELETE | `/api/v1/paiements/{id}` | — | `204`, `404` si inconnu |

Exemple de corps :

```json
{"commandeId": 1, "modePaiement": "CARTE_BANCAIRE"}
```

**Validation** : `commandeId` obligatoire ; `modePaiement` non vide et parmi `CARTE_BANCAIRE`, `VIREMENT`, `PAYPAL`, `ESPECES`.

## Communication interservices

`CommandeClient` appelle `GET /api/v1/commandes/{id}` sur le nom logique `commande-service`, résolu par Eureka. Chaîne complète d'un paiement : paiement → commande (montant), la commande ayant elle-même obtenu ses prix auprès du catalogue lors de sa création.

## Dépendances principales

Identiques à commande-service (dont `spring-cloud-starter-openfeign`). La classe principale porte `@EnableFeignClients`.

## Construire, tester, lancer

```bash
./mvnw clean package -pl paiement-service
java -jar paiement-service/target/paiement-service-1.0.jar

docker build -t paiement-service:1.0 paiement-service
```

Test unitaire : `PaiementServiceTest` simule `CommandeClient` (commande de 100.0) et vérifie que le paiement créé vaut 100.0.

## Vérification

```bash
curl -i -X POST http://localhost:9000/api/v1/paiements -H "Content-Type: application/json" \
  -d '{"commandeId":1,"modePaiement":"CARTE_BANCAIRE"}'
```
