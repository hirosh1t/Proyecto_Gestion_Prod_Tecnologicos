import { el } from '../core/dom.js';
import { brand } from './app-sidebar.js';
import { button } from './button.js';
import { icon } from './icon.js';

class AppHeader extends HTMLElement {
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
                links.push(link('/perfil', 'person-circle', 'Mi perfil'));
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
    }
}

customElements.define('app-header', AppHeader);
