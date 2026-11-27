import { authLayout } from '../../components/auth-layout.js';
import { emailField } from '../../components/credential-fields.js';
import { api } from '../../core/api.js';
import { el } from '../../core/dom.js';

export function recoveryPage() {
    const result = el('p', { class: 'aviso-exito mt-3', role: 'status' });

    return authLayout({
        title: 'Recuperar contraseña',
        description: 'Escriba el correo de su cuenta y le enviaremos un enlace.',
        fields: [{ ...emailField(), autocomplete: 'username' }],
        submitLabel: 'Enviar enlace',
        iconName: 'envelope',
        busyLabel: 'Enviando…',
        result,
        footnote: el('a', { href: '/ingresar' }, 'Volver a iniciar sesión'),
        onSubmit: async ({ correo }) => {
            result.textContent = '';
            await api.requestRecovery(correo);
            result.textContent = 'Si el correo está registrado, recibirá un enlace para restablecer su contraseña. '
                + 'El enlace vence en 30 minutos.';
        },
    });
}
