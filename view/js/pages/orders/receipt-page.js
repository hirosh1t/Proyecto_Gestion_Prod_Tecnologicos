import { button } from '../../components/button.js';
import { icon } from '../../components/icon.js';
import { amounts, orderLines, paymentBadge } from '../../components/order-view.js';
import { emptyState } from '../../components/states.js';
import { api } from '../../core/api.js';
import { el } from '../../core/dom.js';
import { dateTime } from '../../core/format.js';

const ORDERS_PATH = '/mis-pedidos';

const notFound = () => el('div', { class: 'pagina' },
    el('div', { class: 'panel' }, emptyState({
        iconName: 'receipt',
        title: 'Pedido no encontrado',
        message: 'Revise el número en su historial de compras.',
        action: el('a', { class: 'btn btn-primary', href: ORDERS_PATH }, 'Ver Mis Pedidos'),
    })));

const customerData = ({ cliente, fecha }) => el('dl', { class: 'datos-cuenta' },
    [
        ['Fecha', dateTime(fecha)],
        ['Cliente', cliente.nombre],
        ['Documento', [cliente.tipoDocumento, cliente.documento].filter(Boolean).join(' ')],
        ['Correo', cliente.email],
        ['Teléfono', cliente.telefono],
        ['Dirección', cliente.direccion],
    ]
        .filter(([, value]) => value)
        .flatMap(([term, value]) => [el('dt', {}, term), el('dd', {}, value)]));

export async function receiptPage({ params }) {
    let order;
    try {
        order = await api.getOrder(decodeURIComponent(params.numero));
    } catch (error) {
        if (error.status !== 404) {
            throw error;
        }
        return notFound();
    }

    return el('div', { class: 'pagina pagina-angosta' },
        el('a', { class: 'volver no-imprimir', href: ORDERS_PATH },
            icon('arrow-left'), el('span', {}, 'Mis Pedidos')),
        el('article', { class: 'panel panel-cuerpo comprobante' },
            el('header', { class: 'encabezado' },
                el('div', {},
                    el('h1', { tabindex: '-1' }, `Comprobante ${order.numero}`),
                    el('p', {}, 'Gestión Tecnológica')),
                paymentBadge(order.estado)),
            customerData(order),
            orderLines(order.lineas, `Productos del pedido ${order.numero}`),
            amounts(order),
            el('p', { class: 'nota' }, 'Comprobante interno. No reemplaza una boleta o factura electrónica.')),
        el('div', { class: 'acciones no-imprimir' },
            button({ label: 'Imprimir', iconName: 'printer', onClick: () => window.print() }),
            el('a', { class: 'btn btn-outline-secondary', href: '/' }, 'Seguir comprando')));
}
