import { Pipe, PipeTransform } from '@angular/core';

/**
 * Formata valores monetários de forma compacta:
 * 22050000 → $22.05M  |  16200 → $16.2k  |  450 → $450
 */
@Pipe({ name: 'currencyCompact', standalone: true, pure: true })
export class CurrencyCompactPipe implements PipeTransform {
  transform(value: number | null | undefined): string {
    if (value === null || value === undefined) return '—';

    const abs = Math.abs(value);
    const sign = value < 0 ? '-' : '';

    if (abs >= 1_000_000) {
      return `${sign}$${(abs / 1_000_000).toFixed(2).replace(/\.?0+$/, '')}M`;
    }
    if (abs >= 1_000) {
      return `${sign}$${(abs / 1_000).toFixed(1).replace(/\.?0+$/, '')}k`;
    }
    return `${sign}$${abs.toFixed(0)}`;
  }
}
