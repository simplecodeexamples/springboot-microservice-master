import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

export function differentAccountsValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const from = control.get('fromAccountId')?.value;
    const to = control.get('toAccountId')?.value;
    if (from != null && to != null && Number(from) === Number(to)) {
      return { sameAccount: true };
    }
    return null;
  };
}

export function positiveAmountValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const amount = Number(control.get('amount')?.value);
    if (Number.isNaN(amount) || amount <= 0) {
      return { positiveAmount: true };
    }
    return null;
  };
}
