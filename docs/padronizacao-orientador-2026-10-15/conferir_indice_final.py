from pathlib import Path
from pdf2image import convert_from_path
from PIL import Image,ImageDraw
root=Path(__file__).resolve().parent
out=root/'qa'/'indices-finais';out.mkdir(exist_ok=True)
poppler=r'C:\Users\a930327\.cache\codex-runtimes\codex-primary-runtime\dependencies\native\poppler\Library\bin'
images=[]
for key,pages in [('usuarios',[3]),('ambientes',[3]),('recursos',[3,4]),('reservas',[3,4])]:
 for page in pages:
  im=convert_from_path(str(root/'exportacoes'/f'{key}.pdf'),dpi=110,poppler_path=poppler,first_page=page,last_page=page)[0]
  target=out/f'{key}-{page}.png';im.save(target);images.append((key,page,target))
sheet=Image.new('RGB',(1800,1690),'#e9e9e9');draw=ImageDraw.Draw(sheet)
for j,(key,page,path) in enumerate(images):
 im=Image.open(path).convert('RGB');im.thumbnail((582,795));x=(j%3)*600;y=(j//3)*845
 sheet.paste(im,(x+9,y+25));draw.text((x+10,y+6),f'{key} página {page}',fill='black')
sheet.save(out/'contato.png')
print('Conferência dos seis painéis de índice gerada.')
