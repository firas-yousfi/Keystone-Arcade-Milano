// Il collegamento al database di sviluppo, uguale per tutti gli adattatori.
// Le credenziali sono quelle di db/.env (non va nel repository): le stesse variabili dei comandi di db/.
// Una variabile già impostata nell'ambiente vince su quella del file.
// Per un database che vuole la connessione cifrata (Azure) si imposta DB_SSL=true; DB_SSL=senza-verifica cifra
// ma non controlla il certificato (solo se il controllo normale fallisce). Senza DB_SSL non cambia niente.
import { existsSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
import pg from 'pg';

export const RADICE = resolve(dirname(fileURLToPath(import.meta.url)), '..', '..');

export async function collega() {
  const fileAmbiente = resolve(RADICE, 'db', '.env');
  if (existsSync(fileAmbiente)) process.loadEnvFile(fileAmbiente);

  const mancano = ['DB_NOME', 'DB_AMMINISTRATORE', 'DB_PASSWORD_AMMINISTRATORE'].filter((v) => !process.env[v]);
  if (mancano.length > 0) {
    throw new Error(`Mancano nell'ambiente: ${mancano.join(', ')}. Copia db/.env.example in db/.env (vedi db/LEGGIMI.md).`);
  }

  const ssl = process.env.DB_SSL === 'true' ? true : process.env.DB_SSL === 'senza-verifica' ? { rejectUnauthorized: false } : undefined;
  const client = new pg.Client({
    host: process.env.DB_HOST ?? '127.0.0.1',
    port: Number(process.env.DB_PORTA ?? 5432),
    user: process.env.DB_AMMINISTRATORE,
    password: process.env.DB_PASSWORD_AMMINISTRATORE,
    database: process.env.DB_NOME,
    ssl,
  });
  try {
    await client.connect();
  } catch (errore) {
    throw new Error(`Non riesco a collegarmi al database (${errore.code ?? errore.message}). Il database è acceso? Dalla cartella db/: docker compose up -d --wait`);
  }
  return client;
}
