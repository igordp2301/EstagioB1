from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
from lxml import etree as E
from copy import deepcopy
import json, math
import openpyxl
from PIL import Image,ImageDraw,ImageFont

ROOT=Path(__file__).resolve().parent
NS={'s':'http://schemas.openxmlformats.org/spreadsheetml/2006/main'}
S='{'+NS['s']+'}'
plan=json.loads((ROOT/'changes.json').read_text(encoding='utf-8'))
with ZipFile(ROOT/'original.xlsx') as z:
    parts={n:z.read(n) for n in z.namelist()}
with ZipFile(ROOT/'artifact-edited.xlsx') as z:
    edited=E.fromstring(z.read('xl/worksheets/sheet1.xml'))
    ss=[''.join(x.itertext()) for x in E.fromstring(z.read('xl/sharedStrings.xml'))] if 'xl/sharedStrings.xml' in z.namelist() else []
r=E.fromstring(parts['xl/worksheets/sheet1.xml'])
st=E.fromstring(parts['xl/styles.xml'])
xfs=st.find('s:cellXfs',NS)
cells={c.get('r'):c for c in r.findall('s:sheetData/s:row/s:c',NS)}
ecells={c.get('r'):c for c in edited.findall('s:sheetData/s:row/s:c',NS)}
def col(n):
    s=''
    while n:
        n,a=divmod(n-1,26);s=chr(65+a)+s
    return s
def clear(c):
    c.attrib.pop('t',None)
    for x in list(c):
        if E.QName(x).localname in ['v','f','is']:c.remove(x)
def copyvalue(addr):
    c=cells[addr];src=ecells.get(addr);clear(c)
    if src is None:return
    if src.get('t')=='s':
        c.set('t','inlineStr');t=E.SubElement(E.SubElement(c,S+'is'),S+'t');t.text=ss[int(src.find('s:v',NS).text)]
    else:
        if src.get('t'):c.set('t',src.get('t'))
        for x in src:
            if E.QName(x).localname in ['v','is','f']:c.append(deepcopy(x))
cache={}
def style(addr,**kw):
    c=cells[addr];base=int(c.get('s','0'));key=(base,tuple(sorted(kw.items())))
    if key not in cache:
        x=deepcopy(xfs[base]);x.attrib.update({k:str(v) for k,v in kw.items()});xfs.append(x);cache[key]=len(xfs)-1
    c.set('s',str(cache[key]))
merges=r.find('s:mergeCells',NS)
for x in list(merges):
    if x.get('ref') in plan['removeMerges']:merges.remove(x)
merges.set('count',str(len(merges)))
for ref in ['B4:D4','B5:D5','E4:H4','E5:H5']:
    E.SubElement(merges,S+'mergeCell',ref=ref)
merges.set('count',str(len(merges)))
r.find("s:sheetData/s:row[@r='2']",NS).set('ht','80')
r.find("s:sheetData/s:row[@r='10']",NS).set('ht','26')
for row in range(11,31):
    # Blank-month styles retain the template's month and quarter boundaries.
    for n in range(9,64):
        addr=f'{col(n)}{row}';c=cells[addr];clear(c)
        sample=54+(n-9)%5  # November is unmarked in the original workbook.
        c.set('s',cells[f'{col(sample)}{row}'].get('s','0'))
    for letter in plan['bars'][str(row)]:
        phase=0 if row<=13 else 1 if row<=19 else 2 if row<=23 else 3 if row<=27 else 4
        style(f'{letter}{row}',fillId=[7,10,12,13,14][phase])
    r.find(f"s:sheetData/s:row[@r='{row}']",NS).set('ht','48' if row in [14,22] else '42')
addresses=['B2','J2','E4','K5','D10','G10','I8']+[col(9+i*5)+'9' for i in range(11)]+[col(n)+'10' for n in range(9,64)]+['G'+str(n) for n in range(11,31)]
for addr in addresses:copyvalue(addr)
# The calendar keeps typed dates and displays only the day of the month.
numfmts=st.find('s:numFmts',NS)
if numfmts is None:
    numfmts=E.Element(S+'numFmts');st.insert(0,numfmts)
dayfmt=max([163]+[int(x.get('numFmtId')) for x in numfmts])+1
E.SubElement(numfmts,S+'numFmt',numFmtId=str(dayfmt),formatCode='d')
numfmts.set('count',str(len(numfmts)))
for n in range(9,64):style(col(n)+'10',numFmtId=dayfmt,fillId=4)
# February had an obsolete 2027 date format; use the peer month-label format.
cells['I9'].set('s',cells['N9'].get('s'))
for addr in ['K5']:
    # The original date style already displays an unambiguous full date.
    pass
xfs.set('count',str(len(xfs)))
parts['xl/worksheets/sheet1.xml']=E.tostring(r,xml_declaration=True,encoding='UTF-8',standalone=True)
parts['xl/styles.xml']=E.tostring(st,xml_declaration=True,encoding='UTF-8',standalone=True)
out=ROOT/'Cronograma - Central de Reservas.xlsx'
with ZipFile(out,'w',ZIP_DEFLATED) as z:
    for n,data in parts.items():z.writestr(n,data)
with ZipFile(ROOT/'original.xlsx') as a,ZipFile(out) as b:
    changed=[n for n in a.namelist() if a.read(n)!=b.read(n)]
    assert changed==['xl/styles.xml','xl/worksheets/sheet1.xml'] or set(changed)=={'xl/styles.xml','xl/worksheets/sheet1.xml'}
    print('Only changed parts:',changed)

def render(path,name):
    ws=openpyxl.load_workbook(path,data_only=True).worksheets[0]
    widths={n:11.22 for n in range(1,66)}
    for dim in ws.column_dimensions.values():
        for n in range(dim.min,dim.max+1):widths[n]=dim.width
    x=[0]
    for n in range(2,64):x.append(x[-1]+round(widths[n]*7+5))
    y=[0]
    for n in range(2,31):y.append(y[-1]+round((ws.row_dimensions[n].height or 15)*96/72))
    im=Image.new('RGB',(x[-1]+2,y[-1]+2),'white');d=ImageDraw.Draw(im)
    merge={};skip=set()
    for m in ws.merged_cells.ranges:
        merge[(m.min_row,m.min_col)]=(m.max_row,m.max_col)
        skip.update((rr,cc) for rr in range(m.min_row,m.max_row+1) for cc in range(m.min_col,m.max_col+1) if (rr,cc)!=(m.min_row,m.min_col))
    def color(c,default):
        if not c:return default
        if c.type=='rgb':return '#'+c.rgb[-6:]
        if c.type=='indexed':
            from openpyxl.styles.colors import COLOR_INDEXED
            return '#'+COLOR_INDEXED[c.indexed][-6:] if c.indexed<len(COLOR_INDEXED) else default
        return default
    issues=[]
    for rr in range(2,31):
      for cc in range(2,64):
        if (rr,cc) in skip:continue
        c=ws.cell(rr,cc);mr,mc=merge.get((rr,cc),(rr,cc));mr=min(mr,30);mc=min(mc,63)
        box=(x[cc-2],y[rr-2],x[mc-1],y[mr-1]);l,t,rt,bt=box
        if c.fill.patternType=='solid':d.rectangle(box,fill=color(c.fill.fgColor,'white'))
        for side,coords in [('top',(l,t,rt,t)),('bottom',(l,bt,rt,bt)),('left',(l,t,l,bt)),('right',(rt,t,rt,bt))]:
            edge=getattr(c.border,side)
            if edge is not None and edge.style:d.line(coords,fill=color(edge.color,'#B7B7B7'),width=2 if edge.style in ['medium','thick'] else 1)
        if c.value is None:continue
        text=str(c.value)
        if hasattr(c.value,'strftime'):text=c.value.strftime('%d/%m/%Y') if rr==5 else str(c.value.day)
        fontname='arialbd.ttf' if c.font.bold else 'arial.ttf'
        font=ImageFont.truetype('C:/Windows/Fonts/'+fontname,round((c.font.sz or 10)*96/72))
        lines=[]
        for para in text.splitlines():
            if c.alignment.wrap_text:
                line=''
                for word in para.split():
                    nxt=(line+' '+word).strip()
                    if d.textlength(nxt,font=font)>rt-l-6 and line:lines.append(line);line=word
                    else:line=nxt
                lines.append(line)
            else:lines.append(para)
        lh=round((c.font.sz or 10)*96/72*1.18)
        if len(lines)*lh>bt-t-4:issues.append((c.coordinate,len(lines)*lh,bt-t))
        yy=t+max(2,(bt-t-len(lines)*lh)/2) if c.alignment.vertical=='center' else t+2
        for line in lines:
            w=d.textlength(line,font=font)
            xx=l+3
            if c.alignment.horizontal=='center':xx=l+(rt-l-w)/2
            elif c.alignment.horizontal=='right':xx=rt-w-3
            # Draw in a cell-sized transparent layer to reflect Excel clipping.
            layer=Image.new('RGBA',(max(1,rt-l),max(1,bt-t)),(0,0,0,0));ld=ImageDraw.Draw(layer)
            ld.text((xx-l,yy-t),line,font=font,fill=color(c.font.color,'#000000'))
            im.paste(layer,(l,t),layer);yy+=lh
    im.save(ROOT/name)
    print(name,'size',im.size,'overflow',issues)
    return issues
render(ROOT/'original.xlsx','original-preview.png')
issues=render(out,'final-preview.png')
print('SAVED',out)
