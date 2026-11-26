import { el } from '../core/dom.js';

export const icon = (name) => el('i', { class: `bi bi-${name}`, 'aria-hidden': 'true' });
