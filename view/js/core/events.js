export const APP_REFRESH = 'app:refresh';

export const refreshApp = () => window.dispatchEvent(new CustomEvent(APP_REFRESH));
