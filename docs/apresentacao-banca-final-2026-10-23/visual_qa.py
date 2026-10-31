from pathlib import Path
from PIL import Image, ImageDraw
import json
B=Path(__file__).resolve().parent
fs=sorted((B/'final').glob('slide-*.png'))
raw=json.loads((B/'raw-output.json').read_text(encoding='utf-8'))['structuredContent']
assert len(fs)==len(raw['slides'])==29,(len(fs),len(raw['slides']))
for start in range(0,len(fs),6):
 group=fs[start:start+6]
 contact=Image.new('RGB',(1460,1710),'#ddd');draw=ImageDraw.Draw(contact)
 for j,p in enumerate(group):
  im=Image.open(p).convert('RGB');im.thumbnail((720,540));x=(j%2)*730;y=(j//2)*570+25
  contact.paste(im,(x,y));draw.text((x+12,y-18),str(start+j+1),fill='black')
 contact.save(B/'final'/f'contact-{start//6+1}.jpg',quality=92)
mapping=[{'number':i+1,'slideId':s['objectId'],'png':str(fs[i])} for i,s in enumerate(raw['slides'])]
(B/'final'/'render-map.json').write_text(json.dumps(mapping,ensure_ascii=False,indent=2),encoding='utf-8')
print(json.dumps({'pages':len(fs),'sheets':(len(fs)+5)//6}))
