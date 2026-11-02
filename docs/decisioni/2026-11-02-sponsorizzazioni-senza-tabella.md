# Sponsorizzazioni senza tabella e cinque regole di validità (M2 - T2)

Deciso il 2/11/2026 da Firas Yousfi, su due domande di Andrea Asselle scrivendo M2 - T2. Corregge l'elenco delle tabelle commerciali al §4.4 di `docs/decisioni/2026-10-24-decisioni-architettura-e-ruoli.md`, che non si riscrive: dove i due testi dicono cose diverse vale questo.

Stato: `[DECISO]` le tre correzioni. Niente da chiedere al cliente.

## 1. Le regole di validità sono cinque

La task M2 - T2 diceva «le sei regole di validità dell'analisi §9.2». Il §9.2 ne elenca cinque sui contratti: nessuno stand venduto due volte per edizione; imponibile = listino × (1 − sconto); somma delle righe = imponibile di listino; area = m² della planimetria; maggiorazione coerente con la posizione. Anche il «Contesto» di M2 - T2 e il «Fatto quando» di M2 - T9 dicono cinque. Era un errore di conteggio: non c'è una sesta regola.

## 2. Le sponsorizzazioni non hanno una tabella

Verificato sull'xlsx del cliente:

- Non c'è un foglio delle sponsorizzazioni. Sono righe di `Righe_contratto` con `codice_voce` `SP-…`: 32 righe in 29 contratti su 198, con quantità sempre 1, richiamate dal listino con lo stesso codice.
- La disponibilità è nel `Listino_2026` (colonna `disponibilita`): `SP-STAGE` 1, `SP-TORNEO` 3, `SP-COSPLAY` 1, `SP-BADGE` 1, `SP-SOCIAL` 10, `SP-INDIE` 1. Sono le sole voci con un limite di vendita.
- Per edizione i dati non superano mai la disponibilità: nel 2025 ogni pacchetto è al massimo (`SP-SOCIAL` 10), nel 2024 `SP-SOCIAL` è a 8.

**Decisione.** Una tabella `sponsorizzazione` avrebbe solo `id_contratto`, riga, edizione e codice della voce, cioè gli stessi campi di `riga_contratto`: due fonti per lo stesso dato. M2 - T9 non la carica, e M1 - T2, M3 - T9 e M4 - T2 già riconoscono le sponsorizzazioni dal codice `SP-` nelle righe di contratto. Le tabelle commerciali sono quindi **sette**: `espositore`, `stand`, `voce_listino`, `contratto`, `riga_contratto`, `pagamento`, `prelazione`.

**La regola sulla disponibilità**, da scrivere in M2 - T2 come frase che si prova con una query: per ogni edizione e per ogni codice `SP-…`, la somma delle quantità nelle righe dei contratti non annullati non supera la disponibilità della voce di listino. Conta la somma delle quantità, non il numero di righe. «Non annullati» è un'**ASSUNZIONE**: un preventivo non ancora firmato tiene occupato il pacchetto, come già fa il 409 «sponsorizzazione oltre la disponibilità» di M3 - T9.

## 3. La prelazione resta come tabella

Non ha un foglio, ma porta dati che i fogli non hanno: la scadenza e se l'espositore l'ha esercitata. M4 - T5 mostra lo stato «valida, scaduta, esercitata» e M5 - T3 la usa per la campagna di rinnovo. È una tabella nuova, e le colonne che dipendono da C6 (2026 o 2027, la prelazione vale ancora) sono IN ATTESA.

## Task toccate

M2 - T2 (testo della task e riga in `docs/task/README-STATO.md`). M2 - T3 riceve sette tabelle e non cambia.
