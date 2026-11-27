import { api } from '../core/api.js';
import { el } from '../core/dom.js';
import { saveFile } from '../core/download.js';
import { notifyError, notifySuccess } from './app-alerts.js';
import { button, setBusy } from './button.js';

const FORMATS = [
    ['pdf', 'Exportar a PDF', 'file-earmark-pdf'],
    ['csv', 'Exportar a CSV', 'filetype-csv'],
];

export function exportButtons({ report, subject, filters = () => ({}) }) {
    const exportTo = async (control, formato) => {
        setBusy(control, true, 'Generando…');
        try {
            const { content, name } = await api.downloadReport(report, { formato, ...filters() });
            saveFile(content, name);
            notifySuccess(`Archivo ${name} descargado.`);
        } catch (error) {
            notifyError(error);
        }
        setBusy(control, false);
    };

    return el('div', { class: 'acciones' }, FORMATS.map(([format, label, iconName]) => button({
        label,
        iconName,
        variant: 'outline-secondary',
        'aria-label': `${label}: ${subject}`,
        onClick: (event) => exportTo(event.currentTarget, format),
    })));
}
