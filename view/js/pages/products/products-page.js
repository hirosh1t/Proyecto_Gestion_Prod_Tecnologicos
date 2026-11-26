import { notifyError, notifyInfo, notifySuccess } from '../../components/app-alerts.js';
import { dataTable } from '../../components/app-data-table.js';
import { button } from '../../components/button.js';
import { confirmDialog } from '../../components/confirm-dialog.js';
import { icon } from '../../components/icon.js';
import { page, statCard } from '../../components/page.js';
import { productImage } from '../../components/product-view.js';
import { api } from '../../core/api.js';
import { el } from '../../core/dom.js';
import { money } from '../../core/format.js';
import { navigate } from '../../core/router.js';
import { plural } from '../../core/text.js';
import { openProductEdition, openProductRegistration, openStockAdjustment } from './product-forms.js';

const CRITICAL = 'Stock Crítico';

export async function productsPage() {
    let products = [];
    let categories = [];
    let onlyCritical = false;
    const total = statCard({ iconName: 'box-seam', label: 'Productos' });
    const active = statCard({ iconName: 'eye', label: 'Visibles en el catálogo' });
    const critical = statCard({ iconName: 'exclamation-triangle', label: 'Con stock crítico' });

    const alertText = el('span');
    const alertToggle = button({
        label: 'Ver solo estos',
        variant: 'outline-secondary',
        small: true,
        'aria-pressed': 'false',
        onClick: () => {
            onlyCritical = !onlyCritical;
            draw();
        },
    });
    const alert = el('div', { class: 'aviso-stock', role: 'status' },
        el('span', {}, icon('exclamation-triangle-fill'), ' ', alertText),
        alertToggle);

    function draw() {
        const criticalProducts = products.filter((product) => product.stockCritico);
        onlyCritical = onlyCritical && criticalProducts.length > 0;
        alert.hidden = criticalProducts.length === 0;
        alertText.textContent = `${CRITICAL}: ${plural(criticalProducts.length, 'producto')} con 5 unidades o menos.`;
        alertToggle.querySelector('span').textContent = onlyCritical ? 'Ver todos' : 'Ver solo estos';
        alertToggle.setAttribute('aria-pressed', String(onlyCritical));
        list.rows = onlyCritical ? criticalProducts : products;
        total.set(products.length);
        active.set(products.filter((product) => product.activo).length);
        critical.set(criticalProducts.length);
    }

    async function load() {
        [products, categories] = await Promise.all([api.getProducts(), api.getCategories()]);
        draw();
    }

    const reload = async (code) => {
        await load();
        list.reveal(code);
    };

    function openRegistration() {
        if (!categories.length) {
            notifyInfo('Primero cree una categoría para clasificar el producto.');
            navigate('/admin/categorias');
            return;
        }
        openProductRegistration({ categories, products, onSaved: reload });
    }

    async function setActive(product, activo, undoable = true) {
        try {
            await api.setProductActive(product.codigo, activo);
            await reload(product.codigo);
        } catch (error) {
            notifyError(error);
            return;
        }
        notifySuccess(
            `${product.nombre} ahora está ${activo ? 'activo' : 'inactivo'}.`,
            undoable ? { label: 'Deshacer', run: () => setActive(product, !activo, false) } : undefined);
    }

    async function toggle(product) {
        if (product.activo && !await confirmDialog({
            title: `¿Desactivar ${product.nombre}?`,
            message: 'Dejará de verse en el catálogo público. Su historial se conserva y puede activarlo de nuevo.',
            confirmLabel: 'Desactivar',
            cancelLabel: 'Mantener activo',
            iconName: 'eye-slash',
        })) {
            return;
        }
        await setActive(product, !product.activo);
    }

    const action = (product, label, iconName, run, variant = 'outline-secondary') => button({
        label,
        iconName,
        variant,
        small: true,
        'aria-label': `${label} ${product.nombre}`,
        onClick: run,
    });

    const list = dataTable({
        caption: 'Lista de productos',
        searchLabel: 'Buscar por nombre, código SKU o categoría',
        noun: ['producto'],
        rowKey: (product) => product.codigo,
        rowClass: (product) => product.stockCritico && 'fila-critica',
        columns: [
            {
                title: 'Producto',
                text: (product) => product.nombre,
                value: (product) => el('div', { class: 'identidad' },
                    productImage(product, 'miniatura'),
                    el('strong', {}, product.nombre)),
            },
            {
                title: 'Código SKU',
                text: (product) => product.codigo,
                value: (product) => el('span', { class: 'dato' }, product.codigo),
            },
            { title: 'Categoría', text: (product) => product.categoria },
            {
                title: 'Precio',
                text: (product) => money(product.precio),
                order: (product) => product.precio,
            },
            {
                title: 'Stock',
                text: (product) => `${product.stock} ${product.stockCritico ? CRITICAL : ''}`,
                order: (product) => product.stock,
                value: (product) => el('div', { class: 'existencias' },
                    el('span', { class: 'dato' }, product.stock),
                    product.stockCritico && el('span', { class: 'etiqueta etiqueta-alerta' },
                        icon('exclamation-triangle'), CRITICAL)),
            },
            {
                title: 'Estado',
                text: (product) => product.activo ? 'Activo' : 'Inactivo',
                value: (product) => el('span', { class: `etiqueta ${product.activo ? 'etiqueta-destacada' : ''}` },
                    product.activo ? 'Activo' : 'Inactivo'),
            },
            {
                title: 'Acciones',
                value: (product) => el('div', { class: 'acciones' },
                    action(product, 'Editar', 'pencil',
                        () => openProductEdition({ categories, product, onSaved: reload })),
                    action(product, 'Stock', 'boxes', () => openStockAdjustment({ product, onSaved: reload })),
                    product.activo
                        ? action(product, 'Desactivar', 'eye-slash', () => toggle(product), 'outline-danger')
                        : action(product, 'Activar', 'eye', () => toggle(product))),
            },
        ],
        empty: {
            iconName: 'box-seam',
            title: 'Aún no hay productos',
            message: 'Registre el primero para publicarlo en el catálogo.',
            action: button({ label: 'Registrar primer producto', iconName: 'plus-lg', onClick: openRegistration }),
        },
    });

    await load();
    return page({
        title: 'Productos',
        description: 'Registre, actualice y controle las existencias del catálogo.',
        action: { label: 'Nuevo producto', iconName: 'plus-lg', run: openRegistration },
        stats: [total.element, active.element, critical.element],
        content: el('div', { class: 'bloque' }, alert, list),
    });
}
