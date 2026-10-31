from pathlib import Path
from zipfile import ZipFile
from lxml import etree as E
from docx import Document
from PIL import Image, ImageDraw
from pdf2image import convert_from_path
import hashlib,json,sys
sys.stdout.reconfigure(encoding='utf-8')
B=Path(__file__).resolve().parent
ns={'w':'http://schemas.openxmlformats.org/wordprocessingml/2006/main','a':'http://schemas.openxmlformats.org/drawingml/2006/main','r':'http://schemas.openxmlformats.org/officeDocument/2006/relationships'}
z=ZipFile(B/'fontes/Modelo.docx')
data={}
for part in ['word/document.xml','word/styles.xml','word/header1.xml','word/header2.xml','word/footnotes.xml']:
 root=E.fromstring(z.read(part))
 if part.endswith('document.xml'):
  data['paragraphs']=[{'i':i,'text':''.join(p.xpath('.//w:t/text()',namespaces=ns)),'pPr':E.tostring(p.find('w:pPr',ns),encoding='unicode') if p.find('w:pPr',ns) is not None else ''} for i,p in enumerate(root.findall('w:body/w:p',ns))]
 elif part.endswith('styles.xml'):
  data['styles']=[E.tostring(s,encoding='unicode') for s in root.findall('w:style',ns) if s.get('{'+ns['w']+'}styleId') in ['Normal','Heading1','Heading2','Title']]
 else: data[part]=E.tostring(root,encoding='unicode')
data['inventory']=[{'part':n,'size':len(z.read(n)),'sha256':hashlib.sha256(z.read(n)).hexdigest()} for n in z.namelist()]
(B/'template-evidence.json').write_text(json.dumps(data,ensure_ascii=False,indent=2),encoding='utf-8')
for p in data['paragraphs']:
 if p['text'].startswith(('1 ','2 ','2.','3 ','REFER')):print('HEADING',p['i'],p['text'])
print('STYLES',data['styles'])
src=Document(B/'fontes/Relatorio-anterior.docx')
imdir=B/'fontes/imagens';imdir.mkdir(exist_ok=True)
for i,p in enumerate(src.paragraphs):
 ids=p._p.xpath('.//a:blip/@r:embed')
 if ids:
  for rid in ids:
   part=src.part.related_parts[rid]; out=imdir/f'{i:03d}-{rid}{Path(part.partname).suffix}';out.write_bytes(part.blob)
  print('IMAGE',i,'BEFORE',[q.text for q in src.paragraphs[max(0,i-2):i]],'FILES',[str(x.name) for x in imdir.glob(f'{i:03d}*')])
files=list(imdir.glob('*'))
sheet=Image.new('RGB',(1500,((len(files)+2)//3)*330),'#ddd');dr=ImageDraw.Draw(sheet)
for i,f in enumerate(files):
 try:
  im=Image.open(f).convert('RGB');im.thumbnail((480,290));x=i%3*500;y=i//3*330;sheet.paste(im,(x,y+25));dr.text((x+5,y+5),f.name,fill='black')
 except Exception as e:print(e)
sheet.save(B/'source-images.jpg')
pop=r'C:/Users/a930327/.cache/codex-runtimes/codex-primary-runtime/dependencies/native/poppler/Library/bin'
out=B/'qa-modelo';out.mkdir(exist_ok=True)
for i,im in enumerate(convert_from_path(str(B/'fontes/Modelo.pdf'),dpi=105,poppler_path=pop)):
 im.save(out/f'page-{i+1}.png')
print('MODEL PAGES',i+1)
