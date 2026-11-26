import { notifySuccess } from '../../components/app-alerts.js';
import { authLayout } from '../../components/auth-layout.js';
import { customerErrorField, customerFields } from '../../components/customer-fields.js';
import { api } from '../../core/api.js';
import { el } from '../../core/dom.js';
import { navigate } from '../../core/router.js';

export const registerPage = () => authLayout({
    title: 'Crear cuenta',
    description: 'Todos los campos son obligatorios.',
    fields: customerFields(),
    columns: true,
    errorField: customerErrorField,
    submitLabel: 'Registrarse',
    iconName: 'person-check',
    busyLabel: 'Creando su cuenta…',
    footnote: ['¿Ya tiene cuenta? ', el('a', { href: '/ingresar' }, 'Iniciar sesión')],
    onSubmit: async ({ confirmacion, ...customer }) => {
        await api.register(customer);
        notifySuccess('Cuenta creada correctamente. Ya puede iniciar sesión.');
        navigate('/ingresar');
    },
});
