import { Pipe, PipeTransform } from '@angular/core';

/**
 * Abrevia endereços de carteira:
 * "0x506823456789abcd6839" → "0x5068…6839"
 */
@Pipe({ name: 'walletShort', standalone: true, pure: true })
export class WalletShortPipe implements PipeTransform {
  transform(wallet: string | null | undefined, startChars = 6, endChars = 4): string {
    if (!wallet) return '—';
    if (wallet.length <= startChars + endChars + 1) return wallet;

    return `${wallet.substring(0, startChars)}…${wallet.substring(wallet.length - endChars)}`;
  }
}
