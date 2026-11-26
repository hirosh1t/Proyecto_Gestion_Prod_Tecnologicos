let lastCatalog = '/';

export const rememberCatalog = (url) => {
    lastCatalog = url;
};

export const catalogUrl = () => lastCatalog;
