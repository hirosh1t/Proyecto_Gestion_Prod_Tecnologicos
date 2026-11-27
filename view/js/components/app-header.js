import { el } from '../core/dom.js';
import { CART_CHANGED } from '../core/events.js';
import { plural } from '../core/text.js';
import { brand } from './app-sidebar.js';
import { button } from './button.js';
import { icon } from './icon.js';

class AppHeader extends HTMLElement {
    connectedCallback() {
        window.addEventListener(CART_CHANGED, ({ detail }) => this.showCartCount(detail));
    }

    showCartCount(units) {
        const badge = this.querySelector('.contador');
        if (badge) {
            badge.textContent = units;
            badge.hidden = !units;
            badge.parentElement.setAttribute('aria-label', `Carrito, ${plural(units, 'unidad', 'unidades')}`);
        }
    }

    update({ session, current, panelPath, onLogout }) {
        const link = (href, iconName, label, extra = '') => el('a', {
            class: `cabecera-enlace ${extra}`.trim(),
            href,
            'aria-current': href === current && 'page',
        }, icon(iconName), el('span', {}, label));

        const links = [link('/', 'grid', 'Catálogo')];
        if (!session) {
            links.push(
                link('/ingresar', 'box-arrow-in-right', 'Ingresar'),
                link('/registro', 'person-plus', 'Crear cuenta', 'cabecera-destacado'));
        } else {
            if (panelPath) {
                links.push(link(panelPath, 'speedometer2', 'Panel de gestión'));
            }
            if (session.nombre) {
                const cart = link('/carrito', 'cart3', 'Carrito');
                cart.append(el('span', { class: 'contador', 'aria-hidden': 'true' }));
                links.push(
                    cart,
                    link('/mis-pedidos', 'receipt', 'Mis pedidos'),
                    link('/perfil', 'person-circle', 'Mi perfil'));
            }
            links.push(button({
                label: 'Cerrar sesión',
                iconName: 'box-arrow-right',
                variant: 'outline-light',
                small: true,
                title: session.correo,
                onClick: onLogout,
            }));
        }

        this.replaceChildren(el('header', { class: 'cabecera' },
            el('a', { class: 'cabecera-marca', href: '/', 'aria-label': 'Ir al catálogo' }, brand()),
            el('nav', { class: 'cabecera-menu', 'aria-label': 'Principal' }, links)));
        this.showCartCount(session?.articulos ?? 0);
    }
}

customElements.define('app-header', AppHeader);
