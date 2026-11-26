import { el } from '../core/dom.js';
import { button } from './button.js';
import { icon } from './icon.js';

export const emptyState = ({ iconName, title, message, action }) => el('div', { class: 'estado' },
    icon(iconName),
    el('h2', {}, title),
    el('p', {}, message),
    action);

export const errorState = ({ message, onRetry }) => el('div', { class: 'pagina' },
    el('div', { class: 'panel', role: 'alert' },
        emptyState({
            iconName: 'wifi-off',
            title: 'No se pudo cargar la información',
            message,
            action: button({ label: 'Reintentar', iconName: 'arrow-clockwise', onClick: onRetry }),
        })));

export const loadingState = () => el('div', { class: 'pagina', 'aria-busy': 'true' },
    el('span', { class: 'visually-hidden', role: 'status' }, 'Cargando información…'),
    el('div', { class: 'esqueleto esqueleto-titulo' }),
    el('div', { class: 'indicadores' },
        el('div', { class: 'esqueleto esqueleto-indicador' }),
        el('div', { class: 'esqueleto esqueleto-indicador' })),
    el('div', { class: 'esqueleto esqueleto-tabla' }));
