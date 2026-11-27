import { notifyError, notifySuccess } from '../../components/app-alerts.js';
import { button, setBusy } from '../../components/button.js';
import { confirmDialog } from '../../components/confirm-dialog.js';
import { icon } from '../../components/icon.js';
import { amounts } from '../../components/order-view.js';
import { page } from '../../components/page.js';
import { productImage } from '../../components/product-view.js';
import { emptyState } from '../../components/states.js';
import { api } from '../../core/api.js';
import { el } from '../../core/dom.js';
import { cartChanged } from '../../core/events.js';
import { money } from '../../core/format.js';
import { navigate } from '../../core/router.js';
import { plural } from '../../core/text.js';

const COLUMNS = ['Producto', 'Precio unitario', 'Cantidad', 'Subtotal', 'Acciones'];

export async function cartPage() {
    let cart = await api.getCart();
    let queue = Promise.resolve();
    let pending = 0;
    const body = el('div');

    function change(action) {
        pending++;
        body.querySelectorAll('[data-compra]').forEach((control) => {
            control.disabled = true;
        });
        queue = queue.then(async () => {
            let succeeded = true;
            try {
                cart = await action();
            } catch (error) {
                succeeded = false;
                notifyError(error);
                cart = await api.getCart().catch(() => cart);
            }
            if (--pending === 0) {
                draw();
            }
            return succeeded;
        });
        return queue;
    }

    async function remove(item) {
        if (await change(() => api.removeFromCart(item.codigo))) {
            notifySuccess(`${item.nombre} se quitó del carrito.`,
                { label: 'Deshacer', run: () => change(() => api.addToCart(item.codigo, item.cantidad)) });
        }
    }

    async function empty() {
        const accepted = await confirmDialog({
            title: 'Vaciar Carrito',
            message: 'Se quitarán todos los productos del carrito.',
            confirmLabel: 'Vaciar Carrito',
            cancelLabel: 'Conservar productos',
            iconName: 'trash',
        });
        if (accepted) {
            change(api.emptyCart);
        }
    }

    async function checkout(control) {
        const total = cart.total;
        const accepted = await confirmDialog({
            title: 'Confirmar compra',
            message: `Se registrará su pedido de ${plural(cart.unidades, 'unidad', 'unidades')} por ${money(total)}. `
                + 'No se realiza ningún cobro en línea.',
            confirmLabel: 'Confirmar compra',
            cancelLabel: 'Seguir revisando',
            iconName: 'check-lg',
            variant: 'primary',
        });
        if (!accepted) {
            return;
        }
        setBusy(control, true, 'Registrando…');
        try {
            const { numero } = await api.checkout(total);
            cartChanged(0);
            notifySuccess(`Pedido ${numero} registrado.`);
            navigate(`/pedidos/${numero}`);
        } catch (error) {
            setBusy(control, false);
            notifyError(error);
            change(api.getCart);
        }
    }

    function quantityInput(item) {
        return el('input', {
            type: 'number',
            class: 'form-control cantidad',
            min: 1,
            step: 1,
            inputmode: 'numeric',
            value: item.cantidad,
            'aria-label': `Cantidad de ${item.nombre}`,
            'data-foco': item.codigo,
            onChange: (event) => {
                const quantity = Number(event.target.value);
                if (!Number.isInteger(quantity) || quantity < 1) {
                    notifyError({ message: 'Escriba una cantidad entera mayor que cero.' });
                    event.target.value = item.cantidad;
                    return;
                }
                change(() => api.setCartQuantity(item.codigo, quantity));
            },
        });
    }

    const itemName = (item) => el('div', { class: 'identidad' },
        productImage(item, 'miniatura'),
        el('div', {},
            el('a', { href: `/productos/${encodeURIComponent(item.codigo)}` }, item.nombre),
            el('small', { class: 'nota dato' }, item.codigo),
            item.problema && el('p', { class: 'campo-aviso' }, icon('exclamation-triangle'), item.problema)));

    const itemRow = (item) => el('tr', { class: item.problema && 'fila-critica' },
        [
            itemName(item),
            money(item.precio),
            quantityInput(item),
            el('strong', {}, money(item.subtotal)),
            button({
                label: 'Quitar',
                iconName: 'trash',
                variant: 'outline-danger',
                small: true,
                'aria-label': `Quitar ${item.nombre}`,
                'data-foco': `quitar-${item.codigo}`,
                onClick: () => remove(item),
            }),
        ].map((value, index) => el('td', { 'data-label': COLUMNS[index] }, el('div', {}, value))));

    const items = () => el('section', { class: 'panel', 'aria-label': 'Productos del carrito' },
        el('table', { class: 'tabla' },
            el('caption', { class: 'visually-hidden' }, 'Productos del carrito'),
            el('thead', {}, el('tr', {}, COLUMNS.map((title) => el('th', { scope: 'col' }, title)))),
            el('tbody', {}, cart.items.map(itemRow))));

    const summary = () => el('section', { class: 'panel panel-cuerpo resumen', 'aria-labelledby': 'titulo-resumen' },
        el('h2', { id: 'titulo-resumen', class: 'h5' }, 'Resumen'),
        amounts(cart),
        !cart.listo && el('p', { class: 'campo-aviso', id: 'aviso-carrito' },
            icon('exclamation-triangle'), 'Revise los productos marcados antes de confirmar.'),
        button({
            label: 'Confirmar compra',
            iconName: 'check-lg',
            disabled: !cart.listo,
            'aria-describedby': !cart.listo && 'aviso-carrito',
            'data-compra': true,
            'data-foco': 'confirmar',
            onClick: (event) => checkout(event.currentTarget),
        }),
        button({
            label: 'Vaciar Carrito',
            iconName: 'trash',
            variant: 'outline-danger',
            'data-compra': true,
            'data-foco': 'vaciar',
            onClick: empty,
        }),
        el('a', { class: 'volver', href: '/' }, icon('arrow-left'), el('span', {}, 'Seguir comprando')));

    const content = () => cart.items.length
        ? el('div', { class: 'carrito' }, items(), summary())
        : el('div', { class: 'panel' }, emptyState({
            iconName: 'cart',
            title: 'Su carrito está vacío',
            message: 'Agregue productos desde el catálogo.',
            action: el('a', { class: 'btn btn-primary', href: '/' }, 'Ver catálogo'),
        }));

    function draw() {
        const key = document.activeElement?.dataset.foco;
        const hadFocus = body.contains(document.activeElement);
        body.replaceChildren(content());
        cartChanged(cart.unidades);
        if (hadFocus) {
            const target = key && body.querySelector(`[data-foco="${CSS.escape(key)}"]`);
            (target || body.closest('.pagina')?.querySelector('h1'))?.focus({ preventScroll: true });
        }
    }

    draw();
    return page({
        title: 'Carrito de compras',
        description: 'Los precios incluyen IGV. El carrito se vacía al cerrar la sesión.',
        content: body,
    });
}
