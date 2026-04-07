export type Period = 'ALL_TIME' | '30D' | '7D' | '1D';

export const PERIOD_LABELS: Record<Period, string> = {
  ALL_TIME: 'All time',
  '30D':    '30d',
  '7D':     '7d',
  '1D':     '24h',
};

export const ALL_PERIODS: Period[] = ['ALL_TIME', '30D', '7D', '1D'];
