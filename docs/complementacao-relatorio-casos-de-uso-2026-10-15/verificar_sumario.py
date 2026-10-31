import json,re
from pathlib import Path
from pypdf import PdfReader
b=Path(__file__).parent
d=json.loads((b/'concluido.json').read_text(encoding='utf-8'))
pages=[re.sub(r'\s+',' ',p.extract_text()).strip() for p in PdfReader(b/'Relatorio de Estagio - Casos de Uso.pdf').pages]
toc=next(x['tableOfContents']['content'] for x in d['tabs'][0]['body']['content'] if 'tableOfContents' in x)
checks=[]
for p in toc:
 t=''.join(e.get('textRun',{}).get('content','') for e in p['paragraph']['elements']).strip()
 title,num=t.rsplit('\t',1);n=int(num);norm=re.sub(r'\s+',' ',title)
 checks.append({'heading':title,'page':n,'match':norm in pages[n-1]})
assert all(x['match'] for x in checks),[x for x in checks if not x['match']]
assert len(pages)==50
(b/'verificacao-sumario.json').write_text(json.dumps(checks,ensure_ascii=False,indent=2),encoding='utf-8')
print('37 entradas do sumario verificadas nas paginas corretas; PDF final com 50 paginas.')
