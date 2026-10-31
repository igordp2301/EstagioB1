from pathlib import Path
from pypdf import PdfReader
from pdf2image import convert_from_path
from PIL import Image,ImageDraw
import re,json,sys

root=Path(__file__).resolve().parent
pdf=root/(sys.argv[1] if len(sys.argv)>1 else 'recursos-v1.2-conferencia.pdf')
qa=root/'qa-v1.2-final';qa.mkdir(exist_ok=True)
reader=PdfReader(pdf)
texts=[p.extract_text() or '' for p in reader.pages]
(qa/'recursos-texto-pdf.txt').write_text('\n\n'.join(f'PÁGINA {i+1}\n{t}' for i,t in enumerate(texts)),encoding='utf-8')
print('Páginas:',len(texts))
if '--verbose' in sys.argv:
 for i,t in enumerate(texts):
  print(i+1,' | '.join(t.splitlines()[4:8]))
doc=json.loads((root/'recursos-final.json').read_text(encoding='utf-8'))
toc=next(x['tableOfContents'] for x in doc['tabs'][0]['body']['content'] if 'tableOfContents' in x)
entries=[]
norm=lambda s:re.sub(r'[\W_]+','',s.casefold())
first=max(i for i,t in enumerate(texts) if norm('Especificação de Caso de Uso: Suc_Gerenciar_Recursos') in norm(t))
for p in toc['content']:
 text=''.join(e.get('textRun',{}).get('content','') for e in p.get('paragraph',{}).get('elements',[]))
 m=re.search(r'\t(\d+)\s*$',text)
 if not m:continue
 label=text[:m.start()]
 # Native decimal lists may include a space after the flow number in the PDF.
 matches=[i+1 for i,t in enumerate(texts) if i>=first and norm(label) in norm(t)]
 e={'label':label,'number':m.group(1),'start':p['startIndex']+m.start()+1,'end':p['startIndex']+m.end(1),'matches':matches}
 if len(matches)==1:e['new']=str(matches[0])
 elif label=='4.1 Validação dos Dados do Recurso' and matches:
  # A primeira ocorrência é uma referência no cadastro; a última é o título conferido visualmente.
  e['new']=str(matches[-1])
 entries.append(e)
(qa/'indice-plano.json').write_text(json.dumps(entries,ensure_ascii=False,indent=2),encoding='utf-8')
print('Índice pendente:',[(e['label'],e['matches']) for e in entries if 'new' not in e])
print('Números divergentes:',[(e['label'],e['number'],e.get('new')) for e in entries if e['number']!=e.get('new')])
poppler=r'C:\Users\a930327\.cache\codex-runtimes\codex-primary-runtime\dependencies\native\poppler\Library\bin'
images=convert_from_path(str(pdf),dpi=110,poppler_path=poppler,output_folder=str(qa),fmt='png',output_file='pagina',paths_only=True,thread_count=2)
for group in range(0,len(images),6):
 sheet=Image.new('RGB',(1800,1780),'#eeeeee');draw=ImageDraw.Draw(sheet)
 for j,path in enumerate(images[group:group+6]):
  im=Image.open(path).convert('RGB');im.thumbnail((588,835))
  x=(j%3)*600;y=(j//3)*890
  draw.text((x+8,y+5),f'Página {group+j+1}',fill='black');sheet.paste(im,(x+6,y+25))
 sheet.save(qa/f'contato-{group//6+1:02d}.png')
print('Imagens geradas:',len(images))
