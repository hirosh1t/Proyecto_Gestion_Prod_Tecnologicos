export const APP_REFRESH = 'app:refresh';
export const CART_CHANGED = 'cart:changed';
export const SESSIONS_CLOSED = 'sessions:closed';

export const refreshApp = () => window.dispatchEvent(new CustomEvent(APP_REFRESH));

export const sessionsClosed = () => window.dispatchEvent(new CustomEvent(SESSIONS_CLOSED));

export const cartChanged = (units) => window.dispatchEvent(new CustomEvent(CART_CHANGED, { detail: units }));
