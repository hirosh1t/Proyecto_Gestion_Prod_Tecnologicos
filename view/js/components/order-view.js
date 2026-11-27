import { el } from '../core/dom.js';
import { money } from '../core/format.js';
import { icon } from './icon.js';

const COLUMNS = ['Producto', 'Precio unitario', 'Cantidad', 'Subtotal'];

export const amounts = ({ base, igv, total }) => el('dl', { class: 'montos' },
    [['Base imponible', base], ['IGV (18 %)', igv], ['Total', total]].map(([term, value]) =>
        el('div', { class: term === 'Total' && 'montos-total' },
            el('dt', {}, term),
            el('dd', {}, money(value)))));

export const paymentBadge = (status) => el('span', { class: 'etiqueta etiqueta-destacada' },
    icon('check-circle'), status);

export const orderLines = (lines, caption) => el('table', { class: 'tabla' },
    el('caption', { class: 'visually-hidden' }, caption),
    el('thead', {}, el('tr', {}, COLUMNS.map((title) => el('th', { scope: 'col' }, title)))),
    el('tbody', {}, lines.map((line) => el('tr', {},
        [
            [el('strong', {}, line.nombre), el('small', { class: 'nota dato' }, line.codigo)],
            money(line.precioUnitario),
            line.cantidad,
            money(line.subtotal),
        ].map((value, index) => el('td', { 'data-label': COLUMNS[index] }, el('div', {}, value)))))));
