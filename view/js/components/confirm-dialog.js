import { el } from '../core/dom.js';
import { button } from './button.js';
import { openModal } from './modal.js';

export function confirmDialog({ title, message, confirmLabel, cancelLabel, iconName, variant = 'danger' }) {
    let accepted = false;
    const cancel = button({ label: cancelLabel, variant: 'outline-secondary', 'data-bs-dismiss': 'modal' });
    const accept = button({
        label: confirmLabel,
        iconName,
        variant,
        onClick: () => {
            accepted = true;
            modal.close();
        },
    });
    const modal = openModal({
        title,
        body: el('p', { class: 'mb-0' }, message),
        footer: el('div', { class: 'pie-acciones' }, cancel, accept),
        initialFocus: () => cancel,
    });
    return modal.closed.then(() => accepted);
}
