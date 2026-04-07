import { Component, ChangeDetectionStrategy, inject, signal, computed, OnInit } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators, AbstractControl, ValidationErrors } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthFacade } from '../../../application/auth.facade';

function passwordMatchValidator(control: AbstractControl): ValidationErrors | null {
  const password = control.get('password');
  const confirm  = control.get('confirmPassword');
  if (!password || !confirm) return null;
  return password.value !== confirm.value ? { passwordMismatch: true } : null;
}

@Component({
  selector: 'app-register',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <div class="min-h-screen bg-bg-base flex items-center justify-center p-4">
      <div class="w-full max-w-md">

        <div class="text-center mb-8">
          <div class="inline-flex items-center gap-2 mb-4">
            <div class="w-8 h-8 rounded-lg bg-gradient-brand flex items-center justify-center">
              <span class="text-white font-bold text-sm">P</span>
            </div>
            <span class="text-xl font-bold text-gradient-brand">PolyReader</span>
          </div>
          <h1 class="text-2xl font-bold text-text-primary">Criar conta</h1>
          <p class="text-text-muted text-sm mt-1">Comece a acompanhar o smart money hoje</p>
        </div>

        <div class="card-elevated p-6 rounded-xl border border-bg-border">

          @if (apiError()) {
            <div class="mb-4 p-3 bg-loss/10 border border-loss/30 rounded-lg flex items-start gap-2">
              <svg class="w-4 h-4 text-loss mt-0.5 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/>
              </svg>
              <p class="text-loss text-sm">{{ apiError() }}</p>
            </div>
          }

          <form [formGroup]="form" (ngSubmit)="onSubmit()" novalidate>

            <!-- Nome -->
            <div class="mb-4">
              <label for="displayName" class="input-label">Nome de exibição</label>
              <input
                id="displayName"
                type="text"
                formControlName="displayName"
                class="input"
                [class.input-error]="nameError"
                placeholder="Seu nome"
                autocomplete="name"
                aria-required="true"
              />
              @if (nameError) {
                <p class="input-error-msg" role="alert">{{ nameError }}</p>
              }
            </div>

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
              />
              @if (emailError) {
                <p class="input-error-msg" role="alert">{{ emailError }}</p>
              }
            </div>

            <!-- Senha -->
            <div class="mb-4">
              <label for="password" class="input-label">Senha</label>
              <input
                id="password"
                type="password"
                formControlName="password"
                class="input"
                [class.input-error]="passwordError"
                placeholder="••••••••"
                autocomplete="new-password"
                aria-required="true"
              />
              <!-- Requisitos de senha -->
              <div class="mt-2 space-y-1">
                @for (req of passwordRequirements(); track req.label) {
                  <div class="flex items-center gap-1.5 text-xs">
                    @if (req.met) {
                      <svg class="w-3 h-3 text-profit" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="3" d="M5 13l4 4L19 7"/>
                      </svg>
                    } @else {
                      <svg class="w-3 h-3 text-text-muted" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>
                      </svg>
                    }
                    <span [class.text-profit]="req.met" [class.text-text-muted]="!req.met">{{ req.label }}</span>
                  </div>
                }
              </div>
            </div>

            <!-- Confirmar Senha -->
            <div class="mb-6">
              <label for="confirmPassword" class="input-label">Confirmar senha</label>
              <input
                id="confirmPassword"
                type="password"
                formControlName="confirmPassword"
                class="input"
                [class.input-error]="confirmError"
                placeholder="••••••••"
                autocomplete="new-password"
                aria-required="true"
              />
              @if (confirmError) {
                <p class="input-error-msg" role="alert">{{ confirmError }}</p>
              }
            </div>

            <button
              type="submit"
              class="btn-primary w-full flex items-center justify-center gap-2"
              [disabled]="isLoading()"
              aria-label="Criar conta"
            >
              @if (isLoading()) {
                <svg class="w-4 h-4 animate-spin" fill="none" viewBox="0 0 24 24" aria-hidden="true">
                  <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
                  <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/>
                </svg>
                Criando conta...
              } @else {
                Criar conta
              }
            </button>
          </form>

          <p class="text-center text-text-muted text-sm mt-5">
            Já tem conta?
            <a routerLink="/auth/login" class="text-brand hover:text-brand-hover font-medium ml-1">
              Entrar
            </a>
          </p>
        </div>
      </div>
    </div>
  `,
})
export class RegisterComponent implements OnInit {
  private readonly authFacade = inject(AuthFacade);

  readonly isLoading = this.authFacade.isLoading;
  readonly apiError  = signal<string | null>(null);

  /** Bridge: FormControl value → Signal (para computed() reagir a keystrokes) */
  private readonly _pwd = signal('');

  readonly form = new FormGroup(
    {
      displayName: new FormControl('', {
        nonNullable: true,
        validators: [Validators.required, Validators.minLength(2)],
      }),
      email: new FormControl('', {
        nonNullable: true,
        validators: [Validators.required, Validators.email],
      }),
      password: new FormControl('', {
        nonNullable: true,
        validators: [Validators.required, Validators.minLength(8)],
      }),
      confirmPassword: new FormControl('', {
        nonNullable: true,
        validators: [Validators.required],
      }),
    },
    { validators: passwordMatchValidator }
  );

  readonly passwordRequirements = computed(() => {
    const pwd = this._pwd();
    return [
      { label: 'Mínimo 8 caracteres', met: pwd.length >= 8 },
      { label: 'Letra maiúscula',     met: /[A-Z]/.test(pwd) },
      { label: 'Letra minúscula',     met: /[a-z]/.test(pwd) },
      { label: 'Número',              met: /\d/.test(pwd) },
    ];
  });

  ngOnInit(): void {
    this.form.controls.password.valueChanges.subscribe(v => this._pwd.set(v));
  }

  get nameError(): string | null {
    const ctrl = this.form.controls.displayName;
    if (!ctrl.touched) return null;
    if (ctrl.hasError('required')) return 'Nome obrigatório';
    if (ctrl.hasError('minlength')) return 'Nome deve ter pelo menos 2 caracteres';
    return null;
  }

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
    if (ctrl.hasError('required'))  return 'Senha obrigatória';
    if (ctrl.hasError('minlength')) return 'Senha deve ter pelo menos 8 caracteres';
    return null;
  }

  get confirmError(): string | null {
    const ctrl = this.form.controls.confirmPassword;
    if (!ctrl.touched) return null;
    if (ctrl.hasError('required')) return 'Confirmação obrigatória';
    if (this.form.hasError('passwordMismatch')) return 'As senhas não coincidem';
    return null;
  }

  onSubmit(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;

    this.apiError.set(null);
    const { displayName, email, password } = this.form.getRawValue();

    this.authFacade.register({ displayName, email, password }).subscribe({
      error: err => {
        const body = err?.error as { message?: string } | null;
        this.apiError.set(body?.message ?? 'Erro ao criar conta. Tente novamente.');
      },
    });
  }
}
