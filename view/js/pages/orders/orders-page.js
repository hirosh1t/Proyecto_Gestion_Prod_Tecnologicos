import { icon } from '../../components/icon.js';
import { orderLines, paymentBadge } from '../../components/order-view.js';
import { page } from '../../components/page.js';
import { emptyState } from '../../components/states.js';
import { api } from '../../core/api.js';
import { el } from '../../core/dom.js';
import { dateTime, money } from '../../core/format.js';
import { plural } from '../../core/text.js';

const orderCard = (order) => el('article', { class: 'panel pedido' },
    el('header', { class: 'pedido-cabecera' },
        el('div', {},
            el('h2', { class: 'h5 mb-0' }, `Pedido ${order.numero}`),
            el('span', { class: 'nota' }, dateTime(order.fecha))),
        paymentBadge(order.estado),
        el('strong', { class: 'precio' }, money(order.total)),
        el('a', {
            class: 'btn btn-outline-secondary',
            href: `/pedidos/${order.numero}`,
            'aria-label': `Ver comprobante ${order.numero}`,
        }, icon('receipt'), el('span', {}, 'Ver comprobante'))),
    el('details', {},
        el('summary', {}, `Detalle: ${plural(order.lineas.length, 'producto')}`),
        orderLines(order.lineas, `Detalle del pedido ${order.numero}`)));

export async function ordersPage() {
    const orders = await api.getOrders();
    return page({
        title: 'Mis Pedidos',
        description: 'Historial de sus compras, de la más reciente a la más antigua.',
        content: orders.length
            ? orders.map(orderCard)
            : el('div', { class: 'panel' }, emptyState({
                iconName: 'receipt',
                title: 'Aún no tiene pedidos',
                message: 'Sus compras confirmadas aparecerán aquí.',
                action: el('a', { class: 'btn btn-primary', href: '/' }, 'Ver catálogo'),
            })),
    });
}
