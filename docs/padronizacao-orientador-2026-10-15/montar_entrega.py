from pathlib import Path
import json,zipfile,re,hashlib,sys
from PIL import Image
from lxml import etree
sys.stdout.reconfigure(encoding='utf-8')
root=Path(__file__).resolve().parent
delivery=root/'entrega'/'Igor Domingues Pereira - Estágio Supervisionado'
files=sorted(p for p in delivery.rglob('*') if p.is_file())
assert len(files)==23,len(files)
assert sum(p.suffix=='.docx' for p in files)==10
assert sum(p.suffix=='.png' for p in files)==13
assert not any(re.search(r'corrigid|correto|\(\d+\)|AgoraVai',p.name,re.I) for p in files)
records=[]
for p in files:
 if p.suffix=='.docx':
  with zipfile.ZipFile(p) as z:
   assert z.testzip() is None
   assert 'word/document.xml' in z.namelist()
   if p.name.startswith('Especificação de Caso de Uso'):
    ns={'w':'http://schemas.openxmlformats.org/wordprocessingml/2006/main'}
    xml=etree.fromstring(z.read('word/document.xml'))
    text=''.join(xml.xpath('//w:t/text()',namespaces=ns))
    assert re.search(r'Versão\s*2\.0',text),(p.name,'versão')
    assert 'word/numbering.xml' in z.namelist()
    assert xml.xpath('//w:pPr/w:numPr',namespaces=ns),(p.name,'numeração nativa')
 elif p.suffix=='.png':
  with Image.open(p) as im:im.verify()
 records.append({'arquivo':p.relative_to(delivery).as_posix(),'bytes':p.stat().st_size,'sha256':hashlib.sha256(p.read_bytes()).hexdigest()})
approved=root.parent/'revisao-sequencia-simples-2026-10-15'/'diagramas'/'Sequence Diagram - validacoes simples'
checks=[]
for folder,label in [('SequenceUsuarios','Usuários'),('SequenceAmbientes','Ambientes'),('SequenceRecursos','Recursos'),('SequenceRegras','Regras'),('SequenceReservas','Reservas')]:
 original=approved/folder/f'Gerenciar {label}.png'
 target=delivery/'2_Diagramação'/'Diagramas de Sequência'/f'Sequência - Gerenciar {label}.png'
 assert original.read_bytes()==target.read_bytes(),label
 checks.append({'diagrama':label,'conteudo_preservado':True})
with zipfile.ZipFile(root/'referencias/modelo-pasta.zip') as z:
 model_files=[e for e in z.infolist() if not e.is_dir()]
 nonempty=[{'arquivo':e.filename,'bytes':e.file_size} for e in model_files if e.file_size]
 assert not nonempty,nonempty
archive=root/'Igor Domingues Pereira - Estágio Supervisionado.zip'
with zipfile.ZipFile(archive,'w',compression=zipfile.ZIP_DEFLATED,compresslevel=6) as z:
 z.write(delivery,delivery.name+'/')
 for p in sorted(delivery.rglob('*')):z.write(p,p.relative_to(delivery.parent).as_posix()+('/' if p.is_dir() else ''))
with zipfile.ZipFile(archive) as z:assert z.testzip() is None
result={'pasta':str(delivery),'arquivos':len(files),'docx':10,'png':13,'zip':str(archive),'zip_bytes':archive.stat().st_size,'sequencias':checks,'arquivos_marcadores_no_modelo':len(model_files),'arquivos_modelo_com_conteudo':nonempty,'inventario':records}
(root/'conferencia-entrega-local.json').write_text(json.dumps(result,ensure_ascii=False,indent=2),encoding='utf-8')
print(json.dumps({k:v for k,v in result.items() if k!='inventario'},ensure_ascii=False,indent=2))
