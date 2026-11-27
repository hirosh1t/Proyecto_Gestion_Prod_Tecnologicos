const currency = new Intl.NumberFormat('es-PE', { style: 'currency', currency: 'PEN' });

const moment = new Intl.DateTimeFormat('es-PE', { dateStyle: 'medium', timeStyle: 'short' });
const limaDay = new Intl.DateTimeFormat('en-CA', { timeZone: 'America/Lima' });

export const money = (amount) => currency.format(amount);

export const dateTime = (localIso) => moment.format(new Date(localIso));

export const today = () => limaDay.format(new Date());

export const toDecimal = (text) => Number(String(text).trim().replace(',', '.'));

export const toBase64 = (file) => new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.addEventListener('load', () => resolve(reader.result.split(',')[1]));
    reader.addEventListener('error', () => reject(new Error('La imagen no se pudo leer.')));
    reader.readAsDataURL(file);
});
