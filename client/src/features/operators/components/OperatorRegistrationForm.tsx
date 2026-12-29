import { zodResolver } from '@hookform/resolvers/zod';
import {
  AlertCircle,
  Building2,
  CheckCircle2,
  Info,
  Loader2,
  RotateCcw,
  UserPlus,
} from 'lucide-react';
import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { getApiErrorMessage, isApiError } from '../../../lib/api-error';
import { useCreateOperatorMutation } from '../mutations';
import { operatorCreateSchema, type OperatorCreateFormValues } from '../schemas';

const EMPTY_VALUES: OperatorCreateFormValues = {
  companyName: '',
  address: '',
  email: '',
  phone: '',
};

type FormFieldName = keyof OperatorCreateFormValues;

interface FieldConfig {
  name: FormFieldName;
  id: string;
  label: string;
  guidance: string;
  placeholder: string;
  type: 'text' | 'email' | 'tel';
  autoComplete: string;
}

const FIELDS: FieldConfig[] = [
  {
    name: 'companyName',
    id: 'operator-company-name',
    label: 'Company Name',
    guidance: 'Required · 3–255 characters',
    placeholder: 'Open Grid Europe GmbH',
    type: 'text',
    autoComplete: 'organization',
  },
  {
    name: 'address',
    id: 'operator-address',
    label: 'Postal Address',
    guidance: 'Required · 5–255 characters',
    placeholder: 'Kallenbergstraße 5, 45141 Essen, Germany',
    type: 'text',
    autoComplete: 'street-address',
  },
  {
    name: 'email',
    id: 'operator-email',
    label: 'Contact Email',
    guidance: 'Required · email format',
    placeholder: 'dispatch@open-grid-europe.com',
    type: 'email',
    autoComplete: 'email',
  },
  {
    name: 'phone',
    id: 'operator-phone',
    label: 'Phone Number',
    guidance: 'Required · 3–16 characters',
    placeholder: '+49 201 8561',
    type: 'tel',
    autoComplete: 'tel',
  },
];

function inferFieldFromValidationMessage(message: string): FormFieldName | null {
  const normalized = message.toLowerCase();
  if (normalized.includes('company name')) return 'companyName';
  if (normalized.includes('email')) return 'email';
  if (normalized.includes('phone')) return 'phone';
  if (normalized.includes('address')) return 'address';
  return null;
}

export function OperatorRegistrationForm() {
  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [formError, setFormError] = useState<{ title: string; message: string } | null>(null);

  const createOperatorMutation = useCreateOperatorMutation();

  const {
    register,
    handleSubmit,
    reset,
    setError,
    formState: { errors },
  } = useForm<OperatorCreateFormValues>({
    resolver: zodResolver(operatorCreateSchema),
    defaultValues: EMPTY_VALUES,
    mode: 'onSubmit',
    reValidateMode: 'onChange',
  });

  const isSubmitting = createOperatorMutation.isPending;

  const onSubmit = async (values: OperatorCreateFormValues) => {
    if (isSubmitting) {
      return;
    }

    setSuccessMessage(null);
    setFormError(null);

    try {
      const created = await createOperatorMutation.mutateAsync(values);
      reset(EMPTY_VALUES);
      setSuccessMessage(`Operator "${created.companyName}" has been registered.`);
    } catch (error) {
      const message = getApiErrorMessage(
        error,
        'Unable to register operator right now. Your input has been preserved — please try again.',
      );

      if (isApiError(error) && error.isConflict) {
        setFormError({
          title: 'Registration conflict (409)',
          message,
        });
        return;
      }

      if (isApiError(error) && error.isValidationError) {
        const matchedField = inferFieldFromValidationMessage(message);
        if (matchedField) {
          setError(matchedField, { type: 'server', message });
          return;
        }
        setFormError({
          title: 'Validation error (400)',
          message,
        });
        return;
      }

      setFormError({
        title: 'Registration failed',
        message,
      });
    }
  };

  const handleClearForm = () => {
    if (isSubmitting) {
      return;
    }
    reset(EMPTY_VALUES);
    setSuccessMessage(null);
    setFormError(null);
    createOperatorMutation.reset();
  };

  return (
    <section
      aria-labelledby="register-operator-heading"
      className="overflow-hidden rounded-xl border border-line bg-white shadow-xs"
    >
      <div className="flex items-center gap-2.5 border-b border-line/60 bg-page/70 px-5 py-3.5 sm:px-6">
        <span className="flex h-7 w-7 shrink-0 items-center justify-center rounded-md bg-ice text-brand">
          <Building2 className="h-4 w-4" aria-hidden="true" />
        </span>
        <span className="text-sm font-semibold text-ink">Register New Operator</span>
      </div>

      <div className="p-5 sm:p-6">
        <h2
          id="register-operator-heading"
          className="text-xl font-semibold tracking-tight text-ink"
        >
          Register Operator Company
        </h2>
        <p className="mt-1 text-sm text-neutral-grey">
          Add a certified network operator to the platform directory
        </p>

        <form noValidate onSubmit={handleSubmit(onSubmit)} className="mt-5 space-y-4">
          {FIELDS.map((field) => {
            const fieldError = errors[field.name]?.message;
            const errorId = `${field.id}-error`;
            const guidanceId = `${field.id}-guidance`;
            const describedBy = fieldError ? `${guidanceId} ${errorId}` : guidanceId;

            return (
              <div key={field.name}>
                <div className="flex flex-wrap items-baseline justify-between gap-x-2 gap-y-0.5">
                  <label htmlFor={field.id} className="text-sm font-medium text-ink">
                    {field.label}{' '}
                    <span className="text-red-600" aria-hidden="true">
                      *
                    </span>
                  </label>
                  <span id={guidanceId} className="text-xs text-cool-slate">
                    {field.guidance}
                  </span>
                </div>
                <input
                  id={field.id}
                  type={field.type}
                  autoComplete={field.autoComplete}
                  placeholder={field.placeholder}
                  aria-required="true"
                  aria-invalid={fieldError ? 'true' : undefined}
                  aria-describedby={describedBy}
                  disabled={isSubmitting}
                  {...register(field.name)}
                  className={[
                    'mt-1.5 block w-full rounded-lg border bg-white px-3.5 py-2.5 text-sm text-ink placeholder:text-slate-blue transition-colors focus-visible:outline-2 focus-visible:outline-offset-0 disabled:cursor-not-allowed disabled:bg-page disabled:text-neutral-grey',
                    fieldError
                      ? 'border-red-500 focus-visible:outline-red-500'
                      : 'border-line hover:border-slate-blue focus-visible:border-brand focus-visible:outline-brand',
                  ].join(' ')}
                />
                {fieldError ? (
                  <p id={errorId} role="alert" className="mt-1.5 text-xs font-medium text-red-700">
                    {fieldError}
                  </p>
                ) : null}
              </div>
            );
          })}

          <div
            role="note"
            className="flex items-start gap-2.5 rounded-lg border border-ice bg-ice/35 px-3.5 py-2.5 text-xs text-navy"
          >
            <Info className="mt-0.5 h-4 w-4 shrink-0 text-brand" aria-hidden="true" />
            <span>
              Duplicate email and other conflict checks (409) are enforced by the server on submit.
            </span>
          </div>

          {successMessage ? (
            <div
              role="status"
              aria-live="polite"
              className="flex items-start gap-2.5 rounded-lg border border-emerald-200 bg-emerald-50 px-3.5 py-2.5 text-sm text-emerald-900"
            >
              <CheckCircle2
                className="mt-0.5 h-4 w-4 shrink-0 text-emerald-600"
                aria-hidden="true"
              />
              <span>{successMessage}</span>
            </div>
          ) : null}

          {formError ? (
            <div
              role="alert"
              className="flex items-start gap-2.5 rounded-lg border border-red-200 bg-red-50 px-3.5 py-2.5 text-sm text-red-900"
            >
              <AlertCircle className="mt-0.5 h-4 w-4 shrink-0 text-red-600" aria-hidden="true" />
              <div className="min-w-0">
                <p className="font-medium">{formError.title}</p>
                <p className="mt-0.5 text-xs text-red-800">{formError.message}</p>
              </div>
            </div>
          ) : null}

          <div className="flex flex-wrap items-center gap-3 pt-1">
            <button
              type="submit"
              disabled={isSubmitting}
              className="inline-flex flex-1 items-center justify-center gap-2 rounded-lg bg-brand px-4 py-2.5 text-sm font-medium text-white transition-colors hover:bg-brand-hover focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand disabled:cursor-not-allowed disabled:opacity-70"
            >
              {isSubmitting ? (
                <>
                  <Loader2 className="h-4 w-4 animate-spin" aria-hidden="true" />
                  Registering...
                </>
              ) : (
                <>
                  <UserPlus className="h-4 w-4" aria-hidden="true" />
                  Register Operator
                </>
              )}
            </button>

            <button
              type="button"
              disabled={isSubmitting}
              onClick={handleClearForm}
              className="inline-flex items-center justify-center gap-1.5 rounded-lg border border-line bg-white px-4 py-2.5 text-sm font-medium text-ink transition-colors hover:border-brand hover:text-brand focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand disabled:cursor-not-allowed disabled:opacity-60"
            >
              <RotateCcw className="h-4 w-4" aria-hidden="true" />
              Clear Form
            </button>
          </div>
        </form>
      </div>
    </section>
  );
}
