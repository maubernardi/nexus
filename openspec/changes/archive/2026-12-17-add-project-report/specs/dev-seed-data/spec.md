## MODIFIED Requirements

### Requirement: Tirocini dimostrativi con le valutazioni
I dati dimostrativi SHALL comprendere due tirocini già chiusi con la valutazione dell'azienda, su «Demo Logistica
S.r.l.», di due Tutor diversi, e una segnalazione in tirocinio del Tutor `tutor1`, con il report di restituzione da
compilare. I tre tirocini SHALL avere la scheda con le date, coerente con la fine effettiva, e lo storico degli stati;
quello in corso SHALL essere sospeso il giorno in cui partono i dati dimostrativi. Servono a provare nel collaudo il
report con le faccine, la sezione delle valutazioni e i report del progetto (US-1411).

#### Scenario: Collaudo nuovo
- **WHEN** il collaudo parte dai dati dimostrativi
- **THEN** «Demo Logistica S.r.l.» ha due valutazioni, e `tutor1` ha una segnalazione in tirocinio con il report da
  compilare

#### Scenario: Report del progetto
- **WHEN** il collaudo parte dai dati dimostrativi e si scarica il report di GOL alla data di oggi
- **THEN** i beneficiari attivi sono 6, i tirocini attivi 1, di cui sospesi 1, e le segnalazioni 8
