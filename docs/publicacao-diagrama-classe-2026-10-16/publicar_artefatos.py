from pathlib import Path
import json, zipfile, posixpath
from lxml import etree as E
from reportlab.pdfgen import canvas
from PIL import Image
from pdf2image import convert_from_path

base=Path(__file__).resolve().parent
src=base.parent/'revisao-classe-orm-2026-10-16'/'previa-controllers-services'/'Diagrama de Classe - Central de Reservas.png'
out=base/'publicados';out.mkdir(exist_ok=True)
im=Image.open(src);w,h=im.size
pdf=out/'Diagrama de Classe - Central de Reservas.pdf'
pw,ph=1200,1200*h/w
c=canvas.Canvas(str(pdf),pagesize=(pw,ph));c.setTitle('Diagrama de Classe - Central de Reservas');c.drawImage(str(src),0,0,width=pw,height=ph);c.showPage();c.save()
convert_from_path(str(pdf),dpi=90,poppler_path='C:/Users/a930327/.cache/codex-runtimes/codex-primary-runtime/dependencies/native/poppler/Library/bin')[0].save(base/'qa'/'diagrama-pdf.png')

ns={'w':'http://schemas.openxmlformats.org/wordprocessingml/2006/main','a':'http://schemas.openxmlformats.org/drawingml/2006/main','wp':'http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing','r':'http://schemas.openxmlformats.org/officeDocument/2006/relationships'}
with zipfile.ZipFile(base/'fontes'/'Relatorio Final - antes.docx') as z:
    parts={i.filename:z.read(i.filename) for i in z.infolist()}
doc=E.fromstring(parts['word/document.xml']);p=doc.find('w:body',ns).findall('w:p',ns)
assert ''.join(p[157].itertext()).startswith('3.2 Diagramas de classe')
texts=json.loads((base/'paragraphs.json').read_text(encoding='utf-8'))
for idx,txt in zip(range(158,162),texts):
    runs=p[idx].findall('w:r',ns)
    style=runs[0].find('w:rPr',ns) if runs else None
    for child in list(p[idx]):
        if child.tag!='{'+ns['w']+'}pPr':p[idx].remove(child)
    r=E.SubElement(p[idx],'{'+ns['w']+'}r')
    if style is not None:r.append(E.fromstring(E.tostring(style)))
    E.SubElement(r,'{'+ns['w']+'}t').text=txt
assert 'Figura 3' in ''.join(p[162].itertext())
imagep=next(x for x in p[163:] if x.find('.//a:blip',ns) is not None)
blip=imagep.find('.//a:blip',ns);rid=blip.get('{'+ns['r']+'}embed')
rels=E.fromstring(parts['word/_rels/document.xml.rels'])
target=next(x.get('Target') for x in rels if x.get('Id')==rid)
imagepart=posixpath.normpath(posixpath.join('word',target))
assert imagepart.startswith('word/media/')
parts[imagepart]=src.read_bytes()
extent=imagep.find('.//wp:extent',ns);cx=int(extent.get('cx'));cy=round(cx*h/w);extent.set('cy',str(cy))
for ex in imagep.findall('.//a:xfrm/a:ext',ns):ex.set('cy',str(cy))
parts['word/document.xml']=E.tostring(doc,xml_declaration=True,encoding='UTF-8',standalone=True)
dest=out/'Relatório Final - Central de Reservas.docx'
with zipfile.ZipFile(dest,'w',zipfile.ZIP_DEFLATED) as z:
    for name,data in parts.items():z.writestr(name,data)
print(json.dumps({'pdf':str(pdf),'docx':str(dest),'replaced_image':imagepart,'image_size':[w,h],'extent':[cx,cy]},ensure_ascii=False))
