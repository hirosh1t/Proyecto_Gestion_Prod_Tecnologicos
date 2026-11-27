import { dataTable } from '../../components/app-data-table.js';
import { button, setBusy } from '../../components/button.js';
import { exportButtons } from '../../components/export-buttons.js';
import { icon } from '../../components/icon.js';
import { page, statCard } from '../../components/page.js';
import { api } from '../../core/api.js';
import { el } from '../../core/dom.js';
import { dateTime, money, today } from '../../core/format.js';

const data = (value) => el('span', { class: 'dato' }, value);

const amountColumn = (title, property) => ({
    title,
    text: (row) => money(row[property]),
    order: (row) => row[property],
});

const section = (id, title, actions, ...content) => el('section', { class: 'bloque', 'aria-labelledby': id },
    el('div', { class: 'encabezado' }, el('h2', { id, class: 'h4 mb-0' }, title), actions),
    content);

const exportCard = (title, description, report) => el('div', { class: 'panel panel-cuerpo exportacion' },
    el('div', {}, el('h3', { class: 'h6' }, title), el('p', { class: 'nota' }, description)),
    exportButtons({ report, subject: title }));

function salesSection() {
    const month = today();
    const dateInput = (name, label, value) => {
        const id = `reporte-${name}`;
        const control = el('input', { type: 'date', class: 'form-control', id, name, value, required: true });
        const field = el('div', { class: 'filtro' }, el('label', { for: id }, label), control);
        return { control, field };
    };
    const from = dateInput('desde', 'Desde', `${month.slice(0, 8)}01`);
    const to = dateInput('hasta', 'Hasta', month);
    const range = () => ({ desde: from.control.value, hasta: to.control.value });

    const orders = statCard({ iconName: 'receipt', label: 'Pedidos del periodo' });
    const income = statCard({ iconName: 'cash-coin', label: 'Ingresos del periodo' });
    const error = el('p', { class: 'campo-error', role: 'alert', hidden: true });
    const list = dataTable({
        caption: 'Ventas del periodo',
        searchLabel: 'Buscar por pedido o cliente',
        noun: ['venta'],
        rowKey: (sale) => sale.numero,
        columns: [
            { title: 'Pedido', text: (sale) => sale.numero, value: (sale) => data(sale.numero) },
            { title: 'Fecha', text: (sale) => dateTime(sale.fecha), order: (sale) => Date.parse(sale.fecha) },
            { title: 'Cliente', text: (sale) => sale.cliente },
            amountColumn('Total', 'total'),
        ],
        empty: {
            iconName: 'calendar-x',
            title: 'Sin ventas en el periodo',
            message: 'Elija otro rango de fechas.',
        },
    });
    const results = el('div', { class: 'bloque' },
        el('div', { class: 'indicadores' }, orders.element, income.element),
        list);
    const submit = button({ label: 'Consultar', iconName: 'search', type: 'submit' });

    async function load() {
        setBusy(submit, true, 'Consultando…');
        try {
            const report = await api.getSalesReport(range());
            orders.set(report.pedidos);
            income.set(money(report.ingresos));
            list.rows = report.ventas;
            error.hidden = true;
            results.hidden = false;
        } catch (failure) {
            error.replaceChildren(icon('exclamation-circle'), el('span', {}, failure.message));
            error.hidden = false;
            results.hidden = true;
        }
        setBusy(submit, false);
    }

    const form = el('form', {
        class: 'panel filtros filtros-fecha',
        novalidate: true,
        onSubmit: (event) => {
            event.preventDefault();
            load();
        },
    }, from.field, to.field, submit);

    return {
        load,
        element: section('titulo-ventas', 'Ventas por periodo',
            exportButtons({ report: 'ventas', subject: 'Ventas del periodo', filters: range }),
            form, error, results),
    };
}

export async function reportsPage() {
    const sales = salesSection();
    const ranking = dataTable({
        caption: 'Ranking de productos',
        searchLabel: 'Buscar por código o producto',
        noun: ['producto vendido', 'productos vendidos'],
        rowKey: (product) => product.codigo,
        columns: [
            { title: 'Puesto', text: (product) => String(product.puesto), order: (product) => product.puesto },
            { title: 'Código SKU', text: (product) => product.codigo, value: (product) => data(product.codigo) },
            { title: 'Producto', text: (product) => product.nombre },
            { title: 'Unidades', text: (product) => String(product.unidades), order: (product) => product.unidades },
            amountColumn('Ingresos', 'ingresos'),
        ],
        empty: {
            iconName: 'trophy',
            title: 'Aún no hay ventas',
            message: 'El ranking aparecerá con la primera compra.',
        },
    });

    const [, topProducts] = await Promise.all([sales.load(), api.getTopProducts()]);
    ranking.rows = topProducts;

    return page({
        title: 'Reportes',
        description: 'Ventas, productos más vendidos y exportaciones.',
        content: [
            sales.element,
            section('titulo-ranking', 'Productos más vendidos',
                exportButtons({ report: 'productos', subject: 'Productos más vendidos' }),
                ranking),
            section('titulo-exportar', 'Otras exportaciones', null,
                el('div', { class: 'indicadores' },
                    exportCard('Clientes', 'Datos, número de pedidos y total comprado.', 'clientes'),
                    exportCard('Inventario', 'Productos con categoría, precio, stock y estado.', 'inventario'))),
        ],
    });
}
