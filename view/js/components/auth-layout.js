import { el } from '../core/dom.js';
import { createForm } from './app-form.js';
import { brand } from './app-sidebar.js';
import { button } from './button.js';
import { icon } from './icon.js';

const FEATURES = [
    ['grid', 'Explore el catálogo y revise la ficha técnica de cada producto.'],
    ['person-check', 'Mantenga al día sus datos y su dirección de entrega.'],
    ['shield-check', 'Sesiones protegidas que vencen a las 8 horas.'],
];

export function authLayout({
    title, description, notice, fields, submitLabel, iconName, busyLabel, onSubmit, footnote, errorField, columns,
    result,
}) {
    const submitButton = button({ label: submitLabel, iconName, type: 'submit', class: 'btn btn-primary w-100' });
    const form = createForm({ fields, submitButton, busyLabel, onSubmit, errorField, columns });
    form.form.append(submitButton);

    return el('div', { class: 'acceso' },
        el('div', { class: 'acceso-marco' },
            el('aside', { class: 'acceso-presentacion' },
                brand(),
                el('h2', {}, 'Su tienda de tecnología, organizada.'),
                el('ul', {}, FEATURES.map(([name, text]) => el('li', {}, icon(name), el('span', {}, text))))),
            el('section', { class: 'acceso-formulario' },
                el('h1', { tabindex: '-1' }, title),
                el('p', { class: 'text-body-secondary mb-4' }, description),
                notice && el('div', { class: 'aviso-descarte mb-4', role: 'status' }, notice),
                form,
                result,
                el('p', { class: 'nota mt-3' }, footnote))));
}
