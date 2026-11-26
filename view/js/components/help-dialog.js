import { el } from '../core/dom.js';
import { SHORTCUTS } from '../core/shortcuts.js';
import { button } from './button.js';
import { openModal } from './modal.js';

export function openHelpDialog({ title, steps }) {
    const close = button({ label: 'Entendido', 'data-bs-dismiss': 'modal' });
    openModal({
        title: `Ayuda: ${title}`,
        body: el('div', {},
            el('ul', { class: 'ayuda-lista' }, steps.map((step) => el('li', {}, step))),
            el('div', { class: 'atajos-escritorio' },
                el('h3', { class: 'h6 mt-4' }, 'Atajos de teclado'),
                el('dl', { class: 'atajos' },
                    SHORTCUTS.map(({ key, description }) => [
                        el('dt', {}, el('kbd', {}, key)),
                        el('dd', {}, description),
                    ]).flat()))),
        footer: el('div', { class: 'pie-acciones' }, close),
        initialFocus: () => close,
    });
}
