import { notifyError, notifySuccess } from '../../components/app-alerts.js';
import { dataTable } from '../../components/app-data-table.js';
import { identity, permissionBadges } from '../../components/badges.js';
import { confirmDialog } from '../../components/confirm-dialog.js';
import { emailField, newPasswordFields } from '../../components/credential-fields.js';
import { openFormModal } from '../../components/form-modal.js';
import { page, statCard } from '../../components/page.js';
import { api } from '../../core/api.js';
import { el } from '../../core/dom.js';
import { refreshApp } from '../../core/events.js';
import { describePermissions, PERMISSIONS } from '../../core/permissions.js';

const CUSTOMER_ROLE = 'CLIENTE';
const DUPLICATE = 'Ya existe un usuario con ese correo';

export async function usersPage({ session }) {
    let users = [];
    let roles = await api.getRoles();
    const total = statCard({ iconName: 'person', label: 'Usuarios' });
    const administrators = statCard({ iconName: 'shield-lock', label: 'Con control de accesos' });

    const permissionsOf = (roleName) => roles.find((role) => role.nombre === roleName)?.permisos ?? [];
    const manages = (roleName) => permissionsOf(roleName).includes(PERMISSIONS.MANAGE_ACCESS);
    const isOnlyAdministrator = (user) => manages(user.rol) && users.filter(({ rol }) => manages(rol)).length === 1;

    async function load() {
        [users, roles] = await Promise.all([api.getUsers(), api.getRoles()]);
        list.rows = users;
        total.set(users.length);
        administrators.set(users.filter(({ rol }) => manages(rol)).length);
    }

    async function applyRole(email, role) {
        await api.assignRole(email, role);
        if (email === session.correo) {
            refreshApp();
            return;
        }
        await load();
        list.reveal(email);
    }

    async function changeRole(user, newRole, selector) {
        const losesAccess = user.correo === session.correo && !manages(newRole);
        if (losesAccess && !await confirmDialog({
            title: '¿Quitarse el control de accesos?',
            message: `Con el rol ${newRole} dejará de ver Usuarios y Roles. Solo otro administrador podrá devolvérselo.`,
            confirmLabel: 'Cambiar mi rol',
            cancelLabel: 'Conservar mi rol',
        })) {
            selector.value = user.rol;
            return;
        }

        selector.disabled = true;
        try {
            await applyRole(user.correo, newRole);
        } catch (error) {
            selector.value = user.rol;
            selector.disabled = false;
            notifyError(error);
            return;
        }
        const undo = losesAccess ? undefined : {
            label: 'Deshacer',
            run: () => api.assignRole(user.correo, user.rol)
                .then(() => {
                    notifySuccess(`${user.correo} volvió al rol ${user.rol}.`);
                    refreshApp();
                })
                .catch(notifyError),
        };
        notifySuccess(`${user.correo} ahora tiene el rol ${newRole}.`, undo);
    }

    function roleSelector(user) {
        const locked = isOnlyAdministrator(user);
        const selector = el('select', {
            class: 'form-select selector-rol',
            'aria-label': `Rol de ${user.correo}`,
            onChange: (event) => changeRole(user, event.target.value, selector),
        }, roles.map(({ nombre }) => el('option', {
            value: nombre,
            selected: nombre === user.rol,
            disabled: (locked && !manages(nombre)) || (nombre === CUSTOMER_ROLE && !user.esCliente),
        }, nombre)));
        return [selector, locked && el('small', { class: 'nota' }, 'Único administrador: no puede perder ese acceso.')]
            .filter(Boolean);
    }

    const openRegistration = () => openFormModal({
        title: 'Nuevo usuario',
        subtitle: 'Cuenta para el personal. Los clientes se registran desde «Clientes» o desde el catálogo.',
        submitLabel: 'Crear usuario',
        iconName: 'check-lg',
        errorField: (message) => {
            if (/contraseña/i.test(message)) {
                return 'clave';
            }
            return /correo/i.test(message) ? 'correo' : null;
        },
        fields: [
            emailField({ taken: () => users.map((user) => user.correo), takenMessage: DUPLICATE }),
            ...newPasswordFields(),
            {
                name: 'rol',
                label: 'Rol',
                type: 'radios',
                requiredMessage: 'Elija el rol que tendrá el usuario.',
                options: roles.filter(({ nombre }) => nombre !== CUSTOMER_ROLE).map(({ nombre, permisos }) => ({
                    value: nombre,
                    label: nombre,
                    description: describePermissions(permisos),
                })),
            },
        ],
        onSubmit: async ({ correo, clave, rol }) => {
            const email = correo.trim().toLowerCase();
            await api.createUser({ correo: email, clave, rol });
            await load();
            list.reveal(email);
            notifySuccess(`Usuario ${email} creado.`);
        },
    });

    const list = dataTable({
        caption: 'Lista de usuarios',
        searchLabel: 'Buscar por correo o rol',
        noun: ['usuario'],
        rowKey: (user) => user.correo,
        columns: [
            {
                title: 'Usuario',
                text: (user) => user.correo,
                value: (user) => identity(user.correo,
                    user.correo === session.correo && el('span', { class: 'etiqueta etiqueta-destacada' }, 'Usted')),
            },
            { title: 'Rol', text: (user) => user.rol, value: roleSelector },
            { title: 'Puede', value: (user) => permissionBadges(permissionsOf(user.rol)) },
        ],
        empty: { iconName: 'person', title: 'No hay usuarios', message: 'Cree un usuario para comenzar.' },
    });

    await load();
    return page({
        title: 'Usuarios',
        description: 'Quién puede ingresar y qué rol tiene cada persona.',
        action: { label: 'Nuevo usuario', iconName: 'person-plus', run: openRegistration },
        stats: [total.element, administrators.element],
        content: list,
    });
}
