import { api } from '../core/api.js';
import { cartChanged } from '../core/events.js';
import { navigate } from '../core/router.js';
import { plural } from '../core/text.js';
import { notifyError, notifyInfo, notifySuccess } from './app-alerts.js';
import { button, setBusy } from './button.js';

export const canShop = (session) => !session || Boolean(session.nombre);

async function addToCart(session, product, quantity) {
    if (!session) {
        notifyInfo('Inicie sesión para comprar.');
        navigate('/ingresar');
        return;
    }
    if (!Number.isInteger(quantity) || quantity < 1) {
        notifyError({ message: 'Escriba una cantidad entera mayor que cero.' });
        return;
    }
    try {
        const cart = await api.addToCart(product.codigo, quantity);
        cartChanged(cart.unidades);
        notifySuccess(`${product.nombre}: ${plural(quantity, 'unidad', 'unidades')} en su carrito.`,
            { label: 'Ver carrito', run: () => navigate('/carrito') });
    } catch (error) {
        notifyError(error);
    }
}

export function addToCartButton({ session, product, quantity = () => 1, type = 'button' }) {
    const control = button({
        label: 'Agregar al Carrito',
        iconName: 'cart-plus',
        type,
        disabled: product.stock <= 0,
        'aria-label': `Agregar al Carrito: ${product.nombre}`,
    });
    const add = async (event) => {
        event.preventDefault();
        const focused = document.activeElement === control;
        setBusy(control, true, 'Agregando…');
        await addToCart(session, product, quantity());
        setBusy(control, false);
        if (focused && control.isConnected) {
            control.focus({ preventScroll: true });
        }
    };
    if (type === 'button') {
        control.addEventListener('click', add);
    }
    return { control, add };
}
