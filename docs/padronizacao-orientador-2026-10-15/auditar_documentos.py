from pathlib import Path
import json,re,sys
from pypdf import PdfReader
sys.stdout.reconfigure(encoding='utf-8')
root=Path(__file__).resolve().parent
norm=lambda x:re.sub(r'[\W_]+','',x.casefold())
report={};plans={}
for key in ['usuarios','ambientes','recursos','reservas','regras']:
 d=json.loads((root/'fontes'/f'{key}-final.json').read_text(encoding='utf-8'));tab=d['tabs'][0]
 ps=[e for e in tab['body']['content'] if 'paragraph' in e]
 text=lambda p:''.join(e.get('textRun',{}).get('content','') for e in p['paragraph']['elements'])
 first=next(p for p in ps if text(p).strip()=='BREVE DESCRIÇÃO')
 listid=first['paragraph']['bullet']['listId'];nums={};heading=[];counts=[0,0,0]
 for p in ps:
  b=p['paragraph'].get('bullet',{})
  if b.get('listId')!=listid:continue
  level=b.get('nestingLevel',0);counts[level]+=1
  for j in range(level+1,3):counts[j]=0
  n='.'.join(str(x) for x in counts[:level+1]);nums[n]=text(p).strip()
  size=14 if level==0 else 12
  assert all(e.get('textRun',{}).get('textStyle',{}).get('fontSize',{}).get('magnitude',size)==size for e in p['paragraph']['elements']),(key,n,'fonte')
  assert p['paragraph']['paragraphStyle']['lineSpacing']==150,(key,n,'espaçamento')
  assert p['paragraph']['paragraphStyle']['alignment']==('START' if level<2 else 'JUSTIFIED'),(key,n,'alinhamento')
  if level<2:heading.append({'label':n+'. '+text(p).strip(),'level':level})
 assert counts[0]==10,(key,counts)
 refs=[m.group() for p in ps if p['startIndex']>=first['startIndex'] for m in re.finditer(r'\b[234]\.\d+\.\d+\b',text(p))]
 missing=sorted(set(refs)-set(nums));assert not missing,(key,missing)
 pdf=PdfReader(root/'exportacoes'/f'{key}.pdf');texts=[p.extract_text() or '' for p in pdf.pages]
 layouts=[p.extract_text(extraction_mode='layout') or '' for p in pdf.pages]
 title=next((text(p).strip() for p in ps if text(p).strip().startswith('Especificação de Caso de Uso:')),None)
 body_start=next((i for i,t in enumerate(texts) if title and norm(title) in norm(t)),0)
 toc=next((e['tableOfContents'] for e in tab['body']['content'] if 'tableOfContents' in e),None)
 entries=[]
 if toc:
  for p in toc['content']:
   if 'paragraph' not in p:continue
   t=text(p);m=re.search(r'\t(\d+)\s*$',t)
   if not m:continue
   label=t[:m.start()].strip();target=norm(label)
   exact=[i+1 for i,lay in enumerate(layouts) if i>=body_start and any(norm(line)==target for line in lay.splitlines())]
   fuzzy=[i+1 for i,t in enumerate(texts) if i>=body_start and target in norm(t)]
   matches=exact or fuzzy
   e={'label':label,'old':m.group(1),'start':p['startIndex']+m.start(1),'end':p['startIndex']+m.end(1),'matches':matches}
   if len(matches)==1:e['new']=str(matches[0])
   elif matches:e['new']=str(matches[-1]);e['needs_review']=True
   entries.append(e)
 outdated=[e for e in entries if e.get('new')!=e['old']]
 assert not outdated,(key,'índice desatualizado',outdated)
 plans[key]={'documentId':d['documentId'],'revisionId':d['revisionId'],'tabId':tab['tabId'],'entries':entries}
 report[key]={'paginas':len(pdf.pages),'fluxos_basicos':sum(n.startswith('2.') and n.count('.')==1 for n in nums),'alternativos':sum(n.startswith('3.') and n.count('.')==1 for n in nums),'referencias_invalidas':missing,'titulos':len(heading),'indice':len(entries),'indice_pendente':[e for e in entries if 'new' not in e or e.get('needs_review')],'numero_lista':listid}
(root/'auditoria.json').write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding='utf-8')
(root/'plano-indices.json').write_text(json.dumps(plans,ensure_ascii=False,indent=2),encoding='utf-8')
print(json.dumps(report,ensure_ascii=False,indent=2))
