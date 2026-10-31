from pathlib import Path
from PIL import Image, ImageDraw
import json
B=Path(__file__).resolve().parent
D=B.parent
sources={
 'casos':D/'relato-estagio-modelo-2026-10-19/fontes/imagens/casos-atualizado.png',
 'classes':D/'revisao-classe-orm-2026-10-16/Diagrama de Classe - Central de Reservas.png',
 'der':D/'der-atualizado-dbeaver-2026-10-20/DER - Central de Reservas.png',
}
for n in ['Usuários','Ambientes','Regras','Reservas']:
 sources['estado_'+n]=D/('revisao-estados-2026-10-21/imagens/Diagramas de Estado - Central de Reservas - corrigidos/Estado - Gerenciar '+n+'.png')
for n,p in [('Usuários','Usuarios'),('Ambientes','Ambientes'),('Recursos','Recursos'),('Regras','Regras'),('Reservas','Reservas')]:
 sources['seq_'+n]=D/('revisao-sequencia-simples-2026-10-15/diagramas/Sequence Diagram - validacoes simples/Sequence'+p+'/Gerenciar '+n+'.png')
for n,f in [('usuarios','185-rId19.png'),('ambientes','205-rId23.png'),('recursos','224-rId27.png'),('reservas','254-rId30.png'),('solicitar','258-rId31.png'),('analisar','262-rId32.png')]:
 sources['tela_'+n]=D/('relato-estagio-modelo-2026-10-19/fontes/imagens/'+f)
manifest={}
for i,(k,p) in enumerate(sources.items()):
 im=Image.open(p);manifest[k]={'path':str(p),'width':im.width,'height':im.height}
for start in range(0,len(sources),6):
 entries=list(sources.items())[start:start+6]
 contact=Image.new('RGB',(1440,840),'#ddd');draw=ImageDraw.Draw(contact)
 for i,(k,p) in enumerate(entries):
  im=Image.open(p).convert('RGB');im.thumbnail((460,370));x=(i%3)*480+(460-im.width)//2;y=(i//3)*420+30
  contact.paste(im,(x,y));draw.text(((i%3)*480+10,(i//3)*420+7),k,fill='black')
 contact.save(B/f'assets-{start//6+1}.jpg')
(B/'assets.json').write_text(json.dumps(manifest,ensure_ascii=False,indent=2),encoding='utf-8')
