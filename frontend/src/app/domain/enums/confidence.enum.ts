export type ConfidenceLevel = 'HIGH' | 'MEDIUM' | 'LOW';

export const CONFIDENCE_LABELS: Record<ConfidenceLevel, string> = {
  HIGH:   'Alta',
  MEDIUM: 'Média',
  LOW:    'Baixa',
};

export const CONFIDENCE_ORDER: Record<ConfidenceLevel, number> = {
  HIGH:   3,
  MEDIUM: 2,
  LOW:    1,
};
