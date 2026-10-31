from pathlib import Path
from pypdf import PdfReader
from pdf2image import convert_from_path
from PIL import Image,ImageDraw
import sys,json
sys.stdout.reconfigure(encoding='utf-8')
B=Path(__file__).resolve().parent
pdf=Path(sys.argv[1]) if len(sys.argv)>1 else next(B.glob('Relato*.pdf'))
out=B/(sys.argv[2] if len(sys.argv)>2 else 'qa-final');out.mkdir(exist_ok=True)
r=PdfReader(pdf);texts=[p.extract_text() or '' for p in r.pages]
(out/'texto.txt').write_text('\n\n'.join(f'PÁGINA {i+1}\n{t}' for i,t in enumerate(texts)),encoding='utf-8')
for i,t in enumerate(texts): print('PAGE',i+1,' '.join(t.split())[:130],'END',' '.join(t.split())[-100:])
pop=r'C:/Users/a930327/.cache/codex-runtimes/codex-primary-runtime/dependencies/native/poppler/Library/bin'
ims=convert_from_path(str(pdf),dpi=110,poppler_path=pop)
for i,im in enumerate(ims):im.save(out/f'page-{i+1}.png')
for start in range(0,len(ims),4):
 sheet=Image.new('RGB',(1500,2200),'#ddd');d=ImageDraw.Draw(sheet)
 for j,im in enumerate(ims[start:start+4]):
  p=im.copy();p.thumbnail((730,1040));x=j%2*750;y=j//2*1100;sheet.paste(p,(x+10,y+35));d.text((x+10,y+10),str(start+j+1),fill='black')
 sheet.save(out/f'contact-{start//4+1}.jpg')
print('TOTAL',len(ims))
