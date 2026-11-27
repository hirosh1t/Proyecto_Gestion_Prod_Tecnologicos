import { el } from './dom.js';

const RELEASE_DELAY = 10000;

export function saveFile(content, name) {
    const url = URL.createObjectURL(content);
    const link = el('a', { href: url, download: name, hidden: true });
    document.body.append(link);
    link.click();
    link.remove();
    setTimeout(() => URL.revokeObjectURL(url), RELEASE_DELAY);
}
