from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
from copy import deepcopy
from lxml import etree as E
from docx import Document
from docx.shared import Cm
from PIL import Image, ImageDraw, ImageFont
import hashlib,json,io,sys
sys.stdout.reconfigure(encoding='utf-8')
B=Path(__file__).resolve().parent
W='http://schemas.openxmlformats.org/wordprocessingml/2006/main'
R='http://schemas.openxmlformats.org/officeDocument/2006/relationships'
NS={'w':W,'r':R}
def q(t):return '{'+W+'}'+t
ref=B/'fontes/Modelo.docx'; digest=hashlib.sha256(ref.read_bytes()).hexdigest()
evidence=json.loads((B/'template-evidence.json').read_text(encoding='utf-8'))
contract=f'''# Contrato do relato de estágio
Referência: {ref}\nSHA-256: {digest}\nCinco páginas renderizadas em qa-modelo; uma seção A4 retrato, 11907 × 16840 twips.
Margens superior/esquerda 1701 twips, inferior/direita 1134; distâncias de cabeçalho e rodapé 709.
Fonte Arial 12; título centralizado em negrito; autores à direita com referências de notas; resumo e abstract em parágrafo único, espaço simples, sem recuo. Corpo justificado, entrelinhas 1,5; títulos em negrito e caixa alta. Referências à esquerda. Notas Arial 10.
Slots: word/document.xml / body / p[1] título; p[3] aluno; p[4] orientador; p[6] RESUMO; p[8:13] resumo; p[15] palavras-chave; p[18] ABSTRACT; p[20:22] abstract; p[24] keywords; p[29] introdução; p[42] desenvolvimento; p[46] descrição; p[58] caso de uso; p[72] telas; p[90] conclusão; p[104] referências. Índices aqui são de parágrafos, base 1. Cada bloco instrucional deve ser substituído por prosa do projeto; listas instrucionais e exemplos removidos. Padrões de parágrafos podem ser clonados para acomodar a extensão do relato.
Notas em word/footnotes.xml: substituir identificação e remover emails e titulação exemplificativos sem comprovação. Preservar os marcadores e a formatação. Imagens novas: diagrama atualizado conforme código e capturas reais extraídas do relatório anterior; legendas sequenciais, fonte e descrição, largura até 16 cm, proporção preservada. Não adicionar capa ou apêndices.
Cabeçalhos word/header1.xml e header2.xml, seção, estilos, tema, fontes, numeração, customXML e demais partes: preservar bytes. word/document.xml e footnotes.xml editáveis. Relações e tipos de conteúdo: preservar entradas e acrescentar as de imagens. word/settings.xml: permitir atualização automática dos campos PAGE sem alterar demais configurações.
Estrutura ordenada: título/autores; resumo/palavras-chave; abstract/keywords; 1 introdução; 2 desenvolvimento; 2.1 descrição; 2.2 diagrama; 2.3 telas; 3 conclusão; referências.
Paginação deve acompanhar o novo conteúdo. Manter títulos com texto e imagens com legendas. Quebras podem ser inseridas para manter figuras completas. Preservar geometria e estilos, não a contagem de páginas de instruções do modelo.
QA: todas as páginas do modelo inspecionadas; renderizador empacotado tentou executar, mas LibreOffice não está instalado; alternativa verificada: exportação PDF pelo Word instalado e rasterização pelo Poppler. Comparar pacote preservado e todas as páginas finais. Sanitização do título não deve acrescentar alterações fora do bloco do título; qualquer ajuste será registrado em sanitize-report.json.
'''
(B/'artifact.md').write_text(contract,encoding='utf-8')
z=ZipFile(ref);root=E.fromstring(z.read('word/document.xml'));body=root.find('w:body',NS);ps=body.findall('w:p',NS)
original_sect=deepcopy(body.find('w:sectPr',NS))
def prop(p,name,val):
 pp=p.find('w:pPr',NS)
 if pp is None:pp=E.Element(q('pPr'));p.insert(0,pp)
 node=pp.find('w:'+name,NS)
 if node is None:node=E.SubElement(pp,q(name))
 node.set(q('val'),str(val));return node
def para(text='',proto=30,bold=False,align=None,line=None,keep=False,style=None,before=None,after=None):
 p=deepcopy(ps[proto])
 for c in list(p):
  if c.tag!=q('pPr'):p.remove(c)
 pp=p.find('w:pPr',NS)
 if pp is not None:
  for t in ['numPr','pageBreakBefore']:
   for c in pp.findall('w:'+t,NS):pp.remove(c)
 r=E.SubElement(p,q('r'));rp=E.SubElement(r,q('rPr'))
 fonts=E.SubElement(rp,q('rFonts'))
 for a in ['ascii','hAnsi','cs','eastAsia']:fonts.set(q(a),'Arial')
 E.SubElement(rp,q('sz')).set(q('val'),'24')
 E.SubElement(rp,q('color')).set(q('val'),'000000')
 if bold:E.SubElement(rp,q('b'))
 t=E.SubElement(r,q('t'));t.set('{http://www.w3.org/XML/1998/namespace}space','preserve');t.text=text
 if align:prop(p,'jc',align)
 if style:prop(p,'pStyle',style)
 prop(p,'widowControl','1')
 if keep:prop(p,'keepNext','1')
 if line or before is not None or after is not None:
  spacing=prop(p,'spacing','0');spacing.attrib.pop(q('val'),None)
  if line:spacing.set(q('line'),str(line));spacing.set(q('lineRule'),'auto')
  if before is not None:spacing.set(q('before'),str(before))
  if after is not None:spacing.set(q('after'),str(after))
 return p
out=[]
def add(text,**kw):p=para(text,**kw);out.append(p);return p
def heading(i):
 p=deepcopy(ps[i]);prop(p,'keepNext','1');prop(p,'widowControl','1');out.append(p)
def blank():out.append(para('',proto=1,line=240))
def label(text,word,proto):
 p=para(text,proto=proto,line=240,after=160)
 r=p.find('w:r',NS);r.find('w:t',NS).text=word
 E.SubElement(r.find('w:rPr',NS),q('b'))
 rr=deepcopy(r);rr.find('w:t',NS).text=text[len(word):];rr.find('w:rPr/w:b',NS).set(q('val'),'0');p.append(rr);out.append(p)
add('UNIFIL – CENTRAL DE RESERVAS',proto=0,bold=True,align='center',style='Title')
blank()
for i,name in [(2,'Igor Domingues Pereira '),(3,'João Marcos Ventura Bortolotti ')]:
 p=deepcopy(ps[i]);ts=p.findall('.//w:t',NS);ts[0].text=name
 for t in ts[1:]:t.text=''
 out.append(p)
blank();heading(5);blank()
add('O presente relato apresentou as atividades desenvolvidas no estágio supervisionado em Engenharia de Software, no contexto do Núcleo de Prática de Informática da UniFil, instituição de ensino superior. O projeto teve como objetivo desenvolver uma aplicação web para centralizar o gerenciamento de reservas de ambientes acadêmicos, como salas, laboratórios e auditórios. Foram realizadas atividades de levantamento e documentação de requisitos, modelagem UML, desenvolvimento da interface, implementação das regras de negócio e integração com o banco de dados. Utilizaram-se Java com Spring Boot no backend, React com Vite no frontend e PostgreSQL na persistência. A solução contemplou o gerenciamento de usuários, ambientes, recursos, regras e reservas, com autenticação, controle de acesso por perfil, verificação de disponibilidade, análise das solicitações, histórico e notificações. Como resultado, foi estruturada uma aplicação que reuniu as informações do processo e incorporou validações para prevenir conflitos de horários. A experiência permitiu aplicar conhecimentos acadêmicos em um problema institucional e consolidar a compreensão da relação entre requisitos, modelagem e implementação.',proto=7,line=240)
blank();label('Palavras-chave: Estágio supervisionado; Sistema web; Reservas; Gestão de ambientes; Engenharia de software.','Palavras-chave:',14)
heading(17);blank()
add('This report presented the activities carried out during the supervised Software Engineering internship within UniFil’s Computing Practice Center, in a higher education setting. The project aimed to develop a web application to centralize the management of bookings for academic spaces, including classrooms, laboratories and auditoriums. The activities covered requirements gathering and documentation, UML modeling, interface development, business rule implementation and database integration. Java with Spring Boot was used for the backend, React with Vite for the frontend, and PostgreSQL for data persistence. The application included user, space, resource, rule and booking management, together with authentication, role-based access control, availability checks, request review, history records and notifications. The resulting application consolidated booking information and incorporated validation to prevent scheduling conflicts. The experience enabled the application of academic knowledge to an institutional problem and strengthened the understanding of the relationship between requirements, modeling and implementation.',proto=19,line=240)
blank();label('Keywords: Supervised internship; Web application; Bookings; Space management; Software engineering.','Keywords:',23)
heading(28)
for t in [
'O estágio supervisionado foi desenvolvido no contexto do Núcleo de Prática de Informática (NPI) da UniFil, em Londrina, como parte da formação em Engenharia de Software. Inserido em uma instituição de ensino superior, o projeto abordou a organização do uso de ambientes acadêmicos e permitiu relacionar os conhecimentos do curso às etapas de construção de uma aplicação web.',
'A necessidade identificada foi centralizar as solicitações de utilização de salas, laboratórios, auditórios e outros espaços institucionais. A documentação do projeto descreveu um processo descentralizado, apoiado em planilhas, mensagens e solicitações informais, que dificultava o acompanhamento dos pedidos e a identificação de conflitos de horário.',
'Nesse cenário, foi desenvolvido o sistema UniFil – Central de Reservas, destinado a reunir os cadastros e o fluxo de reservas em uma única aplicação. O objetivo do estágio foi aplicar práticas de levantamento de requisitos, modelagem, programação e validação para construir uma solução com informações organizadas, permissões por perfil e rastreabilidade das solicitações.',
'A proposta ofereceu uma base para melhorar o controle dos espaços e apoiar a análise dos pedidos. Os resultados apresentados neste relato referem-se à solução desenvolvida e às suas funcionalidades; não foram estabelecidas medidas de redução de conflitos ou de ganho operacional após implantação institucional.'
]:add(t,after=120)
heading(41)
add('O desenvolvimento compreendeu a documentação dos requisitos, a elaboração de modelos UML e a implementação integrada da interface, da API e do banco de dados. As subseções seguintes descrevem a solução, os atores e casos de uso e as principais telas produzidas.',proto=43,after=120)
heading(45)
for t in [
'O UniFil – Central de Reservas é uma aplicação acessada por navegador e voltada aos profissionais responsáveis pela administração dos ambientes e aos professores que solicitam sua utilização. A interface organiza o acesso aos módulos conforme o perfil autenticado, enquanto a API processa as operações e verifica as regras de negócio.',
'O módulo de usuários permite cadastrar, consultar, atualizar, ativar e inativar registros, além de definir o perfil de acesso. O módulo de ambientes reúne nome, tipo, capacidade, campus, situação e recursos associados. O gerenciamento de recursos mantém as informações dos equipamentos e itens que podem ser vinculados a esses espaços, preservando os relacionamentos necessários à integridade dos cadastros.',
'No gerenciamento de reservas, o Professor informa ambiente, período, público previsto e finalidade da utilização. A solicitação é registrada como pendente para análise. O sistema verifica a ordem dos horários, a ocorrência de datas passadas, a situação do ambiente, sua capacidade e a existência de reservas conflitantes. A edição permitida exige nova análise, e o cancelamento preserva o registro e seu histórico.',
'O Gestor analisa as solicitações e pode aprová-las ou reprová-las, com justificativa na reprovação. O processo mantém histórico e notificações associados às reservas. O gerenciamento de regras permite cadastrar, consultar, editar, ativar e inativar bloqueios institucionais e condições de exclusividade por curso, considerando ambiente e período de vigência. Essas condições são verificadas na solicitação, na edição e na aprovação da reserva.',
'Foram utilizados Java 17 e Spring Boot 3.3 no backend, com Spring Security e tokens JWT para autenticação e autorização. A persistência foi organizada com JPA e PostgreSQL, e as alterações do banco foram versionadas com Flyway. A interface foi desenvolvida com React 18, Vite, JavaScript e CSS. A separação entre controllers, services e repositories organizou o tratamento das requisições, as regras de negócio e o acesso aos dados. A fundamentação dessas tecnologias foi apoiada na documentação oficial do Spring Boot (Spring, s.d.), do React (React, s.d.) e do PostgreSQL (PostgreSQL Global Development Group, s.d.).',
'Durante o estágio, foram produzidos documentos de requisitos, especificações de casos de uso e modelos de caso de uso, classes, sequência, implantação e dados. A revisão desses artefatos em conjunto com o código auxiliou a explicitar responsabilidades, validações e relacionamentos. As verificações do projeto contemplaram cenários de negócio, incluindo as restrições de acesso e as condições que impedem reservas.'
]:add(t,proto=47,after=120)
heading(57)
for t in [
'O diagrama de caso de uso apresenta os serviços oferecidos pela aplicação e os atores que interagem com eles. A representação segue os conceitos de atores, associações e generalização da UML (Object Management Group, 2017). A Figura 1 sintetiza os cinco casos de uso do projeto: Gerenciar Usuários, Gerenciar Ambientes, Gerenciar Recursos, Gerenciar Regras e Gerenciar Reservas.',
'O Gestor executa as operações administrativas e participa da análise das reservas, respeitando as restrições aplicáveis ao seu campus. O Administrador possui as capacidades administrativas do Gestor com alcance global; essa relação foi representada por generalização entre os atores. O Professor interage com o gerenciamento de reservas para consultar suas solicitações, solicitar a utilização de um ambiente e realizar alterações ou cancelamentos permitidos.',
'A aprovação, a reprovação, o histórico e as notificações integram o gerenciamento de reservas. A autenticação e a autorização são condições para as operações protegidas.'
]:add(t,after=120)
# Diagram drawn from verified roles and five use cases, keeping the project scope.
im=Image.new('RGB',(1600,1050),'white');dr=ImageDraw.Draw(im)
font=ImageFont.truetype('C:/Windows/Fonts/arial.ttf',32)
small=ImageFont.truetype('C:/Windows/Fonts/arial.ttf',27)
def txt(x,y,t,f=font):dr.text((x,y),t,font=f,fill='black',anchor='mm')
def actor(x,y,name):
 dr.ellipse((x-18,y-18,x+18,y+18),outline='black',width=3)
 dr.line((x,y+18,x,y+90),fill='black',width=3);dr.line((x-45,y+48,x+45,y+48),fill='black',width=3)
 dr.line((x,y+90,x-35,y+140),fill='black',width=3);dr.line((x,y+90,x+35,y+140),fill='black',width=3)
 txt(x,y+170,name)
dr.rectangle((425,40,1210,1005),outline='black',width=3);txt(820,85,'UniFil – Central de Reservas')
actor(160,150,'Administrador');actor(160,670,'Gestor');actor(1430,670,'Professor')
dr.line((160,350,160,620),fill='black',width=3)
dr.polygon([(160,648),(143,618),(177,618)],fill='white',outline='black',width=3)
for y,t in [(200,'Gerenciar Usuários'),(375,'Gerenciar Ambientes'),(550,'Gerenciar Recursos'),(725,'Gerenciar Regras'),(900,'Gerenciar Reservas')]:
 dr.ellipse((620,y-60,1080,y+60),outline='black',width=3);txt(850,y,t)
 dr.line((205,718,620,y),fill='black',width=2)
dr.line((1385,718,1080,900),fill='black',width=2)
im.save(B/'fontes/imagens/casos-atualizado.png')
rels=E.fromstring(z.read('word/_rels/document.xml.rels'))
ct=E.fromstring(z.read('[Content_Types].xml'))
added={};image_count=0
def figure(title,path,description,width=15):
 global image_count
 image_count+=1
 add(f'Figura {image_count} – {title}',align='center',line=240,keep=True,before=120,after=100)
 # Use python-docx only for the new inline drawing; source package is patched byte-for-byte.
 tmp=Document();p=tmp.add_paragraph();p.add_run().add_picture(str(path),width=Cm(width))
 el=deepcopy(p._p);prop(el,'jc','center');prop(el,'keepNext','1');prop(el,'spacing','0')
 space=el.find('w:pPr/w:spacing',NS);space.attrib.pop(q('val'),None);space.set(q('line'),'240');space.set(q('lineRule'),'auto')
 emb=el.xpath('.//*[local-name()="blip"]')[0]
 rid=f'rIdReportImage{image_count}';emb.set('{'+R+'}embed',rid)
 for node in el.xpath('.//*[local-name()="docPr"]'):node.set('id',str(100+image_count));node.set('descr',title)
 dest=f'word/media/relato-{image_count}.png';added[dest]=Path(path).read_bytes()
 rel=E.SubElement(rels,'{http://schemas.openxmlformats.org/package/2006/relationships}Relationship');rel.set('Id',rid);rel.set('Type',R+'/image');rel.set('Target',f'media/relato-{image_count}.png')
 out.append(el)
 add('Fonte: O autor (2026).',align='center',line=240,keep=True,after=100)
 add(description,line=360,after=160)
figure('Diagrama de caso de uso da Central de Reservas',B/'fontes/imagens/casos-atualizado.png','A visão global relaciona os três atores aos cinco casos de uso, com generalização do Administrador para o Gestor.',width=14)
heading(71)
add('As Figuras 2 a 7 apresentam capturas reais das interfaces desenvolvidas, extraídas do relatório do projeto, e ilustram os cadastros e o fluxo de reservas.',after=160)
I=B/'fontes/imagens'
figure('Tela de gerenciamento de usuários',I/'185-rId19.png','A tela reúne os usuários cadastrados e disponibiliza filtros e ações de manutenção, permitindo acompanhar a situação e o perfil de cada registro.')
figure('Tela de gerenciamento de ambientes',I/'205-rId23.png','A interface apresenta os ambientes disponíveis para administração e seus principais dados, como capacidade, campus e recursos associados, apoiando a consulta dos espaços institucionais.')
figure('Tela de gerenciamento de recursos',I/'224-rId27.png','A listagem permite consultar os recursos cadastrados e acessar as ações de manutenção. Esses registros podem ser associados aos ambientes para caracterizar os itens disponíveis em cada espaço.')
figure('Tela de consulta de reservas',I/'254-rId30.png','A listagem apresenta as reservas e suas situações. Os filtros auxiliam a localizar solicitações por ambiente e período e a acompanhar o andamento do processo.')
figure('Tela de solicitação de reserva',I/'258-rId31.png','O formulário reúne os dados necessários à solicitação: ambiente, período de uso, público previsto e finalidade. O envio depende das validações de disponibilidade, capacidade e regras aplicáveis.')
figure('Tela de análise das solicitações',I/'262-rId32.png','Na interface de análise, o responsável autorizado consulta os pedidos e executa as ações de aprovação ou reprovação. O resultado é registrado no histórico e comunicado ao solicitante por notificação.')
heading(89)
prop(out[-1],'pageBreakBefore','1')
for t in [
'O estágio resultou no desenvolvimento do UniFil – Central de Reservas, uma aplicação web que reuniu o gerenciamento de usuários, ambientes, recursos, regras e reservas. A solução incorporou autenticação, permissões por perfil, validação de disponibilidade e acompanhamento das solicitações, oferecendo uma base organizada para administrar o uso dos espaços acadêmicos.',
'A experiência permitiu aplicar conhecimentos de Engenharia de Software desde a definição dos requisitos até a integração da interface com as regras de negócio e a persistência. A manutenção da coerência entre especificações, diagramas e implementação exigiu revisões, especialmente na representação dos perfis, das validações e do ciclo de vida das reservas. Esse trabalho ampliou a compreensão sobre a importância de documentar decisões e verificar o comportamento da aplicação.',
'A integração entre as camadas e o tratamento das restrições de horário, capacidade, campus e exclusividade constituíram desafios técnicos do projeto. A organização das responsabilidades em serviços e a explicitação das regras contribuíram para tornar o código e os modelos mais compreensíveis e facilitar sua evolução.',
'A contribuição institucional consistiu em disponibilizar uma solução capaz de concentrar registros, prevenir solicitações incompatíveis com as regras e preservar o histórico das decisões. Como evolução, poderão ser avaliadas a implantação institucional, a realização de testes com usuários, melhorias de acessibilidade e a geração de indicadores de utilização. A experiência de estágio consolidou a relação entre formação acadêmica e prática de desenvolvimento de software.'
]:add(t,proto=91,after=120)
heading(103)
for t in [
'OBJECT MANAGEMENT GROUP. Unified Modeling Language: version 2.5.1. 2017. Disponível em: https://www.omg.org/spec/UML/2.5.1. Acesso em: 19 out. 2026.',
'POSTGRESQL GLOBAL DEVELOPMENT GROUP. PostgreSQL documentation. [S. l.], [s. d.]. Disponível em: https://www.postgresql.org/docs/. Acesso em: 19 out. 2026.',
'REACT. React documentation. [S. l.], [s. d.]. Disponível em: https://react.dev/. Acesso em: 19 out. 2026.',
'SPRING. Spring Boot documentation. [S. l.], [s. d.]. Disponível em: https://docs.spring.io/spring-boot/index.html. Acesso em: 19 out. 2026.'
]:add(t,proto=105,align='left',line=240,after=240)
for p in list(body):body.remove(p)
for p in out:body.append(p)
body.append(original_sect)
foot=E.fromstring(z.read('word/footnotes.xml'))
notes=['Aluno do curso de Engenharia de Software do Centro Universitário Filadélfia – UniFil.','Orientador: João Marcos Ventura Bortolotti. Professor orientador do estágio supervisionado em Engenharia de Software da UniFil.']
for fn,text in zip([x for x in foot.findall('w:footnote',NS) if x.get(q('type')) is None],notes):
 ts=fn.findall('.//w:t',NS)
 ts[0].text=' '+text
 for t in ts[1:]:t.text=''
settings=E.fromstring(z.read('word/settings.xml'))
uf=settings.find('w:updateFields',NS)
if uf is None:uf=E.SubElement(settings,q('updateFields'))
uf.set(q('val'),'true')
if not any(x.get('Extension')=='png' for x in ct):
 v=E.SubElement(ct,'{http://schemas.openxmlformats.org/package/2006/content-types}Default');v.set('Extension','png');v.set('ContentType','image/png')
def xml(x):return E.tostring(x,encoding='UTF-8',xml_declaration=True,standalone=True)
changes={'word/document.xml':xml(root),'word/footnotes.xml':xml(foot),'word/settings.xml':xml(settings),'word/_rels/document.xml.rels':xml(rels),'[Content_Types].xml':xml(ct)}
final=B/'Relato de Estágio - Igor Domingues Pereira.docx'
with ZipFile(final,'w',ZIP_DEFLATED) as f:
 for info in z.infolist():f.writestr(deepcopy(info),changes.get(info.filename,z.read(info.filename)))
 for n,b in added.items():f.writestr(n,b)
unchanged=[]
with ZipFile(final) as f:
 for n in z.namelist():
  if n not in changes:assert z.read(n)==f.read(n);unchanged.append(n)
 assert E.tostring(E.fromstring(f.read('word/document.xml')).find('w:body/w:sectPr',NS))==E.tostring(original_sect)
assert hashlib.sha256(ref.read_bytes()).hexdigest()==digest
(B/'package-check.json').write_text(json.dumps({'unchanged_parts':unchanged,'changed_parts':list(changes),'added_media':list(added),'template_sha256':digest,'figures':image_count},indent=2),encoding='utf-8')
print(final)
print('Figures',image_count,'preserved parts',len(unchanged),'paragraphs',len(out))
