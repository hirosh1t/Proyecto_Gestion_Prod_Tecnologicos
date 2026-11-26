import { notifyError, notifySuccess } from '../../components/app-alerts.js';
import { dataTable } from '../../components/app-data-table.js';
import { permissionBadges } from '../../components/badges.js';
import { button } from '../../components/button.js';
import { confirmDialog } from '../../components/confirm-dialog.js';
import { openFormModal } from '../../components/form-modal.js';
import { page, statCard } from '../../components/page.js';
import { api } from '../../core/api.js';
import { el } from '../../core/dom.js';
import { describePermissions, permissionDetails } from '../../core/permissions.js';
import { normalize, plural } from '../../core/text.js';
import { matching, notTaken } from '../../core/validators.js';

const ROLE_PATTERN = /^[A-Za-z0-9_]{3,30}$/;
const SYSTEM_ROLES = ['ADMIN', 'CLIENTE'];

export async function rolesPage() {
    const permissions = await api.getPermissions();
    let roles = [];
    let users = [];
    const total = statCard({ iconName: 'diagram-3', label: 'Roles' });
    const inUse = statCard({ iconName: 'person-check', label: 'Roles en uso' });
    const usersWith = (roleName) => users.filter((user) => user.rol === roleName).length;

    async function load() {
        [roles, users] = await Promise.all([api.getRoles(), api.getUsers()]);
        list.rows = roles;
        total.set(roles.length);
        inUse.set(roles.filter((role) => usersWith(role.nombre)).length);
    }

    async function remove({ nombre, permisos }) {
        const confirmed = await confirmDialog({
            title: `¿Eliminar el rol ${nombre}?`,
            message: `Se eliminará el rol con estos permisos: ${describePermissions(permisos)}. Esta acción no se puede deshacer.`,
            confirmLabel: 'Eliminar rol',
            cancelLabel: 'Conservar rol',
            iconName: 'trash',
        });
        if (!confirmed) {
            return;
        }
        try {
            await api.deleteRole(nombre);
            notifySuccess(`Rol ${nombre} eliminado.`);
        } catch (error) {
            notifyError(error);
        }
        await load().catch(notifyError);
        document.querySelector('[data-shortcut="new"]')?.focus();
    }

    function removeControl(role) {
        const count = usersWith(role.nombre);
        const system = SYSTEM_ROLES.includes(role.nombre);
        const note = system ? 'Rol del sistema.' : count > 0 && 'Cambie el rol de sus usuarios para eliminarlo.';
        return [
            button({
                label: 'Eliminar',
                iconName: 'trash',
                variant: 'outline-danger',
                small: true,
                disabled: Boolean(note),
                'aria-label': `Eliminar el rol ${role.nombre}`,
                onClick: () => remove(role),
            }),
            note && el('small', { class: 'nota' }, note),
        ].filter(Boolean);
    }

    const openRegistration = () => openFormModal({
        title: 'Nuevo rol',
        subtitle: 'Un rol agrupa lo que una persona puede hacer.',
        submitLabel: 'Crear rol',
        iconName: 'check-lg',
        errorField: (message) => {
            if (/permiso/i.test(message)) {
                return 'permisos';
            }
            return /rol/i.test(message) ? 'nombre' : null;
        },
        fields: [
            {
                name: 'nombre',
                label: 'Nombre del rol',
                maxLength: 30,
                help: 'De 3 a 30 letras, números o guion bajo. Se guarda en mayúsculas.',
                validate: (value) =>
                    matching(ROLE_PATTERN, 'Use de 3 a 30 letras sin tildes, números o guion bajo, sin espacios.')(value)
                    ?? notTaken(() => roles.map((role) => role.nombre), 'Ya existe un rol con ese nombre.', normalize)(value),
            },
            {
                name: 'permisos',
                label: 'Permisos',
                type: 'checkboxes',
                requiredMessage: 'Marque al menos un permiso.',
                options: permissions.map((value) => ({ value, ...permissionDetails(value) })),
            },
        ],
        onSubmit: async (role) => {
            const name = role.nombre.trim().toUpperCase();
            await api.createRole(role);
            await load();
            list.reveal(name);
            notifySuccess(`Rol ${name} creado.`);
        },
    });

    const list = dataTable({
        caption: 'Lista de roles',
        searchLabel: 'Buscar rol',
        noun: ['rol', 'roles'],
        rowKey: (role) => role.nombre,
        columns: [
            { title: 'Rol', text: (role) => role.nombre, value: (role) => el('strong', { class: 'dato' }, role.nombre) },
            { title: 'Permisos', value: (role) => permissionBadges(role.permisos) },
            { title: 'Usuarios', value: (role) => plural(usersWith(role.nombre), 'usuario') },
            { title: 'Acciones', value: removeControl },
        ],
        empty: {
            iconName: 'diagram-3',
            title: 'No hay roles',
            message: 'Cree un rol para asignarlo a los usuarios.',
        },
    });

    await load();
    return page({
        title: 'Roles',
        description: 'Defina qué puede hacer cada tipo de usuario.',
        action: { label: 'Nuevo rol', iconName: 'plus-lg', run: openRegistration },
        stats: [total.element, inUse.element],
        content: list,
    });
}
