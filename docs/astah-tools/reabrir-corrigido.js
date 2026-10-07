(function () {
    var root = 'C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/docs/';
    astah.close();
    astah.open(root + 'Sequence Diagram - corrigido.asta');
    astah.validateProject();
    var diagrams = astah.findElements(Java.type('com.change_vision.jude.api.inf.model.ISequenceDiagram').class);
    for (var i = 0; i < diagrams.length; i++) {
        print('REABERTO: ' + diagrams[i].getName());
        if (String(diagrams[i].getName()).indexOf('Usu') >= 0) {
            var view = astah.getViewManager().getDiagramViewManager();
            view.open(diagrams[i]);
            view.unselectAll();
            view.zoom(0.4, true);
        }
    }
})();
