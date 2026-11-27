import { el } from '../core/dom.js';
import { button } from './button.js';

function visiblePages(current, total) {
    const pages = [...new Set([1, current - 1, current, current + 1, total])]
        .filter((page) => page >= 1 && page <= total)
        .sort((a, b) => a - b);
    return pages.flatMap((page, index) => index && page - pages[index - 1] > 1 ? [null, page] : [page]);
}

export function pagination({ label, current, total, onSelect }) {
    const step = (text, iconName, target) => button({
        label: text,
        iconName,
        variant: 'outline-secondary',
        disabled: target < 1 || target > total,
        onClick: () => onSelect(target),
    });
    const number = (page) => page === null
        ? el('span', { class: 'paginas-salto', 'aria-hidden': 'true' }, '…')
        : button({
            label: String(page),
            variant: page === current ? 'primary' : 'outline-secondary',
            'aria-label': `Página ${page}`,
            'aria-current': page === current && 'page',
            onClick: () => onSelect(page),
        });

    return el('nav', { class: 'paginas', 'aria-label': label },
        step('Anterior', 'chevron-left', current - 1),
        visiblePages(current, total).map(number),
        step('Siguiente', 'chevron-right', current + 1));
}
