import { el } from '../core/dom.js';
import { createForm } from './app-form.js';
import { button } from './button.js';
import { icon } from './icon.js';
import { openModal } from './modal.js';

export function openFormModal({
    title, subtitle, fields, submitLabel, iconName, onSubmit, errorField, columns, size, repeatable = true,
}) {
    const submitButton = button({ label: submitLabel, iconName, type: 'submit' });
    const cancel = button({ label: 'Cancelar', variant: 'outline-secondary', 'data-bs-dismiss': 'modal' });
    const addAnother = el('input', { type: 'checkbox', class: 'form-check-input mt-0' });
    const actions = el('div', { class: 'pie-acciones' }, cancel, submitButton);
    const options = el('label', { class: 'd-flex align-items-center gap-2' },
        addAnother,
        el('span', {}, 'Agregar otro al guardar'));

    const form = createForm({
        fields,
        submitButton,
        errorField,
        columns,
        busyLabel: 'Guardando…',
        onSubmit,
        onSuccess: () => {
            if (addAnother.checked) {
                form.reset();
            } else {
                modal.close();
            }
        },
    });

    const showFooter = (discarding) => {
        notice.hidden = !discarding;
        options.hidden = discarding || !repeatable;
        actions.hidden = discarding;
    };
    const keepEditing = button({
        label: 'Seguir editando',
        variant: 'outline-secondary',
        small: true,
        onClick: () => {
            showFooter(false);
            form.firstControl?.focus();
        },
    });
    const discard = button({ label: 'Descartar cambios', variant: 'danger', small: true, onClick: () => modal.close() });
    const notice = el('div', { class: 'aviso-descarte', role: 'alert' },
        el('span', {}, icon('exclamation-triangle'), ' Hay datos sin guardar.'),
        el('div', { class: 'pie-acciones' }, keepEditing, discard));
    showFooter(false);

    const modal = openModal({
        title,
        subtitle,
        size,
        body: form,
        footer: [options, actions, notice],
        initialFocus: () => form.firstControl,
        canClose: () => {
            if (form.busy) {
                return false;
            }
            if (!form.isDirty) {
                return true;
            }
            showFooter(true);
            keepEditing.focus();
            return false;
        },
    });

    const warnBeforeLeaving = (event) => {
        if (form.isDirty) {
            event.preventDefault();
        }
    };
    window.addEventListener('beforeunload', warnBeforeLeaving);
    modal.closed.then(() => window.removeEventListener('beforeunload', warnBeforeLeaving));
    return modal;
}
