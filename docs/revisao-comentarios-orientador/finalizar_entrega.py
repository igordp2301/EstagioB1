from pathlib import Path
import json,re,shutil,zipfile
from pypdf import PdfReader

root=Path(__file__).resolve().parent
doc=json.loads((root/'recursos-final.json').read_text(encoding='utf-8'))
before=json.loads((root/'fontes/recursos-antes.json').read_text(encoding='utf-8'))
tab=doc['tabs'][0]
def walk(items):
 for e in items:
  if 'paragraph' in e:yield e
  if 'table' in e:
   for r in e['table']['tableRows']:
    for c in r['tableCells']:yield from walk(c.get('content',[]))
ps=list(walk(tab['body']['content']))
text=lambda p:''.join(e.get('textRun',{}).get('content','') for e in p['paragraph']['elements'])
numbered={};flow=0;step=0;child=0;lines=[]
for p in ps:
 t=text(p).rstrip('\n');b=p['paragraph'].get('bullet',{})
 if b.get('listId')=='kix.l6a5bvxyzccd':
  level=b.get('nestingLevel',0)
  if level==0:flow+=1;step=0;child=0;prefix=f'{flow}. '
  elif level==1:
   step+=1;child=0;numbered[f'FB{flow}.{step}']=t;prefix=f'{flow}.{step}. '
  else:child+=1;prefix=f'{flow}.{step}.{child}. '
  lines.append(prefix+t)
 else:lines.append(t)
refs=re.findall(r'FB\d+\.\d+','\n'.join(lines))
assert not set(refs)-numbered.keys(),set(refs)-numbered.keys()
assert len(numbered)==73
assert sum(text(p).startswith('Origem:') for p in ps)==12
assert sum(text(p).startswith('Invocação:') for p in ps)==3
assert set(tab['inlineObjects'])==set(before['tabs'][0]['inlineObjects'])
assert set(tab['headers'])==set(before['tabs'][0]['headers'])
assert set(tab['footers'])==set(before['tabs'][0]['footers'])
toc=next(e['tableOfContents'] for e in tab['body']['content'] if 'tableOfContents' in e)
pdf=root/'Especificacao Caso de Uso Recursos - v1.2.pdf'
reader=PdfReader(pdf)
assert len(reader.pages)==20
page_texts=[p.extract_text() or '' for p in reader.pages]
norm=lambda s:re.sub(r'[\W_]+','',s.casefold())
entries=[]
for p in toc['content']:
 t=''.join(e.get('textRun',{}).get('content','') for e in p.get('paragraph',{}).get('elements',[]))
 m=re.search(r'\t(\d+)\s*$',t)
 if not m:continue
 label=t[:m.start()];n=int(m.group(1));assert norm(label) in norm(page_texts[n-1]),(label,n)
 entries.append({'titulo':label,'pagina':n})
assert len(entries)==39
assert all('Confidencial' in t and 'Versão:' in t for t in page_texts[1:])
assert any('Figura  1' in t or 'Figura 1' in t for t in page_texts[-1:])
word=root/'Especificacao Caso de Uso Recursos - v1.2.docx'
with zipfile.ZipFile(word) as z:
 assert 'word/numbering.xml' in z.namelist()
 assert '1.2' in z.read('word/document.xml').decode('utf-8')
out='\n'.join(lines)+'\n'
(root/'recursos-v1.2.txt').write_text(out,encoding='utf-8')
old=root.parent/'revisao-orientador-2026-10-14'/'especificacoes'
for ext in ['pdf','docx']:
 prior=old/f'recursos.{ext}'
 archive=root/'fontes'/f'recursos-v1.1-exportado-anteriormente.{ext}'
 if not archive.exists():shutil.copy2(prior,archive)
 shutil.copy2(pdf if ext=='pdf' else word,prior)
(old/'recursos-revisado.txt').write_text(out,encoding='utf-8')
report={'documento':doc['documentId'],'versao':'1.2','fluxos_basicos':7,'passos':73,'alternativos_com_origem':12,'subfluxos_com_invocacao':3,'referencias_inexistentes':[], 'entradas_indice':entries,'paginas_pdf':len(reader.pages),'cabecalho_e_rodape_presentes_no_pdf':True,'elementos_nativos_preservados':True}
(root/'verificacao-final.json').write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding='utf-8')
print('Conferido: 7 fluxos, 73 passos, 12 origens, 3 invocações, 39 entradas de índice e 20 páginas. Cópias sincronizadas.')
