## Why

Storia **US-1404** (Sprint 23), dalla raccolta dello Sprint 20 (PO, 30/11). Avviato il tutoraggio (US-1403), il Tutor
deve tenere traccia degli incontri con il beneficiario: è il cuore del tutoraggio e la sua storia nel tempo.

## What Changes

- **Diario degli incontri** nella sezione «Tutoraggio» della scheda: ogni incontro ha data (solo incontri già fatti,
  in ora italiana), tipologia (quelle attive del progetto, US-1402, e «Pregresso») e note, tutte obbligatorie.
- **Chi scrive**: il Tutor del tutoraggio, finché è aperto. Un incontro si corregge, non si cancella (Q17); nell'audit
  del beneficiario l'aggiunta e la correzione con data e tipologia prima e dopo, delle note solo che sono cambiate.
- **Chi legge**: le note il Tutor del tutoraggio e il Coordinatore del progetto; gli altri Tutor del progetto date e
  tipologie (Q20); Call Center, ADMIN e Tutor di altri progetti niente.
- **«I miei tutoraggi»** (US-1408): data dell'ultimo incontro e numero di incontri.
- **Conservazione** (US-1314): un incontro registrato o corretto conta come attività e toglie il segno «Da
  anonimizzare»; l'anonimizzazione cancella le note degli incontri, data e tipologia restano.
- Una tipologia disattivata dopo resta agli incontri che la usano, ma non si sceglie più.

## Capabilities

### New Capabilities

### Modified Capabilities
- `tutoring`: il diario degli incontri.
- `beneficiary-registry`: conservazione e anonimizzazione con gli incontri.

## Non-goals

- Chiusura del tutoraggio con l'esito (US-1405), storico dei tutoraggi chiusi (US-1406).
- Durata degli incontri (PO, 30/11); cancellazione di un incontro (Q17).

## Impact

- **Database**: migrazione **V65**, tabella `tutoring_meeting` (tutoraggio, data, tipologia, note) con
  `ck_tutoring_meeting_notes` e le chiavi esterne.
- **Backend**: `GET/POST /tutorings/{id}/meetings` e `PUT /tutorings/{id}/meetings/{meetingId}`, solo Tutor; nella
  scheda l'id del tutoraggio aperto a chi ne vede il diario; in `GET /tutorings` ultimo incontro e numero.
- **Frontend**: diario nella sezione «Tutoraggio», finestra per registrare e correggere; due colonne in «I miei
  tutoraggi».
- **Pulizia della demo**: `tutoring_meeting` nello script.
- **Collaudo**: prove T-55 sul PC del PO prima del merge (EN-11).
