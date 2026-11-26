export const NAVIGATE = 'app:navigate';

export function navigate(url, { replace = false } = {}) {
    history[replace ? 'replaceState' : 'pushState'](null, '', url);
    window.dispatchEvent(new CustomEvent(NAVIGATE));
}

export function interceptLinks() {
    document.addEventListener('click', (event) => {
        const link = event.target.closest('a[href^="/"]');
        const modified = event.metaKey || event.ctrlKey || event.shiftKey || event.altKey || event.button !== 0;
        if (!link || modified || event.defaultPrevented || link.target) {
            return;
        }
        event.preventDefault();
        navigate(link.getAttribute('href'));
    });
}
