var D=Java.type('com.change_vision.jude.api.inf.model.ISequenceDiagram');
var P=Java.type('java.awt.geom.Point2D$Double');
var tm=astah.getTransactionManager();
tm.beginTransaction();
try {
 var ed=astah.getDiagramEditorFactory().getSequenceDiagramEditor();
 var d=ed.createSequenceDiagram(astah.getProject(),'Teste Nativo');
 astah.getViewManager().getDiagramViewManager().open(d);
 var a=ed.createLifeline('A',100), b=ed.createLifeline('B',700);
 a.setProperty('lifeline_length','600');b.setProperty('lifeline_length','600');
 var c=ed.createMessage('request',a,b,140);
 var q=ed.createMessage('query',c.getTarget(),a,180);
 ed.createReturnMessage('data',q);ed.createReturnMessage('HTTP 200',c);
 var c2=ed.createMessage('request',a,b,320);
 var q2=ed.createMessage('handleError',c2.getTarget(),b,360);
 ed.createReturnMessage('ApiErrorResponse',q2);ed.createReturnMessage('HTTP 500',c2);
 var f=ed.createCombinedFragment('','alt',new P(60,100),750,350);
 var cf=f.getModel();cf.getInteractionOperands()[0].setGuard('sucesso');
 cf.addInteractionOperand('','erro');f.setProperty('operand.1.length','160');
 tm.endTransaction();astah.save();
 print('TESTE NATIVO OK');
 var os=cf.getInteractionOperands();
 for(var i=0;i<os.length;i++)print(os[i].getGuard()+': '+os[i].getMessages().length);
}catch(e){if(tm.isInTransaction())tm.abortTransaction();throw e;}
