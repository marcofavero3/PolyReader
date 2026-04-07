import { Pipe, PipeTransform } from '@angular/core';
import { ConfidenceLevel, CONFIDENCE_LABELS } from '../../domain/enums/confidence.enum';

@Pipe({ name: 'confidenceLabel', standalone: true, pure: true })
export class ConfidenceLabelPipe implements PipeTransform {
  transform(value: ConfidenceLevel | null | undefined): string {
    if (!value) return '—';
    return CONFIDENCE_LABELS[value] ?? value;
  }
}
