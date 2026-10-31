const AMBIENTE_TIPO_LABELS = {
  AUDITORIO: "AUDITÓRIO",
  LABORATORIO: "LABORATÓRIO",
  MULTIMIDIA: "MULTIMÍDIA"
};

export function formatAmbienteTipo(tipo) {
  return AMBIENTE_TIPO_LABELS[tipo?.toUpperCase()] ?? tipo;
}
