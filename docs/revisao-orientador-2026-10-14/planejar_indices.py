from pathlib import Path
from pypdf import PdfReader
import json,re
r=Path(__file__).resolve().parent
source=json.loads((r/'toc-plan-source.json').read_text(encoding='utf-8'))
def norm(s):return re.sub(r'[\W_]+','',s.casefold())
for key,doc in source.items():
 pages=[norm(p.extract_text() or '') for p in PdfReader(r/'especificacoes'/f'{key}.pdf').pages]
 first_label=norm(doc['entries'][0]['label'])
 first=max(i for i,p in enumerate(pages) if first_label in p)
 for entry in doc['entries']:
  label=norm(entry['label'])
  matches=[i+1 for i,p in enumerate(pages) if i>=first and label in p]
  if len(matches)==1:entry['new']=str(matches[0])
  else:entry['matches']=matches
 print(key,'corpo inicia',first+1,'alterados',sum(e.get('new',e['number'])!=e['number'] for e in doc['entries']),'não resolvidos',[(e['label'],e.get('matches')) for e in doc['entries'] if 'new' not in e])
(r/'toc-plan.json').write_text(json.dumps(source,ensure_ascii=False,indent=2),encoding='utf-8')
