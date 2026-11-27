import { notifySuccess } from '../../components/app-alerts.js';
import { authLayout } from '../../components/auth-layout.js';
import { newPasswordFields } from '../../components/credential-fields.js';
import { api } from '../../core/api.js';
import { el } from '../../core/dom.js';
import { sessionsClosed } from '../../core/events.js';
import { navigate } from '../../core/router.js';

const INCOMPLETE_LINK = 'El enlace está incompleto. Solicite uno nuevo.';

export function resetPage() {
    const token = location.hash.slice(1);
    const [password, confirmation] = newPasswordFields();

    return authLayout({
        title: 'Nueva contraseña',
        description: 'Escriba la contraseña que usará desde ahora.',
        notice: !token && INCOMPLETE_LINK,
        fields: [{ ...password, label: 'Nueva contraseña' }, confirmation],
        submitLabel: 'Guardar contraseña',
        iconName: 'shield-lock',
        busyLabel: 'Guardando…',
        footnote: el('a', { href: '/recuperar' }, 'Solicitar un enlace nuevo'),
        onSubmit: async ({ clave }) => {
            if (!token) {
                throw new Error(INCOMPLETE_LINK);
            }
            await api.resetPassword({ token, clave });
            sessionsClosed();
            notifySuccess('Contraseña actualizada. Inicie sesión con la nueva.');
            navigate('/ingresar');
        },
    });
}
