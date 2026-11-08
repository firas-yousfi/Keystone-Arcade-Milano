// Avvia l'API finta: Prism in modalità dinamica sulla specifica del contratto.
//
// Uso:  node avvia.mjs      (o  npm start)
//
// Variabili d'ambiente (tutte facoltative):
//   PORT        porta su cui ascoltare. Azure la imposta da solo. Se manca: 4010.
//   HOST        indirizzo su cui ascoltare. Se manca: 0.0.0.0 quando c'è PORT (sul servizio e in Docker
//               deve ascoltare su tutte le interfacce), altrimenti 127.0.0.1 (sul tuo computer, solo tu).
//   SPECIFICA   percorso di un'altra specifica da servire. Serve solo per le prove (prova.mjs) e non
//               cambia mai il file in api/specifica/.
import { spawn } from 'node:child_process';
import { existsSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const qui = path.dirname(fileURLToPath(import.meta.url));

// Nel repository la specifica sta in api/specifica/. Nel pacchetto per Azure (pacchetto.sh) ne
// viaggia una copia in specifica/ accanto a questo file, perché lì api/specifica/ non c'è.
const candidate = [
  process.env.SPECIFICA,
  path.join(qui, 'specifica', 'arcade-openapi-2.0.json'),
  path.join(qui, '..', 'specifica', 'arcade-openapi-2.0.json'),
].filter(Boolean);
const specifica = candidate.find((percorso) => existsSync(percorso));
if (!specifica) {
  console.error(`Non trovo la specifica. Ho cercato in:\n  ${candidate.join('\n  ')}`);
  process.exit(1);
}

const porta = process.env.PORT ?? '4010';
const indirizzo = process.env.HOST ?? (process.env.PORT ? '0.0.0.0' : '127.0.0.1');

// Prism è installato in questa cartella (node_modules/), mai sul computer: si lancia con lo stesso
// Node che sta eseguendo questo script, senza passare dalla shell (che su Windows e su Linux è diversa).
const prism = path.join(qui, 'node_modules', '@stoplight', 'prism-cli', 'dist', 'index.js');
if (!existsSync(prism)) {
  console.error('Prism non è installato: lancia "npm install" in api/finta/.');
  process.exit(1);
}

console.log(`API finta: ${specifica}`);
console.log(`Ascolto su http://${indirizzo}:${porta}`);

// -d: risposte dinamiche, generate dagli schemi della specifica a ogni chiamata.
const figlio = spawn(process.execPath, [prism, 'mock', '-d', '-h', indirizzo, '-p', porta, specifica], {
  stdio: 'inherit',
});

// Quando il servizio chiede di fermarsi (SIGTERM, Ctrl+C) lo si dice anche a Prism.
for (const segnale of ['SIGTERM', 'SIGINT']) {
  process.on(segnale, () => figlio.kill(segnale));
}
figlio.on('exit', (codice, segnale) => process.exit(codice ?? (segnale ? 1 : 0)));
