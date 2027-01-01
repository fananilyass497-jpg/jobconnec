# JobConnect

Plateforme distribuée de recrutement (Projet 9 - Programmation Distribuée J2EE, 2026).

## Architecture

Cœur Jakarta EE (Payara 6) + microservices (assessment, verification, billing, notification) + Gateway, Keycloak, PostgreSQL, MongoDB, broker JMS, Docker.

## Branches

- `main` : protégée, fusion uniquement par Pull Request.
- `develop` : intégration.
- `feature/F-xx-description` : une branche par fonctionnalité.

## Répartition de l'équipe

| Membre | Bloc | Périmètre |
|---|---|---|
| Partie A | Cœur métier + sécurité + Docker | JPA, EJB, F-01 à F-14, F-33 à F-35, RM-01, RM-02, RM-06, RM-07, S-01 à S-12, Dockerfile et Compose |
| Partie B | Microservices + CI | assessment-service, billing-service (SOAP), Gateway, découverte, CI complète |

## Lancer le cœur (Partie A)

```bash
cp .env.example .env
mvn -pl core -am verify
```

## Comptes de test, URL des services, badges CI

À compléter.
