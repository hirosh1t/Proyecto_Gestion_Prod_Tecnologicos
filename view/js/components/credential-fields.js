import { normalize } from '../core/text.js';
import { matching, minimumLength, notTaken, sameAs } from '../core/validators.js';

const EMAIL_PATTERN = /^[^@\s]+@[^@\s]+\.[^@\s]+$/;
const PASSWORD_LENGTH = 8;

export function emailField({ name = 'correo', taken = () => [], takenMessage } = {}) {
    const format = matching(EMAIL_PATTERN, 'Escriba un correo válido. Ejemplo: nombre@dominio.com');
    const available = notTaken(taken, takenMessage, normalize);
    return {
        name,
        label: 'Correo',
        type: 'email',
        inputMode: 'email',
        maxLength: 100,
        placeholder: 'nombre@dominio.com',
        validate: (value) => format(value) ?? available(value),
    };
}

export const newPasswordFields = () => [
    {
        name: 'clave',
        label: 'Contraseña',
        type: 'password',
        autocomplete: 'new-password',
        help: `Mínimo ${PASSWORD_LENGTH} caracteres.`,
        validate: minimumLength(PASSWORD_LENGTH),
    },
    {
        name: 'confirmacion',
        label: 'Repita la contraseña',
        type: 'password',
        autocomplete: 'new-password',
        validate: sameAs('clave', 'Las contraseñas no coinciden.'),
    },
];
