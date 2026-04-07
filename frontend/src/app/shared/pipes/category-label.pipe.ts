import { Pipe, PipeTransform } from '@angular/core';
import { Category, CATEGORY_LABELS } from '../../domain/enums/category.enum';

@Pipe({ name: 'categoryLabel', standalone: true, pure: true })
export class CategoryLabelPipe implements PipeTransform {
  transform(value: Category | string | null | undefined): string {
    if (!value) return '—';
    return CATEGORY_LABELS[value as Category] ?? value;
  }
}
