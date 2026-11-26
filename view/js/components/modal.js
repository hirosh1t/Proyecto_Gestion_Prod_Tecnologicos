import { el } from '../core/dom.js';

const openModals = new Set();
let sequence = 0;

export function openModal({ title, subtitle, body, footer, canClose = () => true, initialFocus, size }) {
    const opener = document.activeElement;
    const titleId = `modal-titulo-${++sequence}`;
    const element = el('div', { class: 'modal fade', tabindex: '-1', 'aria-labelledby': titleId },
        el('div', {
            class: `modal-dialog modal-dialog-centered modal-dialog-scrollable modal-fullscreen-sm-down${size ? ` modal-${size}` : ''}`,
        },
            el('div', { class: 'modal-content' },
                el('div', { class: 'modal-header' },
                    el('div', {},
                        el('h2', { id: titleId, class: 'modal-title' }, title),
                        subtitle && el('p', { class: 'modal-subtitulo' }, subtitle)),
                    el('button', {
                        type: 'button',
                        class: 'btn-close',
                        'data-bs-dismiss': 'modal',
                        'aria-label': 'Cerrar',
                    })),
                el('div', { class: 'modal-body' }, body),
                footer && el('div', { class: 'modal-footer' }, footer))));

    const instance = new bootstrap.Modal(element);
    let forced = false;
    let closeRequested = false;
    let resolveClosed;
    const closed = new Promise((resolve) => {
        resolveClosed = resolve;
    });

    const modal = {
        element,
        closed,
        close() {
            forced = true;
            closeRequested = true;
            instance.hide();
        },
        destroy() {
            element.classList.remove('fade');
            modal.close();
        },
    };

    element.addEventListener('hide.bs.modal', (event) => {
        if (!forced && !canClose()) {
            event.preventDefault();
            return;
        }
        document.activeElement?.blur();
    });
    element.addEventListener('shown.bs.modal', () => {
        if (closeRequested) {
            instance.hide();
        } else {
            initialFocus?.()?.focus();
        }
    });
    element.addEventListener('hidden.bs.modal', () => {
        openModals.delete(modal);
        instance.dispose();
        element.remove();
        const target = opener?.isConnected ? opener : document.querySelector('[data-shortcut="new"]');
        target?.focus();
        resolveClosed();
    });

    openModals.add(modal);
    document.body.append(element);
    instance.show();
    return modal;
}

export const closeAllModals = () => [...openModals].forEach((modal) => modal.destroy());
