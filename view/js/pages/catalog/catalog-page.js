import { button } from '../../components/button.js';
import { icon } from '../../components/icon.js';
import { productCard } from '../../components/product-view.js';
import { emptyState } from '../../components/states.js';
import { api } from '../../core/api.js';
import { rememberCatalog } from '../../core/catalog-memory.js';
import { el } from '../../core/dom.js';
import { plural } from '../../core/text.js';

const TYPING_DELAY = 300;
const DEFAULT_ORDER = 'nombre';
const ORDERS = [
    ['nombre', 'Nombre: A a Z'],
    ['nombre-desc', 'Nombre: Z a A'],
    ['precio', 'Precio: de menor a mayor'],
    ['precio-desc', 'Precio: de mayor a menor'],
];

export async function catalogPage() {
    const categories = await api.getCategories();
    const initial = new URLSearchParams(location.search);
    let latest = 0;
    let timer;

    const search = el('input', {
        type: 'search',
        class: 'form-control',
        name: 'q',
        value: initial.get('q'),
        maxlength: 100,
        placeholder: 'SKU o palabra clave',
        'aria-label': 'Buscar por código SKU o palabra clave',
        'data-shortcut': 'search',
        onInput: () => {
            clearTimeout(timer);
            timer = setTimeout(load, TYPING_DELAY);
        },
    });
    const select = (label, name, options, current) => {
        const id = `filtro-${name}`;
        const control = el('select', { id, class: 'form-select', name, onChange: () => load() },
            options.map(([value, text]) => el('option', { value, selected: value === current }, text)));
        const caption = el('label', { for: id }, label);
        return { control, field: el('div', { class: 'filtro' }, caption, control) };
    };
    const category = select('Categoría', 'categoria',
        [['', 'Todas las categorías'], ...categories.map(({ id, nombre }) => [String(id), nombre])],
        initial.get('categoria') ?? '');
    const order = select('Ordenar por', 'orden', ORDERS, initial.get('orden') ?? DEFAULT_ORDER);

    const count = el('p', { class: 'resultado-conteo', role: 'status' });
    const results = el('div', { class: 'resultados' });

    const filters = () => Object.fromEntries(Object.entries({
        q: search.value.trim(),
        categoria: category.control.value,
        orden: order.control.value === DEFAULT_ORDER ? '' : order.control.value,
    }).filter(([, value]) => value));

    function clearFilters() {
        search.value = '';
        category.control.value = '';
        load();
        search.focus();
    }

    function draw(products, filtered) {
        count.textContent = plural(products.length, 'producto');
        if (products.length) {
            results.replaceChildren(el('div', { class: 'catalogo' }, products.map(productCard)));
            return;
        }
        results.replaceChildren(el('div', { class: 'panel' }, emptyState(filtered
            ? {
                iconName: 'search',
                title: 'Sin resultados',
                message: 'Ningún producto coincide. Revise la escritura o quite los filtros.',
                action: button({ label: 'Quitar filtros', variant: 'outline-secondary', onClick: clearFilters }),
            }
            : {
                iconName: 'box-seam',
                title: 'Aún no hay productos',
                message: 'Vuelva pronto: el catálogo está en preparación.',
            })));
    }

    function fail(error) {
        count.textContent = '';
        results.replaceChildren(el('div', { class: 'panel', role: 'alert' }, emptyState({
            iconName: 'wifi-off',
            title: 'No se pudo cargar el catálogo',
            message: error.message,
            action: button({ label: 'Reintentar', iconName: 'arrow-clockwise', onClick: () => load() }),
        })));
    }

    async function load() {
        clearTimeout(timer);
        const request = ++latest;
        const current = filters();
        const query = new URLSearchParams(current).toString();
        const url = query ? `/?${query}` : '/';
        if (location.pathname === '/') {
            history.replaceState(null, '', url);
        }
        rememberCatalog(url);
        results.setAttribute('aria-busy', 'true');
        try {
            const products = await api.getCatalog(current);
            if (request === latest) {
                draw(products, Boolean(current.q || current.categoria));
            }
        } catch (error) {
            if (request === latest) {
                fail(error);
            }
        } finally {
            if (request === latest) {
                results.removeAttribute('aria-busy');
            }
        }
    }

    await load();
    return el('div', { class: 'pagina' },
        el('header', { class: 'encabezado' },
            el('div', {},
                el('h1', { tabindex: '-1' }, 'Catálogo de productos'),
                el('p', {}, 'Equipos, componentes y herramientas técnicas.'))),
        el('form', {
            class: 'panel filtros',
            role: 'search',
            onSubmit: (event) => {
                event.preventDefault();
                load();
            },
        },
            el('div', { class: 'filtro-busqueda' },
                el('div', { class: 'buscador' }, icon('search'), search),
                button({ label: 'Buscar', type: 'submit' })),
            category.field,
            order.field),
        count,
        results);
}
