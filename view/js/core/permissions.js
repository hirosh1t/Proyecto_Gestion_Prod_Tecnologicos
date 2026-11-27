export const PERMISSIONS = Object.freeze({
    MANAGE_ACCESS: 'ADMINISTRAR_ACCESOS',
    REGISTER_CUSTOMERS: 'REGISTRAR_CLIENTES',
    MANAGE_CATALOG: 'GESTIONAR_CATALOGO',
    VIEW_REPORTS: 'VER_REPORTES',
});

const DETAILS = Object.freeze({
    [PERMISSIONS.MANAGE_ACCESS]: {
        label: 'Administrar accesos',
        description: 'Crear usuarios, asignar roles y gestionar roles.',
        icon: 'shield-lock',
    },
    [PERMISSIONS.REGISTER_CUSTOMERS]: {
        label: 'Registrar clientes',
        description: 'Registrar y consultar clientes.',
        icon: 'person-plus',
    },
    [PERMISSIONS.MANAGE_CATALOG]: {
        label: 'Gestionar catálogo',
        description: 'Productos, categorías, imágenes y existencias.',
        icon: 'box-seam',
    },
    [PERMISSIONS.VIEW_REPORTS]: {
        label: 'Ver reportes',
        description: 'Ventas, productos más vendidos, consumo por cliente y exportaciones.',
        icon: 'bar-chart',
    },
});

export const permissionDetails = (permission) =>
    DETAILS[permission] ?? { label: permission, description: '', icon: 'key' };

export const describePermissions = (permissions) => permissions.length
    ? permissions.map((permission) => permissionDetails(permission).label).join(', ')
    : 'Sin permisos de gestión';
