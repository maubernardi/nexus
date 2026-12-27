# Sprint 26 — 27 – 29 dicembre 2026

**Stato:** 🎉 concluso il 27/12: 8 punti su 8 (US-1316); pianificato fino al 29/12. In produzione dal 27/12
(`b677792`), con reCAPTCHA acceso; [review](sprint-26-review.md) del 27/12: chiuso con velocity 8.
**Planning:** 27/12. La [review dello Sprint 25](sprint-25-review.md) (§8.5) rimandava lo Sprint 26 a dopo le prime
settimane d'uso vero; il PO ha chiesto più controlli sull'accesso e ha scelto di anticipare US-1316 (PO, 27/12).

## Obiettivo

> La pagina di accesso e «Password dimenticata» riconoscono i programmi automatici con reCAPTCHA, senza un passo in più
> per le persone.

## Impegno (8 punti)

| ID | Storia | Punti | Stato | Change OpenSpec | PR |
|---|---|---|---|---|---|
| US-1316 | reCAPTCHA sull'accesso e su «Password dimenticata» | 8 | 🎉 Done | `add-login-recaptcha` | [#320](https://github.com/maubernardi/nexus/pull/320) |

**Perché 8 punti:** lo sprint resta piccolo per scelta del PO (27/12). Per il resto vale la strada A della review: la
revisione UX/UI (US-1305) aspetta il materiale delle prime settimane d'uso vero.

## Decisioni del planning (27/12)

- **US-1316 anticipata** nello Sprint 26 (PO, 27/12).
- Le scelte della storia, prese dal PO il 26/12:
  - reCAPTCHA invisibile (v3), sulla pagina di accesso e su «Password dimenticata»;
  - si entra lo stesso se il server non riesce a verificare con Google;
  - acceso in produzione con il deploy, con il parere del DPO dopo;
  - soglia iniziale 0,4, con il rifiuto attivo da subito;
  - confermate le proposte del team: un modulo senza il segno di Google è rifiutato, e un rifiuto del captcha non
    conta per il blocco dopo 5 tentativi.
- **Chiavi di Google** create dal PO il 27/12: una per la produzione e due di prova per il collaudo sul PC, con un
  punteggio fisso di 0,9 e di 0,1.

## Come lo faccio

- Una change OpenSpec, una PR verso `main` (A45), il collaudo sul PC del PO prima del merge (EN-11), con le due chiavi
  di prova: con 0,9 l'accesso riesce, con 0,1 è rifiutato.
- Keycloak ha reCAPTCHA solo nella registrazione: il controllo sull'accesso è un'estensione Java nell'immagine
  `nexus-keycloak`, provata nella CI con un Google finto.
- In produzione, dopo il deploy, il PO mette la chiave di produzione nel `.env` del server e lancia lo script che
  aggiorna il realm.
- Valgono A61 (i fatti controllati prima di scriverli), A59 (le date le sceglie chi le registra) e A57 (i testi nuovi
  li vedi nel collaudo).

## Per il PO

- [x] Contenuto dello sprint: US-1316 da sola (27/12).
- [x] Le chiavi di Google: una di produzione e due di prova (27/12).
- [x] Collaudo sul PC prima del merge (27/12).
- [x] Dopo il deploy: la chiave di produzione nel `.env` del server e lo script del realm (27/12, T-75.3).
- [ ] Il parere del DPO della cooperativa e l'informativa aggiornata, dopo l'accensione (PO, 26/12).

## Burndown

| Momento | Punti residui |
|---|---|
| Inizio (27/12) | 8 |
| US-1316 Done: collaudo T-75.1 e T-75.2 sul PC (27/12), fatto dal PO con le chiavi di prova; unita con la #320 (`0405bbe`, nessuna migrazione), con il simbolo di reCAPTCHA al posto del testo (PO, 27/12); in produzione dopo il deploy (T-75.3) | 0 |
| Senza punti: niente `interest-cohort` nella Permissions-Policy (avviso di Chrome trovato dal PO nel collaudo), unita con la #321 (`0fb808d`) | 0 |
| reCAPTCHA in produzione (27/12): deploy di `b677792`, script della CSP e chiavi di produzione nel `.env` messe dal PO, secondo deploy; T-75.3 riuscita per il PO | 0 |
