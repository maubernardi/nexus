## ADDED Requirements

### Requirement: Ruoli di Keycloak
I realm di Keycloak di sviluppo e di produzione (da cui nasce quello del collaudo) MUST avere tutti e soli i ruoli di
NEXUS, ciascuno con la sua descrizione, e gli utenti finti MUST usare solo quei ruoli: la CI SHALL verificarlo. Sul
server il realm non si reimporta: lo script una tantum `infra/deploy/keycloak-realm-roles.sh`, lanciato dal PO con
`sudo`, SHALL aggiungere al realm `nexus` i ruoli di NEXUS che mancano, senza toccare quelli che ci sono, gli utenti e i
loro ruoli. Lo script SHALL potersi rilanciare, potersi lanciare prima o dopo il deploy, e stampare solo nomi di ruoli e
conteggi. La CI SHALL provarlo su un server finto con il realm di produzione senza il ruolo Supervisore.

#### Scenario: Realm con un ruolo in meno
- **WHEN** il realm di sviluppo o di produzione non ha il ruolo `SUPERVISOR`, o un utente finto ha un ruolo che NEXUS
  non conosce
- **THEN** la CI fallisce

#### Scenario: Primo lancio sul server
- **WHEN** il PO lancia lo script sul server, dove il realm non ha ancora il ruolo Supervisore
- **THEN** lo script aggiunge `SUPERVISOR` con la descrizione «Supervisore», lascia com'erano gli altri ruoli e gli
  utenti, e da lì l'ADMIN può dare il ruolo da NEXUS

#### Scenario: Secondo lancio
- **WHEN** il PO lancia di nuovo lo script
- **THEN** lo script non cambia nulla e dice che i ruoli ci sono già
