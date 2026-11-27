import { notifySuccess } from '../../components/app-alerts.js';
import { dataTable } from '../../components/app-data-table.js';
import { identity } from '../../components/badges.js';
import { button } from '../../components/button.js';
import { customerErrorField, customerFields } from '../../components/customer-fields.js';
import { openFormModal } from '../../components/form-modal.js';
import { page, statCard } from '../../components/page.js';
import { api } from '../../core/api.js';
import { el } from '../../core/dom.js';
import { money } from '../../core/format.js';
import { PERMISSIONS } from '../../core/permissions.js';

const data = (value) => el('span', { class: 'dato' }, value);

const PURCHASE_COLUMNS = [
    { title: 'Pedidos', text: (customer) => String(customer.pedidos), order: (customer) => customer.pedidos },
    { title: 'Total comprado', text: (customer) => money(customer.consumo), order: (customer) => customer.consumo },
];

export async function customersPage({ session }) {
    const showsPurchases = session.permisos.includes(PERMISSIONS.VIEW_REPORTS);
    let customers = [];
    const total = statCard({ iconName: 'people', label: 'Clientes registrados' });
    const documentOf = (customer) => [customer.tipoDocumento, customer.documento].filter(Boolean).join(' ');
    const taken = (property) => () => customers.map((customer) => customer[property]).filter(Boolean);

    const openRegistration = () => openFormModal({
        title: 'Nuevo cliente',
        subtitle: 'Todos los campos son obligatorios. El cliente ingresará con su correo y contraseña.',
        submitLabel: 'Registrar cliente',
        iconName: 'check-lg',
        columns: true,
        size: 'lg',
        errorField: customerErrorField,
        fields: customerFields({ takenDocuments: taken('documento'), takenEmails: taken('email') }),
        onSubmit: async ({ confirmacion, ...customer }) => {
            await api.createCustomer(customer);
            await load();
            list.reveal(customer.documento.trim().toUpperCase());
            notifySuccess(`Cliente ${customer.nombre.trim()} registrado.`);
        },
    });

    const list = dataTable({
        caption: 'Lista de clientes',
        searchLabel: 'Buscar por nombre, documento, correo o teléfono',
        noun: ['cliente'],
        rowKey: (customer) => customer.documento,
        columns: [
            { title: 'Nombre', text: (customer) => customer.nombre, value: (customer) => identity(customer.nombre) },
            { title: 'Documento', text: documentOf, value: (customer) => data(documentOf(customer)) },
            { title: 'Correo', text: (customer) => customer.email ?? 'Sin registrar' },
            { title: 'Teléfono', text: (customer) => customer.telefono, value: (customer) => data(customer.telefono) },
            ...(showsPurchases ? PURCHASE_COLUMNS : []),
        ],
        empty: {
            iconName: 'people',
            title: 'Aún no hay clientes',
            message: 'Registre el primero para verlo en esta lista.',
            action: button({ label: 'Registrar primer cliente', iconName: 'person-plus', onClick: openRegistration }),
        },
    });

    async function load() {
        customers = await (showsPurchases ? api.getCustomerReport() : api.getCustomers());
        list.rows = customers;
        total.set(customers.length);
    }

    await load();
    return page({
        title: 'Clientes',
        description: 'Consulte y registre los clientes de la tienda.',
        action: { label: 'Nuevo cliente', iconName: 'person-plus', run: openRegistration },
        stats: [total.element],
        content: list,
    });
}
