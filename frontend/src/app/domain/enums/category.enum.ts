export type Category =
  | 'POLITICS'
  | 'SPORTS'
  | 'CRYPTO'
  | 'ECONOMY'
  | 'CULTURE'
  | 'TECH'
  | 'FINANCE'
  | 'CLIMATE'
  | 'OTHER';

export const CATEGORY_LABELS: Record<Category, string> = {
  POLITICS: 'Política',
  SPORTS:   'Esportes',
  CRYPTO:   'Crypto',
  ECONOMY:  'Economia',
  CULTURE:  'Cultura',
  TECH:     'Tecnologia',
  FINANCE:  'Finanças',
  CLIMATE:  'Clima',
  OTHER:    'Outros',
};

export const ALL_CATEGORIES: Category[] = [
  'POLITICS', 'SPORTS', 'CRYPTO', 'ECONOMY',
  'CULTURE', 'TECH', 'FINANCE', 'CLIMATE', 'OTHER',
];
