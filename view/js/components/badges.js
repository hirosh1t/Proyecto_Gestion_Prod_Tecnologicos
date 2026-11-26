import { el } from '../core/dom.js';
import { permissionDetails } from '../core/permissions.js';
import { initials } from '../core/text.js';
import { icon } from './icon.js';

export const permissionBadges = (permissions) => el('div', { class: 'etiquetas' },
    !permissions.length && el('span', { class: 'nota' }, 'Sin permisos de gestión'),
    permissions.map((permission) => {
        const { label, description, icon: iconName } = permissionDetails(permission);
        return el('span', { class: 'etiqueta', title: description }, icon(iconName), label);
    }));

export const avatar = (name) => el('span', { class: 'avatar', 'aria-hidden': 'true' }, initials(name));

export const identity = (name, ...extra) => el('div', { class: 'identidad' },
    avatar(name),
    el('span', {}, name),
    extra);
