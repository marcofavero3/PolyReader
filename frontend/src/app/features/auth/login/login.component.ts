import { Component, ChangeDetectionStrategy, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthFacade } from '../../../application/auth.facade';

@Component({
  selector: 'app-login',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <div class="min-h-screen bg-bg-base flex items-center justify-center p-4">
      <div class="w-full max-w-md">

        <!-- Logo -->
        <div class="text-center mb-8">
          <div class="inline-flex items-center gap-2 mb-4">
            <div class="w-8 h-8 rounded-lg bg-gradient-brand flex items-center justify-center">
              <span class="text-white font-bold text-sm">P</span>
            </div>
            <span class="text-xl font-bold text-gradient-brand">PolyReader</span>
          </div>
          <h1 class="text-2xl font-bold text-text-primary">Entrar na conta</h1>
          <p class="text-text-muted text-sm mt-1">Acompanhe os melhores traders do Polymarket</p>
        </div>

        <!-- Card -->
        <div class="card-elevated p-6 rounded-xl border border-bg-border">

          <!-- Erro global da API -->
          @if (apiError()) {
            <div class="mb-4 p-3 bg-loss/10 border border-loss/30 rounded-lg flex items-start gap-2">
              <svg class="w-4 h-4 text-loss mt-0.5 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/>
              </svg>
              <p class="text-loss text-sm">{{ apiError() }}</p>
            </div>
          }

          <form [formGroup]="form" (ngSubmit)="onSubmit()" novalidate>

            <!-- Email -->
            <div class="mb-4">
              <label for="email" class="input-label">Email</label>
              <input
                id="email"
                type="email"
                formControlName="email"
                class="input"
                [class.input-error]="emailError"
                placeholder="seu@email.com"
                autocomplete="email"
                aria-required="true"
                [attr.aria-invalid]="!!emailError"
                [attr.aria-describedby]="emailError ? 'email-error' : null"
              />
              @if (emailError) {
                <p id="email-error" class="input-error-msg" role="alert">
                  <svg class="w-3 h-3" fill="currentColor" viewBox="0 0 20 20" aria-hidden="true">
                    <path fill-rule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z" clip-rule="evenodd"/>
                  </svg>
                  {{ emailError }}
                </p>
              }
            </div>

            <!-- Senha -->
            <div class="mb-6">
              <label for="password" class="input-label">Senha</label>
              <input
                id="password"
                type="password"
                formControlName="password"
                class="input"
                [class.input-error]="passwordError"
                placeholder="••••••••"
                autocomplete="current-password"
                aria-required="true"
                [attr.aria-invalid]="!!passwordError"
                [attr.aria-describedby]="passwordError ? 'password-error' : null"
              />
              @if (passwordError) {
                <p id="password-error" class="input-error-msg" role="alert">
                  <svg class="w-3 h-3" fill="currentColor" viewBox="0 0 20 20" aria-hidden="true">
                    <path fill-rule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z" clip-rule="evenodd"/>
                  </svg>
                  {{ passwordError }}
                </p>
              }
            </div>

            <!-- Submit -->
            <button
              type="submit"
              class="btn-primary w-full flex items-center justify-center gap-2"
              [disabled]="isLoading()"
              aria-label="Entrar"
            >
              @if (isLoading()) {
                <svg class="w-4 h-4 animate-spin" fill="none" viewBox="0 0 24 24" aria-hidden="true">
                  <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
                  <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/>
                </svg>
                Entrando...
              } @else {
                Entrar
              }
            </button>

          </form>

          <p class="text-center text-text-muted text-sm mt-5">
            Ainda não tem conta?
            <a routerLink="/auth/register" class="text-brand hover:text-brand-hover font-medium ml-1">
              Cadastre-se
            </a>
          </p>
        </div>
      </div>
    </div>
  `,
})
export class LoginComponent {
  private readonly authFacade = inject(AuthFacade);

  readonly isLoading = this.authFacade.isLoading;
  readonly apiError  = signal<string | null>(null);

  readonly form = new FormGroup({
    email: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.email],
    }),
    password: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.minLength(8)],
    }),
  });

  get emailError(): string | null {
    const ctrl = this.form.controls.email;
    if (!ctrl.touched) return null;
    if (ctrl.hasError('required')) return 'Email obrigatório';
    if (ctrl.hasError('email'))    return 'Email inválido';
    return null;
  }

  get passwordError(): string | null {
    const ctrl = this.form.controls.password;
    if (!ctrl.touched) return null;
    if (ctrl.hasError('required'))   return 'Senha obrigatória';
    if (ctrl.hasError('minlength'))  return 'Senha deve ter pelo menos 8 caracteres';
    return null;
  }

  onSubmit(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;

    this.apiError.set(null);

    this.authFacade.login(this.form.getRawValue()).subscribe({
      error: err => {
        const body = err?.error as { message?: string } | null;
        this.apiError.set(body?.message ?? 'Email ou senha incorretos.');
      },
    });
  }
}
