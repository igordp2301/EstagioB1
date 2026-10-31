from pathlib import Path
import re
from docx import Document
from docx.shared import Inches,Pt,RGBColor
from docx.oxml import OxmlElement
from docx.oxml.ns import qn

root=Path(__file__).resolve().parent
doc=Document()
s=doc.sections[0]
s.page_width=Inches(8.5);s.page_height=Inches(11)
s.top_margin=Inches(.72);s.bottom_margin=Inches(.72)
s.left_margin=Inches(.91);s.right_margin=Inches(.95)
for name in ['Normal','Title','Heading 1','Heading 2']:
 st=doc.styles[name];st.font.name='Arial';st.font.color.rgb=RGBColor(0,0,0)
 st.font.size=Pt(11 if name=='Normal' else 17 if name=='Title' else 12)
 st.paragraph_format.space_after=Pt(6)
 if name!='Normal':
  st.paragraph_format.keep_with_next=True
  st.paragraph_format.space_before=Pt(12)
doc.styles['Normal'].paragraph_format.line_spacing=1.08
doc.core_properties.author='Igor Domingues Pereira'
doc.core_properties.title='Especificação de Caso de Uso Regras - Central de Reservas'
for line in root.joinpath('especificacao-regras.md').read_text(encoding='utf-8').splitlines():
 if not line:continue
 if line.startswith('# '):doc.add_paragraph(line[2:],'Title')
 elif line.startswith('## '):doc.add_paragraph(line[3:],'Heading 1')
 elif line.startswith('### '):doc.add_paragraph(line[4:],'Heading 2')
 elif line.startswith('- '):doc.add_paragraph(line[2:],'List Bullet')
 elif re.match(r'^\d+\. ',line):doc.add_paragraph(line,'Normal')
 else:doc.add_paragraph(line,'Normal')
footer=s.footer.paragraphs[0]
footer.alignment=2
footer.add_run('UniFil - Central de Reservas | Regras | ')
field=OxmlElement('w:fldSimple');field.set(qn('w:instr'),'PAGE');footer._p.append(field)
doc.save(root/'Especificacao Caso de Uso Regras - Central de Reservas.docx')
print('DOCX criado')
