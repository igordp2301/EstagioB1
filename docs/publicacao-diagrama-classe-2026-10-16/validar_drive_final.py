from pathlib import Path
from pypdf import PdfReader
from pdf2image import convert_from_path
import re,json
base=Path(__file__).resolve().parent/'qa'
pop='C:/Users/a930327/.cache/codex-runtimes/codex-primary-runtime/dependencies/native/poppler/Library/bin'
r=PdfReader(base/'report-final.pdf')
texts=[' '.join(p.extract_text().split()) for p in r.pages]
toc=texts[2]
rows=re.findall(r'((?:[1-6](?:\.\d+)*\.?)[A-Za-zÀ-ÿ \-–()]+?)\s*\.{2,}\s*(\d+)',toc)
checks=[]
for heading,num in rows:
    norm=lambda s: re.sub(r'[^\w]','',s).casefold()
    ok=norm(heading) in norm(texts[int(num)-1])
    checks.append({'heading':heading,'page':int(num),'present':ok})
print(json.dumps({'pages':len(r.pages),'toc_rows':len(rows),'failures':[x for x in checks if not x['present']]},ensure_ascii=False))
(base/'verificacao-sumario.json').write_text(json.dumps(checks,ensure_ascii=False,indent=2),encoding='utf-8')
assert len(rows)>=30
assert all(x['present'] for x in checks)
for n in [3,14,15]:convert_from_path(str(base/'report-final.pdf'),dpi=110,first_page=n,last_page=n,poppler_path=pop)[0].save(base/f'report-final-page-{n}.png')
convert_from_path(str(base/'plan-final.pdf'),dpi=110,first_page=26,last_page=26,poppler_path=pop)[0].save(base/'plan-final-page-26.png')
