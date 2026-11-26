import { el } from '../core/dom.js';
import { normalize, plural } from '../core/text.js';
import { button } from './button.js';
import { icon } from './icon.js';
import { emptyState } from './states.js';

const PAGE_SIZE = 8;
const collator = new Intl.Collator('es', { numeric: true, sensitivity: 'base' });

const compareBy = ({ text, order }, a, b) => order ? order(a) - order(b) : collator.compare(text(a), text(b));

class AppDataTable extends HTMLElement {
    set config({ caption, columns, rowKey, rowClass, searchLabel, noun, empty }) {
        this.settings = { caption, columns, rowKey, rowClass, noun, empty };
        this.data = [];
        this.query = '';
        this.page = 0;
        this.sort = { index: 0, direction: 1 };
        this.search = el('input', {
            type: 'search',
            class: 'form-control',
            placeholder: searchLabel,
            'aria-label': searchLabel,
            'data-shortcut': 'search',
            onInput: (event) => {
                this.query = event.target.value;
                this.page = 0;
                this.draw();
            },
            onKeydown: (event) => {
                if (event.key === 'Escape') {
                    this.clearSearch();
                }
            },
        });
        this.count = el('p', { class: 'resultado-conteo', role: 'status' });
        this.body = el('div');
        this.toolbar = el('div', { class: 'panel-herramientas' },
            el('div', { class: 'buscador' }, icon('search'), this.search),
            this.count);
        this.replaceChildren(el('section', { class: 'panel', 'aria-label': caption }, this.toolbar, this.body));
    }

    set rows(rows) {
        this.data = rows;
        this.draw();
    }

    reveal(key) {
        this.query = '';
        this.search.value = '';
        const position = this.visibleRows().findIndex((row) => this.settings.rowKey(row) === key);
        this.page = Math.max(0, Math.floor(position / PAGE_SIZE));
        this.highlighted = key;
        this.draw();
        this.highlighted = null;
    }

    clearSearch() {
        this.query = '';
        this.search.value = '';
        this.page = 0;
        this.draw();
        this.search.focus();
    }

    visibleRows() {
        const query = normalize(this.query);
        const { columns } = this.settings;
        const { index, direction } = this.sort;
        return this.data
            .filter((row) => columns.some(({ text }) => text && normalize(text(row)).includes(query)))
            .sort((a, b) => direction * compareBy(columns[index], a, b));
    }

    draw() {
        const rows = this.visibleRows();
        const pages = Math.max(1, Math.ceil(rows.length / PAGE_SIZE));
        this.page = Math.min(this.page, pages - 1);
        this.toolbar.hidden = this.data.length === 0;
        this.count.textContent = this.query
            ? `${rows.length} de ${plural(this.data.length, ...this.settings.noun)}`
            : plural(this.data.length, ...this.settings.noun);

        if (!this.data.length) {
            this.body.replaceChildren(emptyState(this.settings.empty));
        } else if (!rows.length) {
            this.body.replaceChildren(emptyState({
                iconName: 'search',
                title: 'Sin resultados',
                message: `Nada coincide con «${this.query}». Revise la escritura o borre la búsqueda.`,
                action: button({ label: 'Borrar búsqueda', variant: 'outline-secondary', onClick: () => this.clearSearch() }),
            }));
        } else {
            const start = this.page * PAGE_SIZE;
            const pageRows = rows.slice(start, start + PAGE_SIZE);
            this.body.replaceChildren(...[
                this.createTable(pageRows),
                pages > 1 && this.createPagination(start, pageRows.length, rows.length, pages),
            ].filter(Boolean));
        }
    }

    createTable(rows) {
        const { columns, caption, rowKey, rowClass } = this.settings;
        return el('table', { class: 'tabla' },
            el('caption', { class: 'visually-hidden' }, caption),
            el('thead', {}, el('tr', {}, columns.map((column, index) => this.createHeader(column, index)))),
            el('tbody', {}, rows.map((row) => el('tr', {
                class: [rowClass?.(row), rowKey(row) === this.highlighted && 'fila-nueva'].filter(Boolean).join(' ') || false,
            },
                columns.map(({ title, value, text }) => el('td', { 'data-label': title },
                    el('div', {}, value ? value(row) : text(row))))))));
    }

    createHeader({ title, text, sortable = Boolean(text) }, index) {
        if (!sortable) {
            return el('th', { scope: 'col' }, title);
        }
        const active = this.sort.index === index;
        const ascending = this.sort.direction === 1;
        const sortIcon = active ? (ascending ? 'sort-up' : 'sort-down') : 'arrow-down-up';
        return el('th', { scope: 'col', 'aria-sort': active && (ascending ? 'ascending' : 'descending') },
            el('button', {
                type: 'button',
                class: 'ordenar',
                title: `Ordenar por ${title.toLowerCase()}`,
                onClick: () => {
                    this.sort = { index, direction: active ? -this.sort.direction : 1 };
                    this.draw();
                    this.querySelectorAll('thead th')[index].querySelector('button').focus();
                },
            }, title, icon(sortIcon)));
    }

    createPagination(start, shown, total, pages) {
        const move = (step) => {
            this.page += step;
            this.draw();
            const controls = [...this.querySelectorAll('.paginacion .btn')];
            const preferred = controls[step < 0 ? 0 : 1];
            (preferred.disabled ? controls.find((control) => !control.disabled) : preferred)?.focus();
        };
        return el('nav', { class: 'paginacion', 'aria-label': 'Paginación' },
            el('span', { class: 'resultado-conteo' }, `${start + 1}–${start + shown} de ${total}`),
            button({
                label: 'Anterior',
                iconName: 'chevron-left',
                variant: 'outline-secondary',
                small: true,
                disabled: this.page === 0,
                onClick: () => move(-1),
            }),
            button({
                label: 'Siguiente',
                iconName: 'chevron-right',
                variant: 'outline-secondary',
                small: true,
                disabled: this.page === pages - 1,
                onClick: () => move(1),
            }));
    }
}

customElements.define('app-data-table', AppDataTable);

export const dataTable = (config) => Object.assign(el('app-data-table'), { config });
