// Unisce i file .md di docs/lavoro-svolto/<Mn>/ nel Word per il cliente,
// docs/lavoro-svolto/<Mn>/README-<Mn>.docx, con copertina, indice e numeri di pagina.
// Uso: node scripts/raccolta/raccolta.mjs M1
import { existsSync, readdirSync, readFileSync, writeFileSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { marked } from 'marked';
import {
  AlignmentType, BorderStyle, Document, ExternalHyperlink, Footer, Header, HeadingLevel, ImageRun,
  LevelFormat, LineRuleType, Packer, PageNumber, Paragraph, ShadingType, Table, TableCell,
  TableLayoutType, TableOfContents, TableRow, TabStopType, TextRun, WidthType,
} from 'docx';
import { estimatePageNumbersWith } from 'docx/layout';

const RADICE = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..', '..');
const LOGO = path.join(RADICE, '_fuori-repository', 'LOGO', 'keystone-logo-ritagliato.png');
const AUTORE = 'Firas Yousfi';

// Colori del logo e del mockup: blu notte e verde acqua.
const COLORE = {
  inchiostro: '0B2048', chiave: '00C9AF', chiaveScura: '0D7B85', testo: '1F2933',
  grigio: '56636F', linea: 'D6DCE2', sfondoCodice: 'F3F5F8', sfondoRiga: 'F5F8FA', sfondoInline: 'E8EEF4',
};
const FONT = 'Calibri';
const FONT_CODICE = 'Consolas';
// A4 in twip (1/20 di punto), margini di 2,2 cm.
const PAGINA = { larghezza: 11906, altezza: 16838, margine: 1247 };
const LARGHEZZA_TESTO = PAGINA.larghezza - 2 * PAGINA.margine;
const DIMENSIONE_TITOLO = { 1: 44, 2: 30, 3: 25, 4: 22 }; // mezzi punti
// Immagini, in pixel (96 per pollice). Fuori dalle tabelle un'immagine è larga al massimo 580; dentro una tabella al
// massimo quanto la sua cella. L'altezza massima tiene in pagina una schermata di telefono, alta e stretta.
const LARGHEZZA_IMMAGINE = 580;
const ALTEZZA_IMMAGINE = 620;

const linea = (colore, spessore = 4) => ({ style: BorderStyle.SINGLE, size: spessore, color: colore });
const sfondo = (colore) => ({ type: ShadingType.CLEAR, fill: colore, color: 'auto' });

function esci(messaggio, codice = 1) {
  console.error(messaggio);
  process.exit(codice);
}

// ---------- Lettura dei file ----------

// Controlli interni sul lavoro fra colleghi: stanno con il lavoro svolto, ma non vanno al cliente.
// Dal 2/12/2026 anche il copione della demo e i file di M8 - T13 (slide, speech, istruzioni): sono la preparazione del team; così anche `preparazione-prove-demo.md` e `pulizia-dopo-le-prove.md` (la preparazione delle prove) e, dal 3/12/2026, i file interni della presentazione finale (scaletta, mockup, speech, istruzioni, prova generale); dal 10/12/2026 il lavoro interno sulla pagina pubblica (prove di grafica, rifinitura del frontend, pubblicazione online).
const NON_PER_IL_CLIENTE = new Set(['prove-di-grafica.md', 'rifinitura-frontend.md', 'pagina-pubblica-online.md','controllo-flusso-approvazione-sconti.md', 'controllo-m5-t1-t2.md', 'copione-demo.md', 'presentazione-sal.md', 'speech-sal.md', 'istruzioni-demo.md', 'istruzioni-pc-demo.md', 'piano-b-senza-rete.md', 'preparazione-prove-demo.md', 'pulizia-dopo-le-prove.md', 'scaletta-presentazione-finale.md', 'mockup-finale.md', 'speech-presentazione-finale.md', 'istruzioni-demo-finale.md', 'prova-generale-finale.md']);

function leggiMacrotask(macrotask) {
  const cartella = path.join(RADICE, 'docs', 'lavoro-svolto', macrotask);
  const nomi = existsSync(cartella)
    ? readdirSync(cartella).filter((n) => /\.md$/i.test(n) && !NON_PER_IL_CLIENTE.has(n))
    : [];
  if (nomi.length === 0) {
    esci(`Errore: in docs/lavoro-svolto/${macrotask}/ non c'è nessun file .md, quindi la macrotask non ha ancora risultati.\n` +
      'Non creo un Word vuoto.');
  }
  const riepilogo = `riepilogo-${macrotask}.md`;
  const ordine = new Intl.Collator('it');
  nomi.sort((a, b) => (a === riepilogo ? -1 : b === riepilogo ? 1 : ordine.compare(a, b)));
  return { cartella, nomi };
}

// Le parti che servono al team e non al cliente (indirizzi dei server, password, controlli interni) stanno fra
// <!-- solo team --> e <!-- fine solo team -->: nel repository si leggono, nel Word non entrano. I marcatori su una
// riga loro tolgono le righe intere; dentro una riga (una cella di tabella, una frase) tolgono solo quel pezzo.
// Un marcatore senza il suo compagno, o scritto in un altro modo, ferma tutto: meglio nessun Word che uno sbagliato.
function senzaParteDelTeam(testo, nome) {
  const pulito = testo
    .replace(/^[ \t]*<!-- solo team -->[ \t]*\r?\n[\s\S]*?^[ \t]*<!-- fine solo team -->[ \t]*(?:\r?\n|$)/gm, '')
    .replace(/<!-- solo team -->[\s\S]*?<!-- fine solo team -->/g, '');
  if (/<!--\s*(?:fine\s+)?solo\s+team\s*-->/i.test(pulito)) {
    esci(`Errore: in ${nome} un marcatore «solo team» non è chiuso, non è aperto o è scritto male.\nNon creo il Word.`);
  }
  return pulito;
}

// Il nome della macrotask è il titolo del paragrafo «## M1 — ...» di docs/task/README-STATO.md,
// senza la parte tra parentesi (che è per il team: date dei SAL e simili).
function nomeMacrotask(macrotask) {
  const stato = path.join(RADICE, 'docs', 'task', 'README-STATO.md');
  if (!existsSync(stato)) return macrotask;
  const riga = readFileSync(stato, 'utf8').split(/\r?\n/).find((r) => r.startsWith(`## ${macrotask} —`));
  if (!riga) return macrotask;
  return `${macrotask} — ${riga.slice(`## ${macrotask} —`.length).replace(/\s*\(.*\)\s*$/, '').trim()}`;
}

// Tipo, larghezza e altezza di un PNG o di un JPEG, letti dal file.
function dimensioniImmagine(dati) {
  if (dati.length >= 24 && dati.readUInt32BE(0) === 0x89504e47) {
    return { tipo: 'png', larghezza: dati.readUInt32BE(16), altezza: dati.readUInt32BE(20) };
  }
  if (dati.length > 4 && dati.readUInt16BE(0) === 0xffd8) {
    // Un JPEG è una fila di segmenti: le dimensioni stanno in quello di «inizio del fotogramma» (da C0 a CF, tolti
    // C4, C8 e CC, che sono altro).
    for (let i = 2; i + 9 < dati.length && dati[i] === 0xff;) {
      const segno = dati[i + 1];
      if (segno >= 0xc0 && segno <= 0xcf && ![0xc4, 0xc8, 0xcc].includes(segno)) {
        return { tipo: 'jpg', larghezza: dati.readUInt16BE(i + 7), altezza: dati.readUInt16BE(i + 5) };
      }
      i += segno === 0xff ? 1 : 2 + dati.readUInt16BE(i + 2);
    }
  }
  throw new Error('il file non è un PNG né un JPEG che so leggere');
}

function immagine(file, larghezzaMax) {
  const dati = readFileSync(file);
  const { tipo, larghezza, altezza } = dimensioniImmagine(dati);
  const scala = Math.min(1, larghezzaMax / larghezza, ALTEZZA_IMMAGINE / altezza);
  return new ImageRun({
    type: tipo, data: dati,
    transformation: { width: Math.round(larghezza * scala), height: Math.round(altezza * scala) },
    altText: { title: path.basename(file), description: path.basename(file), name: path.basename(file) },
  });
}

// ---------- Dal Markdown agli elementi del Word ----------

function elementiInline(tokens, stile, contesto) {
  const elementi = [];
  for (const t of tokens ?? []) {
    switch (t.type) {
      case 'strong': elementi.push(...elementiInline(t.tokens, { ...stile, bold: true }, contesto)); break;
      case 'em': elementi.push(...elementiInline(t.tokens, { ...stile, italics: true }, contesto)); break;
      case 'del': elementi.push(...elementiInline(t.tokens, { ...stile, strike: true }, contesto)); break;
      case 'codespan':
        elementi.push(new TextRun({
          text: t.text, font: FONT_CODICE, size: stile.size ? stile.size - 2 : 19, bold: stile.bold,
          color: COLORE.inchiostro, shading: sfondo(COLORE.sfondoInline),
        }));
        break;
      case 'link':
        // Solo gli indirizzi web e le email diventano collegamenti; un percorso di file del repository resta testo.
        if (/^(https?:|mailto:)/i.test(t.href)) {
          const figli = elementiInline(t.tokens, { ...stile, color: COLORE.chiaveScura, underline: {} }, contesto);
          elementi.push(new ExternalHyperlink({ link: t.href, children: figli }));
        } else {
          elementi.push(...elementiInline(t.tokens, stile, contesto));
        }
        break;
      case 'br': elementi.push(new TextRun({ break: 1 })); break;
      case 'image': elementi.push(...immagineInline(t, contesto)); break;
      case 'html':
        if (!/^<br\s*\/?>$/i.test(t.text.trim())) elementi.push(new TextRun({ ...stile, text: t.text }));
        else elementi.push(new TextRun({ break: 1 }));
        break;
      default:
        if (t.tokens?.length) elementi.push(...elementiInline(t.tokens, stile, contesto));
        else elementi.push(new TextRun({ ...stile, text: (t.text ?? t.raw ?? '').replace(/\t/g, '    ') }));
    }
  }
  return elementi.flat();
}

// Le immagini locali in PNG o JPEG entrano nel Word; le altre diventano la loro descrizione, con un avviso.
function immagineInline(t, contesto) {
  const file = path.resolve(contesto.cartella, decodeURI(t.href));
  if (!/^https?:/i.test(t.href) && /\.(png|jpe?g)$/i.test(file) && existsSync(file)) {
    return [immagine(file, contesto.larghezzaImmagine)];
  }
  console.warn(`Avviso: l'immagine «${t.href}» in ${contesto.file} non è un PNG o un JPEG locale: nel Word c'è solo la descrizione.`);
  return [new TextRun({ text: `[immagine: ${t.text || t.href}]`, italics: true, color: COLORE.grigio })];
}

function paragrafo(tokens, contesto, opzioni = {}) {
  return new Paragraph({ children: elementiInline(tokens, {}, contesto), ...opzioni });
}

function titolo(t, contesto) {
  const livello = Math.min(t.depth, 4);
  const paragrafoTitolo = new Paragraph({
    heading: [HeadingLevel.HEADING_1, HeadingLevel.HEADING_2, HeadingLevel.HEADING_3, HeadingLevel.HEADING_4][livello - 1],
    pageBreakBefore: livello === 1 && contesto.primoTitolo,
    children: elementiInline(t.tokens, { size: DIMENSIONE_TITOLO[livello] }, contesto),
  });
  if (livello === 1) contesto.primoTitolo = false;
  return [paragrafoTitolo];
}

function codice(t) {
  const righe = t.text.replace(/\t/g, '    ').split('\n');
  return righe.map((riga, i) => new Paragraph({
    keepLines: true, keepNext: i < righe.length - 1 && righe.length <= 14,
    shading: sfondo(COLORE.sfondoCodice),
    border: { left: { style: BorderStyle.SINGLE, size: 18, color: COLORE.chiave, space: 8 } },
    indent: { left: 170 },
    spacing: { before: i === 0 ? 80 : 0, after: i === righe.length - 1 ? 200 : 0, line: 252 },
    children: [new TextRun({ text: riga, font: FONT_CODICE, size: 18, color: COLORE.inchiostro })],
  }));
}

function citazione(t, contesto) {
  return t.tokens.filter((x) => x.type === 'paragraph' || x.type === 'text').map((x) => new Paragraph({
    border: { left: { style: BorderStyle.SINGLE, size: 18, color: COLORE.chiave, space: 10 } },
    indent: { left: 360 }, spacing: { after: 120 },
    children: elementiInline(x.tokens, { italics: true, color: COLORE.grigio }, contesto),
  }));
}

function elencoDi(t, contesto, livello = 0) {
  const istanza = t.ordered ? ++contesto.elenchiNumerati : undefined;
  const elementi = [];
  t.items.forEach((voce, i) => {
    const ultimaDelPrimoLivello = livello === 0 && i === t.items.length - 1;
    let primo = true;
    for (const blocco of voce.tokens) {
      if (blocco.type === 'list') { elementi.push(...elencoDi(blocco, contesto, Math.min(livello + 1, 3))); continue; }
      const testo = blocco.type === 'text' || blocco.type === 'paragraph';
      const prefisso = primo && voce.task ? [new TextRun({ text: voce.checked ? '☑ ' : '☐ ', color: COLORE.chiaveScura })] : [];
      if (testo && primo) {
        // Una voce con casella (☐ o ☑) non ha anche il punto elenco: ha solo il rientro.
        const segno = voce.task ? { indent: { left: 454 + 397 * livello, hanging: 284 } } : { numbering: { reference: t.ordered ? 'numeri' : 'punti', level: livello, instance: istanza } };
        elementi.push(new Paragraph({
          ...segno,
          spacing: { after: ultimaDelPrimoLivello ? 160 : 60 },
          children: [...prefisso, ...elementiInline(blocco.tokens, {}, contesto)],
        }));
        primo = false;
      } else if (testo) {
        elementi.push(new Paragraph({ indent: { left: 454 + 397 * livello }, spacing: { after: 60 }, children: elementiInline(blocco.tokens, {}, contesto) }));
      } else {
        elementi.push(...blocchi([blocco], contesto));
      }
    }
  });
  return elementi;
}

// Le colonne si dividono la larghezza in proporzione al testo più lungo, con un minimo e un massimo.
function larghezzeColonne(t) {
  const pesi = t.header.map((_, c) => {
    const lunghezze = [t.header[c], ...t.rows.map((r) => r[c])].map((cella) => cella.text.length);
    return Math.min(Math.max(...lunghezze, 6), 48);
  });
  const somma = pesi.reduce((a, b) => a + b, 0);
  const minimo = Math.min(900, Math.floor(LARGHEZZA_TESTO / t.header.length));
  let larghezze = pesi.map((p) => Math.max(minimo, Math.floor((LARGHEZZA_TESTO * p) / somma)));
  // Con tante colonne strette i minimi possono superare la larghezza del testo: l'eccesso lo tolgo alle colonne
  // sopra il minimo, in proporzione, e non solo all'ultima (che sarebbe diventata negativa e il Word non si crea).
  const eccesso = larghezze.reduce((a, b) => a + b, 0) - LARGHEZZA_TESTO;
  const sopra = larghezze.map((l) => l - minimo);
  const margine = sopra.reduce((a, b) => a + b, 0);
  if (eccesso > 0 && margine > 0) larghezze = larghezze.map((l, i) => l - Math.floor((eccesso * sopra[i]) / margine));
  larghezze[larghezze.length - 1] += LARGHEZZA_TESTO - larghezze.reduce((a, b) => a + b, 0);
  return larghezze;
}

function tabella(t, contesto) {
  const larghezze = larghezzeColonne(t);
  const allineamento = (a) => (a === 'center' ? AlignmentType.CENTER : a === 'right' ? AlignmentType.RIGHT : AlignmentType.LEFT);
  const cella = (dati, colonna, intestazione, zebra) => {
    // Un'immagine nella cella è larga al massimo quanto la cella senza i margini (100 twip per lato; 15 twip = 1 px).
    contesto.larghezzaImmagine = Math.min(LARGHEZZA_IMMAGINE, Math.floor((larghezze[colonna] - 200) / 15));
    const figli = elementiInline(dati.tokens, intestazione ? { bold: true, color: 'FFFFFF', size: 19 } : { size: 19 }, contesto);
    contesto.larghezzaImmagine = LARGHEZZA_IMMAGINE;
    return new TableCell({
      width: { size: larghezze[colonna], type: WidthType.DXA },
      shading: intestazione ? sfondo(COLORE.inchiostro) : zebra ? sfondo(COLORE.sfondoRiga) : undefined,
      children: [new Paragraph({
        alignment: allineamento(t.align[colonna]), spacing: { after: 0, line: 250 },
        children: figli,
      })],
    });
  };
  const righe = [
    new TableRow({ tableHeader: true, cantSplit: true, children: t.header.map((c, i) => cella(c, i, true)) }),
    ...t.rows.map((r, n) => new TableRow({ cantSplit: true, children: r.map((c, i) => cella(c, i, false, n % 2 === 1)) })),
  ];
  const bordo = linea(COLORE.linea);
  return [
    new Table({
      width: { size: LARGHEZZA_TESTO, type: WidthType.DXA }, columnWidths: larghezze, layout: TableLayoutType.FIXED,
      margins: { top: 70, bottom: 70, left: 100, right: 100 },
      borders: { top: bordo, bottom: bordo, left: bordo, right: bordo, insideHorizontal: bordo, insideVertical: bordo },
      rows: righe,
    }),
    new Paragraph({ spacing: { before: 0, after: 0, line: 200, lineRule: LineRuleType.EXACT } }),
  ];
}

function blocchi(tokens, contesto) {
  return tokens.flatMap((t) => {
    switch (t.type) {
      case 'heading': return titolo(t, contesto);
      case 'paragraph': case 'text': return [paragrafo(t.tokens, contesto)];
      case 'list': return elencoDi(t, contesto);
      case 'table': contesto.tabelle++; return tabella(t, contesto);
      case 'code': return codice(t);
      case 'blockquote': return citazione(t, contesto);
      case 'hr': return [new Paragraph({ border: { bottom: linea(COLORE.linea, 6) }, spacing: { before: 160, after: 160 } })];
      default: return []; // righe vuote, commenti HTML, definizioni di link
    }
  });
}

// ---------- Copertina, indice, testata e piè di pagina ----------

function copertina(nomeMacro, data, haLogo) {
  const riga = (testo, opzioniRun, opzioniParagrafo = {}) => new Paragraph({ ...opzioniParagrafo, children: [new TextRun({ text: testo, font: FONT, ...opzioniRun })] });
  const logo = haLogo ? [new Paragraph({ children: [immagine(LOGO, 320)] })] : [];
  return [
    ...logo,
    riga('DOCUMENTO DI AVANZAMENTO', { size: 22, bold: true, color: COLORE.chiaveScura, characterSpacing: 40 }, { spacing: { before: 3000, after: 120 } }),
    riga('ARCADE Milano', { size: 84, bold: true, color: COLORE.inchiostro }, { spacing: { after: 120 } }),
    new Paragraph({ border: { bottom: { style: BorderStyle.SINGLE, size: 36, color: COLORE.chiave, space: 1 } }, indent: { right: LARGHEZZA_TESTO - 1700 }, spacing: { after: 360 } }),
    riga(nomeMacro, { size: 52, color: COLORE.inchiostro }, { spacing: { after: 120 } }),
    riga('Raccolta del lavoro svolto', { size: 28, color: COLORE.grigio }),
    riga('Team Keystone', { size: 30, bold: true, color: COLORE.inchiostro }, { spacing: { before: 3200, after: 40 } }),
    riga(`Factory Studios · ${data}`, { size: 22, color: COLORE.grigio }),
  ];
}

function testata(nomeMacro) {
  return new Header({ children: [new Paragraph({
    tabStops: [{ type: TabStopType.RIGHT, position: LARGHEZZA_TESTO }],
    border: { bottom: linea(COLORE.linea) }, spacing: { after: 0 },
    children: [
      new TextRun({ text: `ARCADE Milano · ${nomeMacro}`, size: 17, color: COLORE.grigio }),
      new TextRun({ text: '\tTeam Keystone', size: 17, color: COLORE.grigio }),
    ],
  })] });
}

function piedePagina() {
  return new Footer({ children: [new Paragraph({
    alignment: AlignmentType.RIGHT, border: { top: linea(COLORE.linea) }, spacing: { before: 0, after: 0 },
    children: [new TextRun({ children: ['Pagina ', PageNumber.CURRENT, ' di ', PageNumber.TOTAL_PAGES], size: 17, color: COLORE.grigio })],
  })] });
}

function stileTitolo(id, nome, livello, extra = {}) {
  return {
    id, name: nome, basedOn: 'Normal', next: 'Normal', quickFormat: true,
    run: { font: FONT, size: DIMENSIONE_TITOLO[livello], bold: true, color: livello === 3 ? COLORE.chiaveScura : COLORE.inchiostro },
    paragraph: { keepNext: true, keepLines: true, outlineLevel: livello - 1, ...extra },
  };
}

function livelloElenco(livello, formato, testo) {
  return {
    level: livello, format: formato, text: testo, alignment: AlignmentType.LEFT,
    style: { paragraph: { indent: { left: 454 + 397 * livello, hanging: 284 } }, run: { color: COLORE.chiaveScura } },
  };
}

// ---------- Programma ----------

async function main() {
  const macrotask = process.argv[2]?.toUpperCase();
  if (!/^M[0-9]$/.test(macrotask ?? '')) esci('Uso: node scripts/raccolta/raccolta.mjs M1   (da M0 a M9)', 2);

  const { cartella, nomi } = leggiMacrotask(macrotask);
  const nomeMacro = nomeMacrotask(macrotask);
  const data = new Date().toLocaleDateString('it-IT', { day: 'numeric', month: 'long', year: 'numeric' });
  const haLogo = existsSync(LOGO);
  if (!haLogo) console.log('Nota: il logo non c\'è in _fuori-repository/LOGO/keystone-logo-ritagliato.png: la copertina è senza logo.');

  const contesto = { cartella, file: '', primoTitolo: true, elenchiNumerati: 0, tabelle: 0, larghezzaImmagine: LARGHEZZA_IMMAGINE };
  const capitoli = nomi.flatMap((nome) => {
    contesto.file = nome;
    contesto.primoTitolo = true;
    const sorgente = senzaParteDelTeam(readFileSync(path.join(cartella, nome), 'utf8'), nome);
    const blocchiMarkdown = marked.lexer(sorgente);
    // Se prima del titolo di primo livello c'è solo qualche riga (per esempio «Autore: …»), il titolo passa avanti:
    // la pagina nuova comincia dal titolo e quelle righe non restano in fondo al capitolo precedente.
    const posizioneTitolo = blocchiMarkdown.findIndex((t) => t.type === 'heading' && t.depth === 1);
    if (posizioneTitolo > 0 && blocchiMarkdown.slice(0, posizioneTitolo).every((t) => t.type === 'paragraph' || t.type === 'space')) {
      blocchiMarkdown.unshift(...blocchiMarkdown.splice(posizioneTitolo, 1));
    }
    const elementi = blocchi(blocchiMarkdown, contesto);
    if (contesto.primoTitolo) { // il file non ha un titolo di primo livello: ne uso il nome
      elementi.unshift(...titolo({ depth: 1, tokens: [{ type: 'text', text: path.basename(nome, '.md') }] }, contesto));
    }
    return elementi;
  });

  const proprieta = { page: { size: { width: PAGINA.larghezza, height: PAGINA.altezza }, margin: { top: 1418, right: PAGINA.margine, bottom: PAGINA.margine, left: PAGINA.margine, header: 567, footer: 567 } } };
  const documento = new Document({
    creator: AUTORE, lastModifiedBy: AUTORE, title: `ARCADE Milano · ${nomeMacro}`,
    subject: 'Documento di avanzamento', description: `Raccolta del lavoro svolto della macrotask ${macrotask}`,
    pageNumbers: estimatePageNumbersWith({ guess: true }),
    styles: {
      default: {
        document: { run: { font: FONT, size: 21, color: COLORE.testo, language: { value: 'it-IT' } }, paragraph: { spacing: { line: 276, after: 120 } } },
      },
      paragraphStyles: [
        stileTitolo('Heading1', 'Heading 1', 1, { spacing: { before: 0, after: 240 }, border: { bottom: { style: BorderStyle.SINGLE, size: 12, color: COLORE.chiave, space: 6 } } }),
        stileTitolo('Heading2', 'Heading 2', 2, { spacing: { before: 360, after: 120 } }),
        stileTitolo('Heading3', 'Heading 3', 3, { spacing: { before: 240, after: 80 } }),
        stileTitolo('Heading4', 'Heading 4', 4, { spacing: { before: 200, after: 60 } }),
        { id: 'TOC1', name: 'toc 1', basedOn: 'Normal', next: 'Normal', run: { bold: true, color: COLORE.inchiostro }, paragraph: { spacing: { before: 200, after: 40 } } },
        { id: 'TOC2', name: 'toc 2', basedOn: 'Normal', next: 'Normal', run: { size: 20, color: COLORE.grigio }, paragraph: { spacing: { before: 0, after: 20 }, indent: { left: 284 } } },
        { id: 'TitoloIndice', name: 'Titolo indice', basedOn: 'Normal', next: 'Normal', run: { font: FONT, size: 44, bold: true, color: COLORE.inchiostro }, paragraph: { spacing: { after: 360 }, border: { bottom: { style: BorderStyle.SINGLE, size: 12, color: COLORE.chiave, space: 6 } } } },
      ],
    },
    numbering: {
      config: [
        { reference: 'punti', levels: [0, 1, 2, 3].map((l) => livelloElenco(l, LevelFormat.BULLET, l % 2 === 0 ? '•' : '–')) },
        { reference: 'numeri', levels: [livelloElenco(0, LevelFormat.DECIMAL, '%1.'), livelloElenco(1, LevelFormat.LOWER_LETTER, '%2.'), livelloElenco(2, LevelFormat.LOWER_ROMAN, '%3.'), livelloElenco(3, LevelFormat.DECIMAL, '%4.')] },
      ],
    },
    sections: [
      { properties: proprieta, children: copertina(nomeMacro, data, haLogo) },
      {
        properties: proprieta, headers: { default: testata(nomeMacro) }, footers: { default: piedePagina() },
        children: [
          new Paragraph({ style: 'TitoloIndice', children: [new TextRun('Indice')] }),
          new TableOfContents('Indice', { hyperlink: true, headingStyleRange: '1-2' }),
          ...capitoli,
        ],
      },
    ],
  });

  const uscita = path.join(cartella, `README-${macrotask}.docx`);
  writeFileSync(uscita, await Packer.toBuffer(documento));
  console.log(`Creato ${path.relative(RADICE, uscita)}`);
  console.log(`  file uniti (${nomi.length}): ${nomi.join(', ')}`);
  console.log(`  tabelle: ${contesto.tabelle} · logo in copertina: ${haLogo ? 'sì' : 'no'}`);
}

main().catch((errore) => esci(`Errore: ${errore.message}`));
