from pathlib import Path
from pypdf import PdfReader
from pdf2image import convert_from_path
from PIL import Image,ImageDraw
base=Path(__file__).resolve().parent/'qa'
pop='C:/Users/a930327/.cache/codex-runtimes/codex-primary-runtime/dependencies/native/poppler/Library/bin'
for name in ['report','draft','slides']:
 p=base/(name+'-depois.pdf');r=PdfReader(p)
 hits=[]
 for i,page in enumerate(r.pages):
  t=' '.join((page.extract_text() or '').split())
  if ('Figura 3' in t or 'cinco controllers' in t) and i>6:hits.append(i+1)
 print(name,len(r.pages),'class_pages',hits)
 target=[6] if name=='slides' else hits
 for n in target:
  convert_from_path(str(p),dpi=110,first_page=n,last_page=n,poppler_path=pop)[0].save(base/f'{name}-page-{n}.png')
 if name=='slides':
  imgs=convert_from_path(str(p),dpi=35,poppler_path=pop)
  sheet=Image.new('RGB',(4*460,4*280),'#dddddd');draw=ImageDraw.Draw(sheet)
  for j,im in enumerate(imgs):
   im.thumbnail((450,253));x=(j%4)*460;y=(j//4)*280;sheet.paste(im,(x,y));draw.text((x+5,y+254),str(j+1),fill='black')
  sheet.save(base/'slides-contato.png')
