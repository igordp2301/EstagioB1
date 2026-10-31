import fs from 'node:fs/promises';
import { fileURLToPath } from 'node:url';
import { FileBlob, SpreadsheetFile } from '@oai/artifact-tool';
const wb = await SpreadsheetFile.importXlsx(await FileBlob.load(fileURLToPath(new URL('./original.xlsx', import.meta.url))));
console.log((await wb.inspect({kind:'sheet',include:'id,name',maxChars:1500})).ndjson);
console.log((await wb.inspect({kind:'table',range:"'Cronograma de projeto'!B8:T19",include:'values,formulas',tableMaxRows:12,tableMaxCols:19,maxChars:5000})).ndjson);
const p = await wb.render({sheetName:'Cronograma de projeto', range:'B8:T19',scale:1,format:'png'});
await fs.writeFile(new URL('./antes.png',import.meta.url),new Uint8Array(await p.arrayBuffer()));
