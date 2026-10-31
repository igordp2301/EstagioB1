from pathlib import Path
import sys,re,json,uuid
from pypdf import PdfReader
from pdf2image import convert_from_path
from PIL import Image,ImageDraw
sys.stdout.reconfigure(encoding='utf-8')
root=Path(__file__).resolve().parent
pdf=Path(sys.argv[1]); key=sys.argv[2]
qa=root/'qa-entrega-final'/key;qa.mkdir(parents=True,exist_ok=True)
reader=PdfReader(pdf);texts=[p.extract_text() or '' for p in reader.pages]
(qa/'texto.txt').write_text('\n\n'.join(f'PÁGINA {i+1}\n{t}' for i,t in enumerate(texts)),encoding='utf-8')
print(json.dumps({'key':key,'pages':len(texts)},ensure_ascii=False),flush=True)
poppler=r'C:\Users\a930327\.cache\codex-runtimes\codex-primary-runtime\dependencies\native\poppler\Library\bin'
paths=convert_from_path(str(pdf),dpi=100,poppler_path=poppler,output_folder=str(qa),fmt='png',output_file='pagina-'+uuid.uuid4().hex,paths_only=True,thread_count=2)
assert len(paths)==len(texts),(key,len(paths),len(texts))
for start in range(0,len(paths),6):
 sheet=Image.new('RGB',(1800,1690),'#e9e9e9');draw=ImageDraw.Draw(sheet)
 for j,path in enumerate(paths[start:start+6]):
  im=Image.open(path).convert('RGB');im.thumbnail((582,795));x=(j%3)*600;y=(j//3)*845
  sheet.paste(im,(x+9,y+25));draw.text((x+10,y+6),f'Página {start+j+1}',fill='black')
 sheet.save(qa/f'contato-{start//6+1:02d}.png')
