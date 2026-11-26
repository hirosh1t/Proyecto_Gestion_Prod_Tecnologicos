import { notifyError, notifySuccess } from '../../components/app-alerts.js';
import { dataTable } from '../../components/app-data-table.js';
import { button } from '../../components/button.js';
import { confirmDialog } from '../../components/confirm-dialog.js';
import { openFormModal } from '../../components/form-modal.js';
import { page, statCard } from '../../components/page.js';
import { api } from '../../core/api.js';
import { el } from '../../core/dom.js';
import { normalize, plural } from '../../core/text.js';
import { minimumLength, notTaken } from '../../core/validators.js';

const DUPLICATE = 'Ya existe una categoría con ese nombre';

export async function categoriesPage() {
    let categories = [];
    const total = statCard({ iconName: 'tags', label: 'Categorías' });

    async function load() {
        categories = await api.getCategories();
        list.rows = categories;
        total.set(categories.length);
    }

    function openCategory(category) {
        const otherNames = () => categories
            .filter(({ id }) => id !== category?.id)
            .map(({ nombre }) => nombre);
        const available = notTaken(otherNames, DUPLICATE, normalize);
        openFormModal({
            title: category ? 'Editar categoría' : 'Nueva categoría',
            subtitle: 'Agrupa productos de una misma familia.',
            submitLabel: category ? 'Actualizar' : 'Crear categoría',
            iconName: 'check-lg',
            repeatable: !category,
            errorField: (message) => /categoría/i.test(message) ? 'nombre' : null,
            fields: [{
                name: 'nombre',
                label: 'Nombre de la categoría',
                maxLength: 50,
                value: category?.nombre,
                help: 'De 2 a 50 caracteres. Ejemplo: Sensores',
                validate: (value) => minimumLength(2)(value.trim()) ?? available(value),
            }],
            onSubmit: async (values) => {
                const name = values.nombre.trim();
                if (category) {
                    await api.renameCategory(category.id, values);
                } else {
                    await api.createCategory(values);
                }
                await load();
                list.reveal(categories.find(({ nombre }) => nombre === name)?.id);
                notifySuccess(`Categoría ${name} ${category ? 'actualizada' : 'creada'}.`);
            },
        });
    }

    async function remove({ id, nombre }) {
        const confirmed = await confirmDialog({
            title: `¿Eliminar la categoría ${nombre}?`,
            message: 'Dejará de estar disponible para clasificar productos. Esta acción no se puede deshacer.',
            confirmLabel: 'Eliminar categoría',
            cancelLabel: 'Conservar categoría',
            iconName: 'trash',
        });
        if (!confirmed) {
            return;
        }
        try {
            await api.deleteCategory(id);
            notifySuccess(`Categoría ${nombre} eliminada.`);
        } catch (error) {
            notifyError(error);
        }
        await load().catch(notifyError);
        document.querySelector('[data-shortcut="new"]')?.focus();
    }

    const actions = (category) => [
        el('div', { class: 'acciones' },
            button({
                label: 'Editar',
                iconName: 'pencil',
                variant: 'outline-secondary',
                small: true,
                'aria-label': `Editar la categoría ${category.nombre}`,
                onClick: () => openCategory(category),
            }),
            button({
                label: 'Eliminar',
                iconName: 'trash',
                variant: 'outline-danger',
                small: true,
                disabled: category.productos > 0,
                'aria-label': `Eliminar la categoría ${category.nombre}`,
                onClick: () => remove(category),
            })),
        category.productos > 0 && el('small', { class: 'nota' }, 'Tiene productos: no se puede eliminar.'),
    ].filter(Boolean);

    const list = dataTable({
        caption: 'Lista de categorías',
        searchLabel: 'Buscar categoría',
        noun: ['categoría'],
        rowKey: (category) => category.id,
        columns: [
            {
                title: 'Categoría',
                text: (category) => category.nombre,
                value: (category) => el('strong', {}, category.nombre),
            },
            {
                title: 'Productos',
                text: (category) => plural(category.productos, 'producto'),
                order: (category) => category.productos,
            },
            { title: 'Acciones', value: actions },
        ],
        empty: {
            iconName: 'tags',
            title: 'Aún no hay categorías',
            message: 'Cree la primera para poder registrar productos.',
            action: button({ label: 'Crear primera categoría', iconName: 'plus-lg', onClick: () => openCategory() }),
        },
    });

    await load();
    return page({
        title: 'Categorías',
        description: 'Clasifique los suministros técnicos por familias.',
        action: { label: 'Nueva categoría', iconName: 'plus-lg', run: () => openCategory() },
        stats: [total.element],
        content: list,
    });
}
