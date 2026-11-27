import { PERMISSIONS } from './core/permissions.js';
import { cartPage } from './pages/cart/cart-page.js';
import { catalogPage } from './pages/catalog/catalog-page.js';
import { ordersPage } from './pages/orders/orders-page.js';
import { receiptPage } from './pages/orders/receipt-page.js';
import { recoveryPage } from './pages/auth/recovery-page.js';
import { resetPage } from './pages/auth/reset-page.js';
import { reportsPage } from './pages/reports/reports-page.js';
import { categoriesPage } from './pages/categories/categories-page.js';
import { customersPage } from './pages/customers/customers-page.js';
import { loginPage } from './pages/auth/login-page.js';
import { productPage } from './pages/catalog/product-page.js';
import { productsPage } from './pages/products/products-page.js';
import { profilePage } from './pages/customers/profile-page.js';
import { registerPage } from './pages/auth/register-page.js';
import { rolesPage } from './pages/access/roles-page.js';
import { usersPage } from './pages/access/users-page.js';

export const LOGIN_PATH = '/ingresar';

const ROUTES = [
    { pattern: '/', title: 'Catálogo', page: catalogPage },
    { pattern: '/productos/:codigo', title: 'Ficha técnica', page: productPage },
    { pattern: LOGIN_PATH, title: 'Iniciar sesión', page: loginPage, access: 'guest', focus: 'input' },
    { pattern: '/registro', title: 'Crear cuenta', page: registerPage, access: 'guest', focus: 'select' },
    { pattern: '/recuperar', title: 'Recuperar contraseña', page: recoveryPage, access: 'guest', focus: 'input' },
    { pattern: '/restablecer', title: 'Nueva contraseña', page: resetPage, focus: 'input' },
    { pattern: '/perfil', title: 'Mi perfil', page: profilePage, access: 'customer' },
    { pattern: '/carrito', title: 'Carrito de compras', page: cartPage, access: 'customer' },
    { pattern: '/mis-pedidos', title: 'Mis Pedidos', page: ordersPage, access: 'customer' },
    { pattern: '/pedidos/:numero', title: 'Comprobante', page: receiptPage, access: 'customer' },
    { pattern: '/admin', access: 'staff' },
    {
        pattern: '/admin/productos',
        title: 'Productos',
        icon: 'box-seam',
        access: 'staff',
        permission: PERMISSIONS.MANAGE_CATALOG,
        page: productsPage,
        help: [
            'Use «Nuevo producto» para registrar código SKU, datos, precio, stock e imagen.',
            '«Editar» cambia los datos y el precio. «Stock» ajusta las existencias.',
            'Un producto inactivo no aparece en el catálogo público, pero se conserva.',
            'Las filas con «Stock Crítico» tienen 5 unidades o menos.',
        ],
    },
    {
        pattern: '/admin/categorias',
        title: 'Categorías',
        icon: 'tags',
        access: 'staff',
        permission: PERMISSIONS.MANAGE_CATALOG,
        page: categoriesPage,
        help: [
            'Las categorías agrupan los productos por familia.',
            'Una categoría con productos no se puede eliminar. Cambie antes esos productos de categoría.',
        ],
    },
    {
        pattern: '/admin/clientes',
        title: 'Clientes',
        icon: 'people',
        access: 'staff',
        permission: PERMISSIONS.REGISTER_CUSTOMERS,
        page: customersPage,
        help: [
            'Use «Nuevo cliente» para registrar sus datos y una contraseña inicial.',
            'Escriba en el buscador para filtrar la lista. Las tildes y mayúsculas no importan.',
            'El correo y el documento no se pueden repetir.',
        ],
    },
    {
        pattern: '/admin/usuarios',
        title: 'Usuarios',
        icon: 'person-gear',
        access: 'staff',
        permission: PERMISSIONS.MANAGE_ACCESS,
        page: usersPage,
        help: [
            'Use «Nuevo usuario» para crear una cuenta del personal y elegir su rol.',
            'Cambie el rol desde la lista. El cambio se guarda de inmediato y puede deshacerlo desde el aviso.',
            'Siempre debe quedar al menos un usuario con control de accesos.',
        ],
    },
    {
        pattern: '/admin/roles',
        title: 'Roles',
        icon: 'diagram-3',
        access: 'staff',
        permission: PERMISSIONS.MANAGE_ACCESS,
        page: rolesPage,
        help: [
            'Un rol define qué secciones puede usar una persona.',
            'Para eliminar un rol, primero cambie el rol de los usuarios que lo tienen.',
            'Los roles ADMIN y CLIENTE son del sistema y no se eliminan.',
        ],
    },
    {
        pattern: '/admin/reportes',
        title: 'Reportes',
        icon: 'bar-chart',
        access: 'staff',
        permission: PERMISSIONS.VIEW_REPORTS,
        page: reportsPage,
        help: [
            'Elija la fecha inicial y final y use «Consultar» para ver pedidos e ingresos del periodo.',
            'El ranking de productos se ordena por unidades vendidas.',
            '«Exportar a PDF» y «Exportar a CSV» descargan el reporte. El de ventas usa las fechas elegidas.',
        ],
    },
];

const matchers = ROUTES.map((route) => ({
    route,
    expression: new RegExp(`^${route.pattern.replace(/:(\w+)/g, '(?<$1>[^/]+)')}$`),
}));

export function matchRoute(path) {
    for (const { route, expression } of matchers) {
        const match = expression.exec(path);
        if (match) {
            return { route, params: { ...match.groups } };
        }
    }
    return null;
}

export const adminRoutesFor = (permissions) =>
    ROUTES.filter(({ permission }) => permission && permissions.includes(permission));

export const homeFor = ({ permisos }) => adminRoutesFor(permisos)[0]?.pattern ?? '/';
