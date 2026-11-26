import { el } from '../core/dom.js';
import { icon } from './icon.js';

class AppAlerts extends HTMLElement {
    connectedCallback() {
        this.className = 'toast-container position-fixed bottom-0 end-0 p-3';
    }

    show({ message, tone, iconName, action, delay }) {
        const toast = el('div', {
            class: `toast toast-${tone} border-0`,
            role: tone === 'danger' ? 'alert' : 'status',
            'aria-atomic': 'true',
        });
        const options = delay ? { delay } : { autohide: false };
        const instance = () => bootstrap.Toast.getOrCreateInstance(toast, options);
        toast.append(el('div', { class: 'd-flex align-items-center' },
            el('div', { class: 'toast-body flex-grow-1' }, icon(iconName), el('span', {}, message)),
            action && el('button', {
                type: 'button',
                class: 'btn btn-link',
                onClick: () => {
                    instance().hide();
                    action.run();
                },
            }, action.label),
            el('button', {
                type: 'button',
                class: 'btn-close btn-close-white mx-2',
                'data-bs-dismiss': 'toast',
                'aria-label': 'Cerrar aviso',
            })));
        toast.addEventListener('hidden.bs.toast', () => toast.remove());
        this.append(toast);
        instance().show();
    }

    clear() {
        this.replaceChildren();
    }
}

customElements.define('app-alerts', AppAlerts);

const alerts = () => document.querySelector('app-alerts');

export const notifySuccess = (message, action) => alerts().show({
    message,
    action,
    tone: 'success',
    iconName: 'check-circle-fill',
    delay: action ? 10000 : 5000,
});

export const notifyInfo = (message) => alerts().show({
    message,
    tone: 'info',
    iconName: 'info-circle-fill',
    delay: 6000,
});

export const notifyError = (error) => alerts().show({
    message: error.message,
    tone: 'danger',
    iconName: 'exclamation-triangle-fill',
});

export const clearAlerts = () => alerts().clear();
