import { normalize } from '../core/text.js';
import { matching, notTaken } from '../core/validators.js';
import { emailField, newPasswordFields } from './credential-fields.js';

export const DUPLICATE_CUSTOMER = 'El correo o documento ingresado ya se encuentra registrado';

const DOCUMENT_TYPES = [
    { value: 'DNI', label: 'DNI', pattern: /^\d{8}$/, hint: 'El DNI tiene 8 dígitos.' },
    { value: 'RUC', label: 'RUC', pattern: /^\d{11}$/, hint: 'El RUC tiene 11 dígitos.' },
    {
        value: 'CE',
        label: 'Carné de extranjería',
        pattern: /^[A-Za-z0-9]{9,12}$/,
        hint: 'El carné de extranjería tiene de 9 a 12 letras o números.',
    },
    {
        value: 'PASAPORTE',
        label: 'Pasaporte',
        pattern: /^[A-Za-z0-9]{6,12}$/,
        hint: 'El pasaporte tiene de 6 a 12 letras o números.',
    },
];

export const nameField = (value) => ({
    name: 'nombre',
    label: 'Nombres y apellidos',
    maxLength: 100,
    autocomplete: 'name',
    wide: true,
    value,
});

export const phoneField = (value) => ({
    name: 'telefono',
    label: 'Teléfono',
    type: 'tel',
    inputMode: 'tel',
    maxLength: 20,
    value,
    validate: matching(/^[0-9+() -]{6,20}$/, 'Escriba de 6 a 20 dígitos.'),
});

export function customerFields({ takenDocuments = () => [], takenEmails = () => [] } = {}) {
    const available = notTaken(takenDocuments, DUPLICATE_CUSTOMER, normalize);
    return [
        { name: 'tipoDocumento', label: 'Tipo de documento', type: 'select', options: DOCUMENT_TYPES },
        {
            name: 'documento',
            label: 'Número de documento',
            maxLength: 12,
            validate: (value, values) => {
                const type = DOCUMENT_TYPES.find((candidate) => candidate.value === values.tipoDocumento);
                if (type && !type.pattern.test(value.trim())) {
                    return type.hint;
                }
                return available(value);
            },
        },
        nameField(),
        emailField({ name: 'email', taken: takenEmails, takenMessage: DUPLICATE_CUSTOMER }),
        phoneField(),
        ...newPasswordFields(),
    ];
}

export function customerErrorField(message) {
    if (message === DUPLICATE_CUSTOMER) {
        return null;
    }
    const matches = [
        [/contraseña/i, 'clave'],
        [/teléfono/i, 'telefono'],
        [/correo/i, 'email'],
        [/^El (DNI|RUC|carné|pasaporte)/, 'documento'],
        [/nombre/i, 'nombre'],
    ];
    return matches.find(([pattern]) => pattern.test(message))?.[1] ?? null;
}
