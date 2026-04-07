import { Pipe, PipeTransform } from '@angular/core';

/**
 * Formata datas de encerramento de forma contextual:
 * - Data futura próxima: "Encerra em 3 dias"
 * - Data futura distante: "22 de mar."
 * - Data passada: "Encerrado"
 */
@Pipe({ name: 'timeLeft', standalone: true, pure: true })
export class TimeLeftPipe implements PipeTransform {
  private static readonly LOCALE = 'pt-BR';
  private static readonly MONTHS = [
    'jan.', 'fev.', 'mar.', 'abr.', 'mai.', 'jun.',
    'jul.', 'ago.', 'set.', 'out.', 'nov.', 'dez.'
  ];

  transform(isoDate: string | null | undefined): string {
    if (!isoDate) return '—';

    const target = new Date(isoDate);
    const now    = new Date();
    const diffMs = target.getTime() - now.getTime();
    const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24));

    if (diffMs <= 0) return 'Encerrado';
    if (diffDays === 0) return 'Hoje';
    if (diffDays === 1) return 'Amanhã';
    if (diffDays <= 7)  return `Em ${diffDays} dias`;

    const day   = target.getDate();
    const month = TimeLeftPipe.MONTHS[target.getMonth()];
    return `${day} de ${month}`;
  }
}
