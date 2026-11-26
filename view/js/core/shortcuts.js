const isTyping = (target) => target.matches('input, textarea, select, [contenteditable]');
const isDialogOpen = () => document.querySelector('.modal.show, .offcanvas-lg.show') !== null;

export const SHORTCUTS = Object.freeze([
    { key: 'N', description: 'Agregar un registro en la página actual' },
    { key: '/', description: 'Buscar en la página' },
    { key: '1 – 5', description: 'Ir a una sección del menú' },
    { key: '?', description: 'Abrir la ayuda' },
    { key: 'Esc', description: 'Cerrar la ventana abierta' },
]);

export function initShortcuts({ openHelp }) {
    document.addEventListener('keydown', (event) => {
        if (event.ctrlKey || event.metaKey || event.altKey || isTyping(event.target) || isDialogOpen()) {
            return;
        }
        const key = event.key.toLowerCase();
        if (key === '/') {
            const search = document.querySelector('[data-shortcut="search"]');
            if (search) {
                event.preventDefault();
                search.focus();
            }
            return;
        }
        if (document.body.dataset.layout !== 'panel') {
            return;
        }
        if (key === '?') {
            event.preventDefault();
            openHelp();
        } else if (key === 'n') {
            event.preventDefault();
            document.querySelector('[data-shortcut="new"]')?.click();
        } else if (/^[1-9]$/.test(key)) {
            document.querySelector(`[data-shortcut="nav-${key}"]`)?.click();
        }
    });
}
