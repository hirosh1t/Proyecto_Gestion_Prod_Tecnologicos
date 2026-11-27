import { el } from '../core/dom.js';
import { money } from '../core/format.js';
import { icon } from './icon.js';

export const productImage = ({ imagen, nombre }, className = 'producto-imagen') => imagen
    ? el('img', { class: className, src: `/${imagen}`, alt: nombre, loading: 'lazy' })
    : el('div', { class: `${className} sin-imagen`, role: 'img', 'aria-label': `${nombre}: sin imagen` },
        icon('image'));

export const stockBadge = (stock) => stock > 0
    ? el('span', { class: 'etiqueta etiqueta-destacada' }, icon('check-circle'), `En stock: ${stock}`)
    : el('span', { class: 'etiqueta etiqueta-agotado' }, icon('dash-circle'), 'Agotado');

export const productCard = (product, action) => el('article', { class: 'producto' },
    el('a', { class: 'producto-enlace', href: `/productos/${encodeURIComponent(product.codigo)}` },
        productImage(product),
        el('div', { class: 'producto-cuerpo' },
            el('span', { class: 'producto-categoria' }, product.categoria),
            el('h2', {}, product.nombre),
            el('span', { class: 'producto-codigo dato' }, product.codigo),
            el('div', { class: 'producto-pie' },
                el('strong', { class: 'precio' }, money(product.precio)),
                stockBadge(product.stock)))),
    action && el('div', { class: 'producto-accion' }, action));
