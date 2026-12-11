## ADDED Requirements

### Requirement: Prese in carico dimostrative
Le segnalazioni dimostrative aperte SHALL avere la loro presa in carico, come quelle reali dopo la migrazione V70
(US-1414): con il Tutor, il progetto e il giorno della segnalazione, con il diario se il progetto ha il tutoraggio
acceso, e collegata alla segnalazione. Lo script SHALL essere ripetibile e toccare solo le segnalazioni aperte ancora
senza presa in carico.

#### Scenario: Avvio locale
- **WHEN** il backend si avvia con i dati dimostrativi
- **THEN** ogni segnalazione dimostrativa aperta è collegata a una presa in carico aperta del suo Tutor nel suo
  progetto, e il Tutor può modificare la scheda di quel beneficiario
