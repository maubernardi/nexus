## MODIFIED Requirements

### Requirement: Funzionalità dei progetti
L'ADMIN SHALL accendere e spegnere per ogni progetto, nella pagina «Cataloghi», due funzionalità: «Segnalazioni» e
«Tutoraggio con diario». Il tutoraggio è il diario degli incontri delle prese in carico: la presa in carico c'è in tutti
i progetti (US-1413). I progetti esistenti e quelli nuovi SHALL partire con le segnalazioni accese e il tutoraggio
spento. Spegnere una funzionalità SHALL impedire di avviarne di nuove: le segnalazioni già aperte SHALL proseguire fino
alla fine e le prese in carico già aperte SHALL tenere il loro diario. Ogni cambio SHALL essere nell'audit del progetto
con prima e dopo. Solo l'ADMIN MAY cambiarle.

#### Scenario: Progetti di oggi
- **WHEN** l'ADMIN apre le funzionalità dei progetti dopo l'aggiornamento
- **THEN** ogni progetto ha le segnalazioni accese e il tutoraggio spento

#### Scenario: Tutoraggio acceso
- **WHEN** l'ADMIN accende il tutoraggio di ALISEO
- **THEN** ALISEO ha segnalazioni e tutoraggio accesi, le nuove prese in carico in ALISEO hanno il diario e l'audit del
  progetto registra il tutoraggio da spento ad acceso

#### Scenario: Nuovo progetto
- **WHEN** l'ADMIN aggiunge un progetto al catalogo
- **THEN** il progetto ha le segnalazioni accese e il tutoraggio spento

#### Scenario: Altri ruoli
- **WHEN** un Tutor o un operatore del Call Center prova a cambiare le funzionalità di un progetto
- **THEN** riceve un rifiuto
