import { notifySuccess } from '../../components/app-alerts.js';
import { createForm } from '../../components/app-form.js';
import { button } from '../../components/button.js';
import { nameField, phoneField } from '../../components/customer-fields.js';
import { api } from '../../core/api.js';
import { el } from '../../core/dom.js';
import { refreshApp } from '../../core/events.js';

export async function profilePage() {
    const profile = await api.getProfile();
    const submitButton = button({ label: 'Guardar cambios', iconName: 'check-lg', type: 'submit' });
    const form = createForm({
        fields: [
            nameField(profile.nombre),
            phoneField(profile.telefono),
            {
                name: 'direccion',
                label: 'Dirección de entrega',
                type: 'textarea',
                rows: 3,
                maxLength: 200,
                required: false,
                wide: true,
                value: profile.direccion,
                autocomplete: 'street-address',
                help: 'Calle, número, distrito y ciudad.',
            },
        ],
        submitButton,
        busyLabel: 'Guardando…',
        onSubmit: async (changes) => {
            await api.updateProfile(changes);
            form.markClean();
            notifySuccess('Perfil actualizado correctamente');
            refreshApp();
        },
    });
    form.form.append(submitButton);

    const detail = (term, value) => [el('dt', {}, term), el('dd', {}, value ?? 'Sin registrar')];

    return el('div', { class: 'pagina pagina-angosta' },
        el('header', { class: 'encabezado' },
            el('div', {},
                el('h1', { tabindex: '-1' }, 'Mi perfil'),
                el('p', {}, 'Mantenga sus datos al día para sus envíos.'))),
        el('section', { class: 'panel panel-cuerpo', 'aria-label': 'Datos de la cuenta' },
            el('dl', { class: 'datos-cuenta' },
                detail('Documento', [profile.tipoDocumento, profile.documento].filter(Boolean).join(' ')),
                detail('Correo', profile.email)),
            el('p', { class: 'nota' }, 'El documento y el correo identifican su cuenta y no se pueden cambiar.')),
        el('section', { class: 'panel panel-cuerpo', 'aria-label': 'Datos personales' }, form));
}
