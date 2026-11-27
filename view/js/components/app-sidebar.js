import { el } from '../core/dom.js';
import { avatar } from './badges.js';
import { icon } from './icon.js';

export const brand = () => el('div', { class: 'marca' }, icon('cpu'), el('span', {}, 'Gestión Tecnológica'));

class AppSidebar extends HTMLElement {
    connectedCallback() {
        this.menu = el('ul', { class: 'menu' });
        this.user = el('div', { class: 'usuario-activo' });
        this.panel = el('section', {
            id: 'lateral',
            class: 'lateral offcanvas-lg offcanvas-start',
            tabindex: '-1',
            'aria-label': 'Menú principal',
        },
            el('div', { class: 'lateral-cuerpo' },
                brand(),
                el('nav', { 'aria-label': 'Secciones' }, this.menu),
                el('div', { class: 'lateral-pie' },
                    this.user,
                    el('a', { class: 'menu-enlace', href: '/' }, icon('shop'), el('span', {}, 'Ver catálogo')),
                    this.createAction('question-circle', 'Ayuda', () => this.handlers.onHelp(), '?'),
                    this.createAction('box-arrow-right', 'Cerrar sesión', () => this.handlers.onLogout()))));
        this.replaceChildren(
            el('header', { class: 'barra-movil' },
                brand(),
                el('button', {
                    type: 'button',
                    class: 'btn btn-outline-light btn-icono',
                    'data-bs-toggle': 'offcanvas',
                    'data-bs-target': '#lateral',
                    'aria-controls': 'lateral',
                    'aria-label': 'Abrir menú',
                }, icon('list'))),
            this.panel);
    }

    createAction(iconName, label, run, shortcut) {
        return el('button', {
            type: 'button',
            class: 'menu-enlace',
            onClick: () => {
                this.hideMenu();
                run();
            },
        }, icon(iconName), el('span', {}, label), shortcut && el('kbd', { class: 'atajos-escritorio' }, shortcut));
    }

    update({ session, routes, current, onHelp, onLogout }) {
        this.handlers = { onHelp, onLogout };
        const name = session.nombre ?? session.correo;
        this.user.replaceChildren(avatar(name), el('strong', {}, name));
        this.menu.replaceChildren(...routes.map((route, index) => el('li', {},
            el('a', {
                class: 'menu-enlace',
                href: route.pattern,
                'aria-current': route.pattern === current && 'page',
                'data-shortcut': `nav-${index + 1}`,
            },
                icon(route.icon),
                el('span', {}, route.title),
                el('kbd', { class: 'atajos-escritorio' }, index + 1)))));
    }

    hideMenu() {
        bootstrap.Offcanvas.getInstance(this.panel)?.hide();
    }
}

customElements.define('app-sidebar', AppSidebar);
