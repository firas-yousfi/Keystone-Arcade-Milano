// Dati d'esempio delle prove di grafica (M9 - T23), in un file .js perché le pagine si aprano con un doppio clic:
// il browser non legge un .json da un file aperto così. La forma di ogni «corpo» è quella di GET /api/affollamento.
window.ESEMPIO_AFFOLLAMENTO = {
  "_nota": "Dati d'esempio inventati per le prove di grafica della pagina pubblica (M9 - T23). Ogni scenario è una risposta di GET /api/affollamento (M9 - T22): «stato» è il codice HTTP, «corpo» è il JSON. «nessun_dato» è il 404 di un giorno senza dati, con il corpo d'errore dell'API. Il valore «non_disponibile» del livello (padiglione senza capienza, decisione del 7/12) è una proposta: il nome vero lo fissa M9 - T22.",
  "scenari": {
    "reale": {
      "titolo": "Oggi, dati reali",
      "stato": 200,
      "corpo": {
        "giorno": "2026-12-18",
        "ora_dati": "2026-12-18T14:30:00+01:00",
        "origine": "reale",
        "per_padiglione": [
          {
            "padiglione": "P1",
            "nome": "Console & PC",
            "livello": "soglia_superata"
          },
          {
            "padiglione": "P2",
            "nome": "Esports & Community",
            "livello": "affollato"
          },
          {
            "padiglione": "P3",
            "nome": "Indie, Retro & Cosplay",
            "livello": "regolare"
          }
        ]
      }
    },
    "senza_capienza": {
      "titolo": "Un padiglione senza capienza",
      "stato": 200,
      "corpo": {
        "giorno": "2026-12-18",
        "ora_dati": "2026-12-18T11:05:00+01:00",
        "origine": "reale",
        "per_padiglione": [
          {
            "padiglione": "P1",
            "nome": "Console & PC",
            "livello": "affollato"
          },
          {
            "padiglione": "P2",
            "nome": "Esports & Community",
            "livello": "regolare"
          },
          {
            "padiglione": "P3",
            "nome": "Indie, Retro & Cosplay",
            "livello": "non_disponibile"
          }
        ]
      }
    },
    "simulatore": {
      "titolo": "Anteprima con il simulatore (solo staff)",
      "stato": 200,
      "corpo": {
        "giorno": "2025-12-20",
        "ora_dati": "2025-12-20T13:30:00+01:00",
        "origine": "simulatore",
        "per_padiglione": [
          {
            "padiglione": "P1",
            "nome": "Console & PC",
            "livello": "affollato"
          },
          {
            "padiglione": "P2",
            "nome": "Esports & Community",
            "livello": "soglia_superata"
          },
          {
            "padiglione": "P3",
            "nome": "Indie, Retro & Cosplay",
            "livello": "regolare"
          }
        ]
      }
    },
    "nessun_dato": {
      "titolo": "Oggi nessun dato (404)",
      "stato": 404,
      "corpo": {
        "errore": "Nessun dato per il giorno richiesto."
      }
    }
  }
};
