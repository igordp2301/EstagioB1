import fs from 'node:fs/promises';
import { fileURLToPath } from 'node:url';
import { FileBlob, SpreadsheetFile } from '@oai/artifact-tool';
const here = fileURLToPath(new URL('.',import.meta.url));
const wb = await SpreadsheetFile.importXlsx(await FileBlob.load(here+'original.xlsx'));
const sh = wb.worksheets.getItem('Cronograma de projeto');
const col = n => {let s='';while(n){n--;s=String.fromCharCode(65+n%26)+s;n=Math.floor(n/26);}return s;};
const tasks = [
 [11,'- Pedidos do investidor e espec. suplementar\n25 e 26/02/2026',['2026-02-25','2026-02-26'],'Históricos de revisão dos dois documentos.'],
 [12,'- Documento de Visão\n05/03/2026',['2026-03-05'],'Histórico de revisão do Documento de Visão.'],
 [13,'- Glossário inicial\n27/03/2026',['2026-03-27'],'Histórico de revisão do Glossário, versão 1.0.'],
 [14,'- Protótipos e workflow no plano\n11/04/2026',['2026-04-11'],'Conteúdo do Plano de Estágio entregue em 11/04; data do registro, não da criação de cada desenho.'],
 [15,'- Plano de Estágio entregue\n11/04/2026',['2026-04-11'],'Metadados da versão DOCX do Plano de Estágio, 11/04/2026.'],
 [16,'- Casos de uso: usuários e ambientes\n08/05/2026',['2026-05-08'],'Históricos de revisão das especificações, versão 1.0.'],
 [17,'- Modelagem e revisão do plano/glossário\n01/06/2026',['2026-06-01'],'Plano versão 2.0 de 01/06 e revisão 2.0 do Glossário.'],
 [18,'- API, autenticação e banco de dados\n02/06/2026',['2026-06-02'],'Git 7725236: registro inicial das implementações.'],
 [19,'- CRUD de usuários e ambientes\n02/06/2026',['2026-06-02'],'Git 7725236.'],
 [20,'- Interface conforme protótipos\n08/06/2026',['2026-06-08'],'Git 05a22e3.'],
 [21,'- Dashboard e ajustes para pré-banca\n08/07/2026',['2026-07-08'],'Git 6277f8b; marco de ajustes, não data da apresentação.'],
 [22,'- Reservas, notificações e tela de recursos\n05/10/2026',['2026-10-05'],'Git 1865a5a.'],
 [23,'- Gerenciamento de regras\n07/10/2026',['2026-10-07'],'Git 8f43af3.'],
 [24,'- Especificação de reservas\n06/08/2026',['2026-08-06'],'Histórico da especificação de reservas, versão 1.0.'],
 [25,'- Especificação de recursos\n02/09/2026',['2026-09-02'],'Histórico da especificação de recursos, versão 1.0.'],
 [26,'- Revisão dos cinco casos de uso\n14 a 15/10/2026',['2026-10-14','2026-10-15'],'Históricos de revisão e registros de correções dos documentos.'],
 [27,'- Revisão dos diagramas e validações\n14 a 16/10/2026',['2026-10-14','2026-10-16'],'Registros locais das revisões de sequência e classe/ORM.'],
 [28,'- Relatório de estágio revisado\n15 a 16/10/2026',['2026-10-15','2026-10-16'],'Criação e atualização da versão revisada no Drive.'],
 [29,'- Relato de estágio\n19 a 20/10/2026',['2026-10-19','2026-10-20'],'Geração local em 19/10 e atualização do relato no Drive em 20/10.'],
 [30,'- Entrega e apresentação final\nData a confirmar',[],'Nenhuma data confirmada nas fontes consultadas.']
];
const oldBars=['J11:L11','L12:M12','M13:N13','N14:P14','O15:Q15','Q16:R16','R17:S17','R18:S18','S19:T19','AL11:AL30'];
for(const a of oldBars)sh.getRange(a).unmerge();
sh.getRange('I11:BK30').clear({applyTo:'contents'});
sh.getRange('I11:BK30').format.fill='#FFFFFF';
// Restore the old finish column to its neighboring grid style.
for(let r=11;r<=30;r++)sh.getRange('AL'+r).copyFrom(sh.getRange('AK'+r),'all');
sh.getRange('B2').values=[['CRONOGRAMA\nDO PROJETO']];
sh.getRange('J2').values=[['Marcos documentais e implementações registrados em 2026. Atualizado até 20/10. Entrega final: data a confirmar.']];
sh.getRange('E4').values=[['UniFil – Central de Reservas']];
sh.getRange('K5').values=[[new Date('2026-10-20T12:00:00Z')]];
sh.getRange('K5').setNumberFormat('dd/mm/yyyy');
sh.getRange('D10').values=[['FAIXAS SEMANAIS:']];
sh.getRange('G10').values=[['Dia inicial de cada faixa\nsemanal do mês →']];
sh.getRange('I8').values=[['T1']];
const months=['FEV','MAR','ABR','MAI','JUN','JUL','AGO','SET','OUT','NOV','DEZ'];
for(let m=2;m<=12;m++){
 const c=9+(m-2)*5;
 sh.getRange(col(c)+'9').values=[[months[m-2]]];
 for(let w=0;w<5;w++){
  const d=1+w*7;
  const cell=sh.getRange(col(c+w)+'10');
  cell.values=[[d<=new Date(2026,m,0).getDate()?new Date(Date.UTC(2026,m-1,d,12)):null]];
  cell.setNumberFormat('d');
 }
}
const colors=['#0B5394','#45818E','#B85B22','#38761D','#351C75'];
const patch={values:{},rowHeights:{},bars:{},removeMerges:oldBars,tasks};
for(const [r,label,dates] of tasks){
 sh.getRange('G'+r).values=[[label]];
 sh.getRange('G'+r+':H'+r).format.wrapText=true;
 sh.getRange('A'+r+':BK'+r).format.rowHeight=r===14||r===22?60:50;
 const phase=r<=13?0:r<=19?1:r<=23?2:r<=27?3:4;
 const cc=[...new Set(dates.map(d=>{const [y,m,day]=d.split('-').map(Number);return 9+(m-2)*5+Math.floor((day-1)/7);} ))];
 for(const c of cc)sh.getRange(col(c)+r).format.fill=colors[phase];
 patch.rowHeights[r]=r===14||r===22?60:50;
 patch.bars[r]=cc.map(col);
}
wb.recalculate();
console.log((await wb.inspect({kind:'table',range:"'Cronograma de projeto'!D11:H30",include:'values,formulas',tableMaxRows:20,tableMaxCols:5,maxChars:6500})).ndjson);
console.log((await wb.inspect({kind:'match',searchTerm:'#REF!|#DIV/0!|#VALUE!|#NAME\\?|#N/A|#NUM!',options:{useRegex:true,maxResults:20},maxChars:1000})).ndjson);
await (await SpreadsheetFile.exportXlsx(wb)).save(here+'artifact-edited.xlsx');
await fs.writeFile(here+'changes.json',JSON.stringify(patch,null,2));
console.log('EXPORTED');
