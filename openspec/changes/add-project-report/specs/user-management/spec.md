## MODIFIED Requirements

### Requirement: Il ruolo Supervisore
NEXUS SHALL avere il ruolo **Supervisore** (`SUPERVISOR`), che si somma agli altri ruoli con le regole di tutti i ruoli
(cambio dall'ADMIN, in NEXUS e in Keycloak insieme, dal login successivo, nell'audit). Il Supervisore MUST NOT vedere le
persone: le API delle segnalazioni, dei beneficiari, delle prese in carico e del diario, delle aziende e dei cataloghi
MUST rispondergli `403` se non ha anche un altro ruolo che le consente. Il Supervisore SHALL usare il suo utente, il
profilo, le notifiche e il registro dei suoi accessi. Nel menu SHALL avere solo «Home» e «Report». Nella pagina «Report»
SHALL scegliere uno dei suoi progetti e scaricarne i numeri (spec `project-reports`); un progetto disattivato SHALL
comparire con l'indicazione «disattivato».

#### Scenario: Solo Supervisore
- **WHEN** un utente con il solo ruolo Supervisore chiede l'elenco delle segnalazioni, la scheda di un beneficiario o
  le aziende
- **THEN** la risposta è `403`, e il menu ha solo «Home» e «Report»

#### Scenario: Il suo profilo
- **WHEN** il Supervisore apre il profilo, le notifiche o i suoi accessi
- **THEN** li vede come ogni altro utente

#### Scenario: Pagina «Report»
- **WHEN** il Supervisore di GOL e POLIS apre «Report»
- **THEN** la pagina gli fa scegliere tra GOL e POLIS, e non ha nessun dato di persone

#### Scenario: Tutor e Supervisore
- **WHEN** un utente Tutor di GOL è anche Supervisore di POLIS
- **THEN** vede le funzioni del Tutor sui ticket di GOL e la pagina «Report» con POLIS, ma non i ticket né i beneficiari
  di POLIS
