import { el } from '../core/dom.js';
import { button } from './button.js';
import { icon } from './icon.js';

export const page = ({ title, description, action, stats, content }) => el('div', { class: 'pagina' },
    el('header', { class: 'encabezado' },
        el('div', {},
            el('h1', { tabindex: '-1' }, title),
            el('p', {}, description)),
        action && button({
            label: action.label,
            iconName: action.iconName,
            'data-shortcut': 'new',
            'aria-keyshortcuts': 'n',
            title: `${action.label} (tecla N)`,
            onClick: action.run,
        })),
    stats && el('div', { class: 'indicadores' }, stats),
    content);

export function statCard({ iconName, label }) {
    const value = el('strong', {}, '0');
    const element = el('div', { class: 'indicador' }, icon(iconName), el('div', {}, value, el('span', {}, label)));
    return {
        element,
        set(newValue) {
            value.textContent = newValue;
        },
    };
}
