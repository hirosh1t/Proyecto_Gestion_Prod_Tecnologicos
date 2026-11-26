import { notifySuccess } from '../../components/app-alerts.js';
import { openFormModal } from '../../components/form-modal.js';
import { api } from '../../core/api.js';
import { toBase64, toDecimal } from '../../core/format.js';
import { imageFile, price, stock } from '../../core/product-validators.js';
import { normalize } from '../../core/text.js';
import { matching, notTaken } from '../../core/validators.js';

const CODE_PATTERN = /^[A-Za-z0-9][A-Za-z0-9_-]{2,29}$/;
const DUPLICATE_CODE = 'El código SKU ya pertenece a otro producto registrado';

const errorField = (message) => {
    const matches = [
        [/SKU/, 'codigo'],
        [/imagen/i, 'imagen'],
        [/categoría/i, 'categoriaId'],
        [/especificación/i, 'especificacion'],
        [/precio/i, 'precio'],
        [/stock/i, 'stock'],
        [/nombre/i, 'nombre'],
    ];
    return matches.find(([pattern]) => pattern.test(message))?.[1] ?? null;
};

const stockField = (label, value) => ({
    name: 'stock',
    label,
    inputMode: 'numeric',
    maxLength: 8,
    value,
    validate: stock,
});

function dataFields({ categories, product, codeField, extra = [] }) {
    return [
        codeField,
        {
            name: 'categoriaId',
            label: 'Categoría',
            type: 'select',
            value: product?.categoriaId,
            options: categories.map(({ id, nombre }) => ({ value: id, label: nombre })),
        },
        { name: 'nombre', label: 'Nombre', maxLength: 120, wide: true, value: product?.nombre },
        {
            name: 'precio',
            label: 'Precio (S/)',
            inputMode: 'decimal',
            maxLength: 12,
            value: product?.precio,
            validate: price,
        },
        ...extra,
        {
            name: 'especificacion',
            label: 'Especificaciones técnicas',
            type: 'textarea',
            rows: 5,
            maxLength: 2000,
            wide: true,
            value: product?.especificacion,
            help: 'Una característica por línea. Ejemplo: Voltaje: 5 V',
        },
        {
            name: 'imagen',
            label: product?.imagen ? 'Reemplazar imagen (opcional)' : 'Imagen (opcional)',
            type: 'file',
            accept: '.jpg,.jpeg,.png,image/png,image/jpeg',
            required: false,
            wide: true,
            currentImage: product?.imagen && `/${product.imagen}`,
            help: 'JPG o PNG de hasta 2 MB.',
            validate: imageFile,
        },
    ];
}

const payload = async ({ categoriaId, precio, imagen, ...values }) => ({
    ...values,
    categoriaId: Number(categoriaId),
    precio: toDecimal(precio),
    imagen: imagen ? await toBase64(imagen) : null,
});

export function openProductRegistration({ categories, products, onSaved }) {
    const format = matching(CODE_PATTERN, 'Use de 3 a 30 letras, números, guion o guion bajo, sin espacios.');
    const available = notTaken(() => products.map((product) => product.codigo), DUPLICATE_CODE, normalize);
    openFormModal({
        title: 'Nuevo producto',
        subtitle: 'Solo la imagen es opcional.',
        submitLabel: 'Registrar producto',
        iconName: 'check-lg',
        columns: true,
        size: 'lg',
        errorField,
        fields: dataFields({
            categories,
            codeField: {
                name: 'codigo',
                label: 'Código SKU',
                maxLength: 30,
                help: 'Único. Se guarda en mayúsculas.',
                validate: (value) => format(value) ?? available(value),
            },
            extra: [stockField('Stock inicial')],
        }),
        onSubmit: async (values) => {
            const product = await payload(values);
            await api.createProduct({ ...product, stock: Number(values.stock) });
            await onSaved(values.codigo.trim().toUpperCase());
            notifySuccess(`Producto ${values.nombre.trim()} registrado.`);
        },
    });
}

export function openProductEdition({ categories, product, onSaved }) {
    openFormModal({
        title: 'Editar producto',
        subtitle: 'Las existencias se cambian con la opción «Stock».',
        submitLabel: 'Actualizar',
        iconName: 'check-lg',
        columns: true,
        size: 'lg',
        repeatable: false,
        errorField,
        fields: dataFields({
            categories,
            product,
            codeField: { name: 'codigo', label: 'Código SKU', readOnly: true, value: product.codigo },
        }),
        onSubmit: async ({ codigo, ...values }) => {
            await api.updateProduct(codigo, await payload(values));
            await onSaved(codigo);
            notifySuccess(`Producto ${values.nombre.trim()} actualizado.`);
        },
    });
}

export function openStockAdjustment({ product, onSaved }) {
    openFormModal({
        title: 'Ajustar stock',
        subtitle: `${product.nombre} (${product.codigo})`,
        submitLabel: 'Confirmar ajuste',
        iconName: 'check-lg',
        repeatable: false,
        errorField,
        fields: [{ ...stockField('Nuevo stock', product.stock), help: `Stock actual: ${product.stock}` }],
        onSubmit: async (values) => {
            const quantity = Number(values.stock);
            await api.setProductStock(product.codigo, quantity);
            await onSaved(product.codigo);
            notifySuccess(`Stock de ${product.nombre}: ${quantity}.`);
        },
    });
}
