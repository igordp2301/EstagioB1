from pathlib import Path
import json, math, sys
from PIL import Image,ImageDraw,ImageFont
from reportlab.pdfgen import canvas
from reportlab.lib.utils import ImageReader
from pypdf import PdfReader
from pdf2image import convert_from_path

ROOT=Path(__file__).resolve().parent
QA=ROOT/'qa';QA.mkdir(exist_ok=True)
POPLER=r'C:\Users\a930327\.cache\codex-runtimes\codex-primary-runtime\dependencies\native\poppler\Library\bin'
catalog=json.loads((ROOT/'catalogo.json').read_text(encoding='utf-8'))
scenarios={x['id']:x for x in catalog['cenarios']}
positions={}
for line in (ROOT/'cenarios-posicoes.tsv').read_text(encoding='utf-8').splitlines():
 module,id,y1,y2=line.split('\t');positions[id]=(module,float(y1),float(y2))
pngs={p.stem:p for p in (ROOT/'diagramas').rglob('*.png') if not p.name.endswith('.bak')}
frames=[]
for id in sorted(scenarios):
 module,y1,y2=positions[id]
 img=Image.open(pngs[module]).convert('RGB')
 # The command-line export adds 15 pixels above model coordinates.
 yoffset=15.09375; model_scale=4/3
 first=max(0,round((y1+yoffset)*model_scale)-6);last=min(img.height,round((y2+yoffset)*model_scale)+8)
 header=img.crop((0,0,img.width,200))
 crop=img.crop((0,first,img.width,last))
 full=Image.new('RGB',(img.width,header.height+crop.height+10),'white')
 full.paste(header,(0,0));full.paste(crop,(0,210))
 path=QA/f'{id}.png';full.save(path)
 frames.append((id,path))

pdf=ROOT/'Diagramas de Sequencia - leitura por cenario.pdf'
c=canvas.Canvas(str(pdf))
for id,path in frames:
 image=Image.open(path); scale=.75
 w=image.width*scale+48;h=image.height*scale+100
 c.setPageSize((w,h));c.bookmarkPage(id)
 c.addOutlineEntry(id+' '+scenarios[id]['titulo'],id,0,False)
 c.setFont('Helvetica-Bold',15);c.drawString(24,h-25,id+'  '+scenarios[id]['titulo'])
 c.setFont('Helvetica',10);c.drawString(24,h-43,'UniFil - Central de Reservas | Revisão em 14/10/2026')
 c.drawImage(ImageReader(image),24,25,width=image.width*scale,height=image.height*scale)
 c.showPage()
c.save()
print('PDF de sequências:',len(PdfReader(pdf).pages),'páginas')

pages=[]
for path in ([] if '--only-diagrams' in sys.argv else (ROOT/'especificacoes').glob('*.pdf')):
 reader=PdfReader(path)
 text='\n'.join(p.extract_text() or '' for p in reader.pages)
 (QA/(path.stem+'-texto-pdf.txt')).write_text(text,encoding='utf-8')
 print('Documento',path.stem,len(reader.pages),'páginas')
 if path.stem=='regras': selected=list(range(1,len(reader.pages)+1))
 else:
  needles={'usuarios':['Neste caso de uso','Validação de Dados','INFORMAÇÕES ADICIONAIS','ativo=false'],
           'ambientes':['Validação de Dados','INFORMAÇÕES ADICIONAIS','ativo=false'],
           'reservas':['cancelamento em uma','caixa de diálogo','Concluída está','Revisão 1.1','Pendentes e Aprovadas'],
           'recursos':['perfil Gestor ou Administrador','perfil Gestor nem Administrador']}[path.stem]
  selected=[i+1 for i,p in enumerate(reader.pages) if any(n in ' '.join((p.extract_text() or '').split()) for n in needles)]
 for n in selected:
  target=QA/(path.stem+f'-pag-{n:02d}.png')
  rendered=convert_from_path(str(path),dpi=110,first_page=n,last_page=n,poppler_path=POPLER)
  rendered[0].save(target);pages.append(target)
 print('QA páginas:',selected)

# Contact sheets are navigational; full page/diagram crops remain available for inspection.
for group,files in [('docs',pages),('diagramas',[p for _,p in frames])]:
 for start in range(0,len(files),6):
  thumbs=[]
  for p in files[start:start+6]:
   im=Image.open(p).convert('RGB');im.thumbnail((650,1000))
   thumbs.append((p.name,im))
  sheet=Image.new('RGB',(1950,2070),'#eeeeee');draw=ImageDraw.Draw(sheet)
  for i,(name,im) in enumerate(thumbs):
   x=(i%3)*650;y=(i//3)*1035
   draw.text((x+8,y+6),name,fill='black');sheet.paste(im,(x,y+30))
  sheet.save(QA/f'contato-{group}-{start//6+1:02d}.png')
print('QA gerada em',QA)
