import { authLayout } from '../../components/auth-layout.js';
import { api } from '../../core/api.js';
import { el } from '../../core/dom.js';
import { refreshApp } from '../../core/events.js';

export const loginPage = ({ notice }) => authLayout({
    title: 'Iniciar sesión',
    description: 'Ingrese con su correo y contraseña.',
    notice,
    fields: [
        { name: 'correo', label: 'Correo', type: 'email', inputMode: 'email', autocomplete: 'username' },
        { name: 'clave', label: 'Contraseña', type: 'password', autocomplete: 'current-password' },
    ],
    submitLabel: 'Iniciar Sesión',
    iconName: 'box-arrow-in-right',
    busyLabel: 'Verificando…',
    footnote: [
        el('a', { class: 'd-block mb-2', href: '/recuperar' }, '¿Olvidó su contraseña?'),
        '¿Aún no tiene cuenta? ',
        el('a', { href: '/registro' }, 'Crear cuenta'),
    ],
    onSubmit: async (credentials) => {
        await api.login(credentials);
        refreshApp();
    },
});
