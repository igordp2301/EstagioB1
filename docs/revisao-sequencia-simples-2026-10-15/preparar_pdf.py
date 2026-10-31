from pathlib import Path
from PIL import Image, ImageDraw
from reportlab.pdfgen import canvas
from reportlab.lib.utils import ImageReader
from pdf2image import convert_from_path
from pypdf import PdfReader
import json

root=Path(__file__).resolve().parent
images=list((root/'diagramas').rglob('*.png'))
assert len(images)==5,len(images)
ordered=[]
for label in ['Usuários','Ambientes','Recursos','Regras','Reservas']:
 ordered.append(next(p for p in images if label in p.name))
pdf=root/'Diagramas de Sequencia - simples.pdf'
c=canvas.Canvas(str(pdf));c.setTitle('Central de Reservas - Diagramas de sequência simples')
sizes={}
for i,p in enumerate(ordered):
 im=Image.open(p).convert('RGB');w,h=im.size;scale=0.65
 page_w=w*scale+40;page_h=h*scale+72;c.setPageSize((page_w,page_h))
 c.setFont('Helvetica-Bold',14);c.drawString(20,page_h-22,p.stem)
 c.setFont('Helvetica',9);c.drawString(20,page_h-37,'Modelo anterior com validacoes simples | 15/10/2026')
 c.drawImage(ImageReader(im),20,22,width=w*scale,height=h*scale)
 c.setFont('Helvetica',8);c.drawRightString(page_w-20,9,str(i+1));c.showPage()
 sizes[p.stem]={'width':w,'height':h}
c.save();assert len(PdfReader(pdf).pages)==5
(root/'dimensoes-imagens.json').write_text(json.dumps(sizes,ensure_ascii=False,indent=2),encoding='utf-8')
qa=root/'qa';qa.mkdir(exist_ok=True)
poppler=r'C:\Users\a930327\.cache\codex-runtimes\codex-primary-runtime\dependencies\native\poppler\Library\bin'
pages=convert_from_path(str(pdf),dpi=75,poppler_path=poppler)
for i,im in enumerate(pages):im.save(qa/f'pdf-{i+1}.png')
for p in ordered:
 im=Image.open(p)
 # The first change is around model coordinate 330; save a legible inspection crop.
 ratio=im.width/1800
 top=round(270*ratio);bottom=min(im.height,round(700*ratio))
 im.crop((0,top,im.width,bottom)).save(qa/(p.stem+' - validacao.png'))
print(json.dumps(sizes,ensure_ascii=False));print('PDF: 5 páginas, um diagrama completo por página.')
