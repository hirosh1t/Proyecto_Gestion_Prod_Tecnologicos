const NEGATIVE = 'El valor no puede ser negativo';
const IMAGE_TYPES = ['image/png', 'image/jpeg'];
const IMAGE_LIMIT = 2 * 1024 * 1024;

const nonNegative = (pattern, message) => (value) => {
    const text = value.trim().replace(',', '.');
    if (text.startsWith('-')) {
        return NEGATIVE;
    }
    return pattern.test(text) ? null : message;
};

export const price = nonNegative(/^\d{1,8}(\.\d{1,2})?$/, 'Escriba un precio con hasta 2 decimales. Ejemplo: 25.90');

export const stock = nonNegative(/^\d{1,7}$/, 'Escriba un número entero. Ejemplo: 10');

export const imageFile = (file) => {
    if (!IMAGE_TYPES.includes(file.type)) {
        return 'Solo se admiten imágenes JPG o PNG.';
    }
    return file.size > IMAGE_LIMIT ? 'La imagen supera los 2 MB.' : null;
};
