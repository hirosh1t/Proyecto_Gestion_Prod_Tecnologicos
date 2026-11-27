import { addToCartButton, canShop } from '../../components/add-to-cart.js';
import { icon } from '../../components/icon.js';
import { productImage, stockBadge } from '../../components/product-view.js';
import { emptyState } from '../../components/states.js';
import { api } from '../../core/api.js';
import { catalogUrl } from '../../core/catalog-memory.js';
import { el } from '../../core/dom.js';
import { money } from '../../core/format.js';

const SPECIFICATION = /^([^:]{1,60}):\s*(.+)$/;

const backLink = () => el('a', { class: 'volver', href: catalogUrl() },
    icon('arrow-left'), el('span', {}, 'Volver al catálogo'));

const specificationSheet = (text) => el('dl', { class: 'ficha' },
    text.split(/\r?\n/).map((line) => line.trim()).filter(Boolean).map((line) => {
        const match = SPECIFICATION.exec(line);
        return match
            ? el('div', { class: 'ficha-fila' }, el('dt', {}, match[1]), el('dd', {}, match[2]))
            : el('div', { class: 'ficha-fila ficha-libre' }, el('dd', {}, line));
    }));

function purchaseForm(session, product) {
    const quantity = el('input', {
        type: 'number',
        class: 'form-control cantidad',
        id: 'cantidad-compra',
        name: 'cantidad',
        min: 1,
        step: 1,
        inputmode: 'numeric',
        value: 1,
        disabled: product.stock <= 0,
    });
    const { control, add } = addToCartButton({
        session,
        product,
        quantity: () => Number(quantity.value),
        type: 'submit',
    });
    return el('form', { class: 'comprar', novalidate: true, onSubmit: add },
        el('div', {}, el('label', { for: 'cantidad-compra' }, 'Cantidad'), quantity),
        control);
}

export async function productPage({ params, session }) {
    let product;
    try {
        product = await api.getProductSheet(decodeURIComponent(params.codigo));
    } catch (error) {
        if (error.status !== 404) {
            throw error;
        }
        return el('div', { class: 'pagina' },
            el('div', { class: 'panel' }, emptyState({
                iconName: 'box-seam',
                title: 'Producto no disponible',
                message: 'Es posible que se haya retirado del catálogo.',
                action: el('a', { class: 'btn btn-primary', href: catalogUrl() }, 'Volver al catálogo'),
            })));
    }

    return el('article', { class: 'pagina' },
        backLink(),
        el('div', { class: 'detalle' },
            productImage(product, 'detalle-imagen'),
            el('div', { class: 'detalle-resumen' },
                el('span', { class: 'producto-categoria' }, product.categoria),
                el('h1', { tabindex: '-1' }, product.nombre),
                el('p', { class: 'dato' }, `Código SKU: ${product.codigo}`),
                el('p', { class: 'precio precio-grande' }, money(product.precio)),
                el('div', { class: 'etiquetas' }, stockBadge(product.stock)),
                canShop(session) && purchaseForm(session, product))),
        el('section', { class: 'panel panel-cuerpo', 'aria-labelledby': 'titulo-ficha' },
            el('h2', { id: 'titulo-ficha', class: 'h5' }, 'Ficha técnica'),
            specificationSheet(product.especificacion)));
}
