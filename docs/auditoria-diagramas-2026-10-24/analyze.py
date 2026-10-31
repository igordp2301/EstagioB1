from pathlib import Path
import re,json,csv,hashlib
B=Path(__file__).resolve().parent
ROOT=B.parent.parent
SRC=ROOT/'backend/src/main/java/com/userscrud/crud_user'

def strip_annotations(s):
 out='';i=0
 while i<len(s):
  if s[i]=='@':
   i+=1
   while i<len(s) and (s[i].isalnum() or s[i] in '._'):i+=1
   if i<len(s) and s[i]=='(':
    depth=1;i+=1;quote=None
    while i<len(s) and depth:
     c=s[i]
     if quote:
      if c==quote and s[i-1]!='\\':quote=None
     elif c in '\"\'':quote=c
     elif c=='(':depth+=1
     elif c==')':depth-=1
     i+=1
  else:out+=s[i];i+=1
 return out

def split_params(s):
 result=[];depth=0;start=0
 for i,c in enumerate(s):
  if c in '<[(':depth+=1
  elif c in '>])':depth-=1
  elif c==',' and depth==0:result.append(s[start:i].strip());start=i+1
 if s[start:].strip():result.append(s[start:].strip())
 return result

methods={}
for folder in ['controller','service','entity','repository']:
 for p in (SRC/folder).glob('*.java'):
  text=p.read_text(encoding='utf-8-sig')
  rx=r'^\s*(public|private|protected)\s+(?:(?:static|final|synchronized|abstract|default)\s+)*([\w<>?,.\[\] ]+)\s+(\w+)\s*\((.*?)\)\s*\{'
  for m in re.finditer(rx,text,re.M|re.S):
   # A signature cannot contain a prior method body.
   if any(c in m.group(2) for c in '{};\n'):continue
   args=[]
   for s in split_params(strip_annotations(m.group(4))):
    tokens=s.split();args.append({'name':tokens[-1],'type':' '.join(tokens[:-1])})
   start=m.start()+len(m.group(0))-len(m.group(0).lstrip())
   methods.setdefault(p.stem,[]).append({'name':m.group(3),'return':m.group(2).strip(),'visibility':m.group(1),'params':args,'file':str(p.relative_to(ROOT)),'line':text[:start].count('\n')+1})
(B/'code-methods.json').write_text(json.dumps(methods,ensure_ascii=False,indent=2),encoding='utf-8')

class_rows=list(csv.reader((B/'class.tsv').open(encoding='utf-8'),delimiter='\t'))
seq_rows=list(csv.reader((B/'sequence.tsv').open(encoding='utf-8'),delimiter='\t'))
checks=[]
for r in class_rows:
 if r[0]!='OP':continue
 cls,name,params,ret=r[1:5]
 pars=[x.rsplit(':',1) for x in split_params(params)]
 candidates=[m for m in methods.get(cls,[]) if m['name']==name and len(m['params'])==len(pars)]
 normalized=lambda s:re.sub(r'\s+','',s)
 matches=[m for m in candidates if all(p[0]==a['name'] and normalized(p[1])==normalized(a['type']) for p,a in zip(pars,m['params'])) and (not ret or normalized(ret)==normalized(m['return']))]
 checks.append({'class':cls,'name':name,'params':params,'return':ret,'match':bool(matches),'code':matches[0] if matches else candidates})

external=[];validations=[];messages=[]
mods={'Usuarios':'Usuario','Ambientes':'Ambiente','Recursos':'Recurso','Regras':'Regra','Reservas':'Reserva'}
for r in seq_rows:
 if r[0]!='MSG':continue
 _,diagram,y,source,target,name,args,isreturn,label=r
 row={'diagram':diagram,'y':float(y),'source':source,'target':target,'name':name,'args':args,'return':isreturn=='true','label':label}
 messages.append(row)
 if row['return']:continue
 if target.startswith('Controle') and source.startswith('Tela'):
  module=mods[target.removeprefix('Controle')];cls=module+'Controller'
  op=[c for c in checks if c['class']==cls and c['name']==name and len(split_params(c['params']))==len(split_params(args))]
  external.append(dict(row,controller=cls,class_and_code_match=bool(op and op[0]['match'])))
 if source==target and target.startswith('Controle'):validations.append(row)
summary={'class_operations':len(checks),'class_code_mismatches':[c for c in checks if not c['match']],'messages':len(messages),'main_calls':len(external),'main_call_mismatches':[c for c in external if not c['class_and_code_match']],'self_calls':len(validations)}
(B/'audit.json').write_text(json.dumps({'summary':summary,'class_checks':checks,'main_calls':external,'self_calls':validations,'messages':messages},ensure_ascii=False,indent=2),encoding='utf-8')
print(json.dumps(summary,ensure_ascii=False,indent=2))
for v in validations:print(v['diagram'],v['name'],v['args'])
