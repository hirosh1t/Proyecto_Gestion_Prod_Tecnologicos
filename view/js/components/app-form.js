import { el } from '../core/dom.js';
import { setBusy } from './button.js';
import { createField } from './form-fields.js';
import { icon } from './icon.js';

const TOGGLES = ['radio', 'checkbox'];
const CHANGE_ONLY = [...TOGGLES, 'file', 'select-one'];

const serialize = (values) => JSON.stringify(values,
    (key, value) => value instanceof File ? `${value.name}:${value.size}` : value);

const isEmpty = (value) => {
    if (Array.isArray(value)) {
        return !value.length;
    }
    return typeof value === 'string' ? !value.trim() : !value;
};

let sequence = 0;

class AppForm extends HTMLElement {
    set config({ fields, submitButton, busyLabel, onSubmit, onSuccess, errorField, columns }) {
        this.fields = fields.map(createField);
        this.settings = { submitButton, busyLabel, onSubmit, onSuccess, errorField };
        this.busy = false;
        this.summary = el('div', { class: 'resumen-error', role: 'alert', tabindex: '-1', hidden: true });
        this.fieldset = el('fieldset', { class: columns && 'formulario-columnas' },
            this.fields.map((field) => field.container));
        this.form = el('form', {
            id: `formulario-${++sequence}`,
            novalidate: true,
            onSubmit: (event) => this.submit(event),
        }, this.summary, this.fieldset);

        submitButton.setAttribute('form', this.form.id);
        this.fields.forEach((field) => this.watch(field));
        this.replaceChildren(this.form);
        this.markClean();
    }

    get formId() {
        return this.form.id;
    }

    get isDirty() {
        return serialize(this.values()) !== this.initialValues;
    }

    get firstControl() {
        return this.fields.flatMap((field) => field.controls).find((control) => !control.readOnly);
    }

    markClean() {
        this.initialValues = serialize(this.values());
    }

    watch(field) {
        field.controls.forEach((control) => {
            control.addEventListener('blur', () => {
                if (control.value && !CHANGE_ONLY.includes(control.type)) {
                    this.validateField(field);
                }
            });
            control.addEventListener(CHANGE_ONLY.includes(control.type) ? 'change' : 'input', () => {
                this.summary.hidden = true;
                if (control.type === 'file' || control.getAttribute('aria-invalid') === 'true') {
                    this.validateField(field);
                }
            });
        });
    }

    values() {
        const data = new FormData(this.form);
        return Object.fromEntries(this.fields.map(({ definition: { name, type } }) => {
            if (type === 'checkboxes') {
                return [name, data.getAll(name)];
            }
            const value = data.get(name) ?? '';
            return [name, type === 'file' && !value.name ? null : value];
        }));
    }

    errorFor({ definition }, values) {
        const value = values[definition.name];
        if (isEmpty(value)) {
            return (definition.required ?? true)
                ? definition.requiredMessage ?? `Complete el campo «${definition.label}».`
                : null;
        }
        return definition.validate?.(value, values) ?? null;
    }

    validateField(field, values = this.values()) {
        const message = this.errorFor(field, values);
        field.showError(message);
        return !message;
    }

    validate() {
        const values = this.values();
        const invalid = this.fields.filter((field) => !this.validateField(field, values));
        invalid[0]?.controls[0].focus();
        return invalid.length === 0;
    }

    showServerError(error) {
        const name = this.settings.errorField?.(error.message);
        const field = this.fields.find(({ definition }) => definition.name === name);
        if (field) {
            field.showError(error.message);
            field.controls[0].focus();
            return;
        }
        this.summary.replaceChildren(icon('exclamation-triangle'), el('span', {}, error.message));
        this.summary.hidden = false;
        this.summary.focus();
    }

    async submit(event) {
        event.preventDefault();
        if (this.busy || !this.validate()) {
            return;
        }
        const values = this.values();
        this.setBusyState(true);
        try {
            await this.settings.onSubmit(values);
        } catch (error) {
            this.setBusyState(false);
            this.showServerError(error);
            return;
        }
        this.setBusyState(false);
        this.settings.onSuccess?.();
    }

    setBusyState(busy) {
        this.busy = busy;
        this.fieldset.disabled = busy;
        this.form.setAttribute('aria-busy', String(busy));
        this.summary.hidden = true;
        setBusy(this.settings.submitButton, busy, this.settings.busyLabel);
    }

    reset() {
        this.form.reset();
        this.fields.forEach((field) => {
            field.reset?.();
            field.showError(null);
        });
        this.markClean();
        this.firstControl?.focus();
    }
}

customElements.define('app-form', AppForm);

export const createForm = (config) => Object.assign(el('app-form'), { config });
