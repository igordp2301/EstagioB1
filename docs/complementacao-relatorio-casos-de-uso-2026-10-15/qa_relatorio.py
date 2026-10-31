from pathlib import Path
from pypdf import PdfReader
from pdf2image import convert_from_path
from PIL import Image, ImageOps, ImageDraw
import json
base=Path(__file__).parent
pdf=base/'Relatorio de Estagio - Casos de Uso.pdf'
r=PdfReader(pdf)
pages=[p.extract_text() for p in r.pages]
(base/'paginas-texto.json').write_text(json.dumps(pages,ensure_ascii=False,indent=2),encoding='utf-8')
for i,t in enumerate(pages,1):
 print(i,len(t),t.replace('\n',' ')[:120], ' | FIG: ', ' / '.join(x for x in t.splitlines() if 'Figura ' in x))
out=base/'qa-final';out.mkdir(exist_ok=True)
imgs=convert_from_path(pdf,dpi=90,poppler_path=r'C:/Users/a930327/.cache/codex-runtimes/codex-primary-runtime/dependencies/native/poppler/Library/bin')
for i,im in enumerate(imgs,1): im.save(out/f'pagina-{i:02d}.png')
for j in range(0,len(imgs),6):
 sheet=Image.new('RGB',(1500,2150),'#bbbbbb'); draw=ImageDraw.Draw(sheet)
 for k,im in enumerate(imgs[j:j+6]):
  thumb=ImageOps.contain(im,(490,1000));x=(k%3)*500+(500-thumb.width)//2;y=(k//3)*1075+32
  sheet.paste(thumb,(x,y));draw.text(((k%3)*500+15,(k//3)*1075+8),f'Pagina {j+k+1}',fill='black')
 sheet.save(out/f'contato-{j//6+1:02d}.jpg')
print('TOTAL',len(imgs))
