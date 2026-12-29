import { z } from 'zod';

const COMPANY_NAME_ERROR = 'Company name must be between 3 and 255 characters';
const ADDRESS_ERROR = 'Address must be between 5 and 255 characters';
const EMAIL_ERROR = 'Please enter a valid email address (for example, info@example.com)';
const PHONE_ERROR = 'Phone number must be between 3 and 16 characters';

export const operatorCreateSchema = z.object({
  companyName: z
    .string()
    .refine((value) => value.trim().length > 0, COMPANY_NAME_ERROR)
    .min(3, COMPANY_NAME_ERROR)
    .max(255, COMPANY_NAME_ERROR),
  address: z
    .string()
    .refine((value) => value.trim().length > 0, ADDRESS_ERROR)
    .min(5, ADDRESS_ERROR)
    .max(255, ADDRESS_ERROR),
  email: z
    .string()
    .refine((value) => value.trim().length > 0, EMAIL_ERROR)
    .pipe(z.email(EMAIL_ERROR)),
  phone: z
    .string()
    .refine((value) => value.trim().length > 0, PHONE_ERROR)
    .min(3, PHONE_ERROR)
    .max(16, PHONE_ERROR),
});

export type OperatorCreateFormValues = z.infer<typeof operatorCreateSchema>;
