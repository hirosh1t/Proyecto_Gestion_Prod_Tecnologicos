import { notifySuccess } from '../../components/app-alerts.js';
import { authLayout } from '../../components/auth-layout.js';
import { emailField, newPasswordFields } from '../../components/credential-fields.js';
import { api } from '../../core/api.js';
import { navigate } from '../../core/router.js';

export const setupPage = () => authLayout({
    title: 'Configuración inicial',
    description: 'Cree la cuenta administradora. Solo se hace una vez.',
    fields: [emailField(), ...newPasswordFields()],
    submitLabel: 'Crear administrador',
    iconName: 'person-check',
    busyLabel: 'Creando…',
    footnote: 'Guarde la contraseña en un lugar seguro: la aplicación no permite recuperarla.',
    onSubmit: async ({ correo, clave }) => {
        await api.createAdmin({ correo, clave });
        notifySuccess('Administrador creado. Ya puede iniciar sesión.');
        navigate('/ingresar');
    },
});
