import { Pipe, PipeTransform } from '@angular/core';

/**
 * Formata ROI com sinal e porcentagem:
 * 105.2 → "+105.2%"  |  -23.4 → "-23.4%"  |  0 → "0.0%"
 */
@Pipe({ name: 'roiFormat', standalone: true, pure: true })
export class RoiFormatPipe implements PipeTransform {
  transform(value: number | null | undefined): string {
    if (value === null || value === undefined) return '—';
    const sign = value > 0 ? '+' : '';
    return `${sign}${value.toFixed(1)}%`;
  }
}
