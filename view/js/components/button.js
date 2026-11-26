import { el } from '../core/dom.js';
import { icon } from './icon.js';

export function button({ label, iconName, variant = 'primary', type = 'button', small = false, ...attributes }) {
    return el('button', { type, class: `btn btn-${variant}${small ? ' btn-sm' : ''}`, ...attributes },
        iconName && icon(iconName),
        el('span', {}, label));
}

export function setBusy(control, busy, busyLabel = 'Procesando…') {
    if (busy) {
        control.originalContent = [...control.childNodes];
        control.replaceChildren(
            el('span', { class: 'spinner-border spinner-border-sm', 'aria-hidden': 'true' }),
            el('span', {}, busyLabel));
    } else if (control.originalContent) {
        control.replaceChildren(...control.originalContent);
    }
    control.disabled = busy;
}
