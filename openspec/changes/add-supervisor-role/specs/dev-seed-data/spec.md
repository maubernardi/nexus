## ADDED Requirements

### Requirement: Supervisore dimostrativo
I dati dimostrativi SHALL avere l'utente finto `supervisore`, con il solo ruolo Supervisore, Supervisore di POLIS, con
lo stesso identificativo nel seed di NEXUS, nel realm di sviluppo (quindi nel collaudo) e tra gli utenti del profilo
mock. Lo script SHALL essere ripetibile senza duplicare l'utente né il progetto.

#### Scenario: Accesso in locale o sul collaudo
- **WHEN** si entra come `supervisore`
- **THEN** la Home ha solo «Report», e la pagina «Report» elenca POLIS
