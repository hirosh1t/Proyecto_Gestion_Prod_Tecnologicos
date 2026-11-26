export const SESSION_EXPIRED = 'session:expired';

export class ApiError extends Error {
    constructor(status, message) {
        super(message);
        this.status = status;
    }
}

async function request(method, path, body) {
    const options = { method, headers: {} };
    if (method !== 'GET') {
        options.headers['Content-Type'] = 'application/json';
        options.body = JSON.stringify(body ?? {});
    }

    let response;
    let data;
    try {
        response = await fetch(`/api${path}`, options);
        const text = await response.text();
        data = text ? JSON.parse(text) : null;
    } catch {
        throw new ApiError(0, 'No hay conexión con el servidor. Verifique que la aplicación esté en ejecución e intente de nuevo.');
    }

    if (!response.ok) {
        if (response.status === 401 && !(method === 'POST' && path === '/sesion')) {
            window.dispatchEvent(new CustomEvent(SESSION_EXPIRED));
        }
        throw new ApiError(response.status, data?.error ?? 'Ocurrió un error inesperado. Intente de nuevo.');
    }
    return data;
}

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
