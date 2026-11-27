export const SESSION_EXPIRED = 'session:expired';

export class ApiError extends Error {
    constructor(status, message) {
        super(message);
        this.status = status;
    }
}

const OFFLINE = 'No hay conexión con el servidor. Verifique que la aplicación esté en ejecución e intente de nuevo.';
const UNEXPECTED = 'Ocurrió un error inesperado. Intente de nuevo.';

async function send(method, path, body, read) {
    const options = { method, headers: {} };
    if (method !== 'GET') {
        options.headers['Content-Type'] = 'application/json';
        options.body = JSON.stringify(body ?? {});
    }

    let response;
    let data;
    try {
        response = await fetch(`/api${path}`, options);
        if (response.ok) {
            data = await read(response);
        } else {
            data = await response.json();
        }
    } catch {
        throw new ApiError(0, OFFLINE);
    }

    if (!response.ok) {
        if (response.status === 401 && !(method === 'POST' && path === '/sesion')) {
            window.dispatchEvent(new CustomEvent(SESSION_EXPIRED));
        }
        throw new ApiError(response.status, data?.error ?? UNEXPECTED);
    }
    return data;
}

const readJson = async (response) => {
    const text = await response.text();
    return text ? JSON.parse(text) : null;
};

const readFile = async (response) => ({
    content: await response.blob(),
    name: /filename="([^"]+)"/.exec(response.headers.get('Content-Disposition') ?? '')?.[1] ?? 'reporte',
});

const request = (method, path, body) => send(method, path, body, readJson);

const segment = encodeURIComponent;

export const api = {
    getStatus: () => request('GET', '/estado'),
    createAdmin: (credentials) => request('POST', '/administrador', credentials),
    login: (credentials) => request('POST', '/sesion', credentials),
    logout: () => request('DELETE', '/sesion'),
    register: (customer) => request('POST', '/registro', customer),

    getProfile: () => request('GET', '/perfil'),
    updateProfile: (profile) => request('PUT', '/perfil', profile),

    getCatalog: (filters) => request('GET', `/catalogo?${new URLSearchParams(filters)}`),
    getProductSheet: (code) => request('GET', `/catalogo/${segment(code)}`),

    requestRecovery: (correo) => request('POST', '/recuperacion', { correo }),
    resetPassword: (reset) => request('POST', '/recuperacion/clave', reset),

    getCart: () => request('GET', '/carrito'),
    addToCart: (codigo, cantidad) => request('POST', '/carrito/items', { codigo, cantidad }),
    setCartQuantity: (code, cantidad) => request('PUT', `/carrito/items/${segment(code)}`, { cantidad }),
    removeFromCart: (code) => request('DELETE', `/carrito/items/${segment(code)}`),
    emptyCart: () => request('DELETE', '/carrito'),
    checkout: (total) => request('POST', '/ventas', { total }),
    getOrders: () => request('GET', '/pedidos'),
    getOrder: (number) => request('GET', `/pedidos/${segment(number)}`),

    getSalesReport: (range) => request('GET', `/reportes/ventas?${new URLSearchParams(range)}`),
    getTopProducts: () => request('GET', '/reportes/productos'),
    getCustomerReport: () => request('GET', '/reportes/clientes'),
    downloadReport: (report, filters) =>
        send('GET', `/exportaciones/${segment(report)}?${new URLSearchParams(filters)}`, undefined, readFile),

    getProducts: () => request('GET', '/productos'),
    createProduct: (product) => request('POST', '/productos', product),
    updateProduct: (code, product) => request('PUT', `/productos/${segment(code)}`, product),
    setProductStock: (code, stock) => request('PUT', `/productos/${segment(code)}/stock`, { stock }),
    setProductActive: (code, activo) => request('PUT', `/productos/${segment(code)}/estado`, { activo }),

    getCategories: () => request('GET', '/categorias'),
    createCategory: (category) => request('POST', '/categorias', category),
    renameCategory: (id, category) => request('PUT', `/categorias/${segment(id)}`, category),
    deleteCategory: (id) => request('DELETE', `/categorias/${segment(id)}`),

    getCustomers: () => request('GET', '/clientes'),
    createCustomer: (customer) => request('POST', '/clientes', customer),

    getUsers: () => request('GET', '/usuarios'),
    createUser: (user) => request('POST', '/usuarios', user),
    assignRole: (email, rol) => request('PUT', `/usuarios/${segment(email)}/rol`, { rol }),

    getRoles: () => request('GET', '/roles'),
    createRole: (role) => request('POST', '/roles', role),
    deleteRole: (name) => request('DELETE', `/roles/${segment(name)}`),
    getPermissions: () => request('GET', '/permisos'),
};
