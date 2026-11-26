import { el } from '../core/dom.js';
import { icon } from './icon.js';

let sequence = 0;

export function createField(definition) {
    const id = `campo-${definition.name}-${++sequence}`;
    const isGroup = definition.type === 'checkboxes' || definition.type === 'radios';
    const error = el('p', { id: `${id}-error`, class: 'campo-error', hidden: true });
    const help = definition.help && el('p', { id: `${id}-ayuda`, class: 'campo-ayuda' }, definition.help);
    const describedBy = [help && `${id}-ayuda`, `${id}-error`].filter(Boolean).join(' ');

    const { container, controls, reset } = isGroup
        ? createGroup(definition, id, describedBy)
        : createSingle(definition, id, describedBy);
    container.append(...[help, error].filter(Boolean));
    container.classList.toggle('campo-ancho', Boolean(definition.wide));

    return {
        definition,
        container,
        controls,
        reset,
        showError(message) {
            error.replaceChildren(...(message ? [icon('exclamation-circle'), el('span', {}, message)] : []));
            error.hidden = !message;
            controls.forEach((control) => {
                control.classList.toggle('is-invalid', Boolean(message));
                control.setAttribute('aria-invalid', String(Boolean(message)));
            });
        },
    };
}

function createControl(definition, attributes) {
    if (definition.type === 'select') {
        return el('select', { ...attributes, class: 'form-select' },
            el('option', { value: '' }, definition.placeholder ?? 'Seleccione…'),
            definition.options.map(({ value, label }) => el('option', {
                value,
                selected: String(value) === String(definition.value),
            }, label)));
    }
    const shared = {
        ...attributes,
        class: 'form-control',
        placeholder: definition.placeholder,
        maxlength: definition.maxLength,
        readonly: definition.readOnly,
    };
    if (definition.type === 'textarea') {
        return el('textarea', { ...shared, rows: definition.rows ?? 4 }, definition.value ?? '');
    }
    return el('input', {
        ...shared,
        type: definition.type ?? 'text',
        accept: definition.accept,
        inputmode: definition.inputMode,
        value: definition.value,
        spellcheck: 'false',
    });
}

function createSingle(definition, id, describedBy) {
    const control = createControl(definition, {
        id,
        name: definition.name,
        required: definition.required ?? true,
        'aria-describedby': describedBy,
        autocomplete: definition.autocomplete ?? 'off',
    });
    const label = el('label', { for: id, class: 'form-label' }, definition.label);
    const wrap = (...children) => ({
        container: el('div', { class: 'campo' }, label, children),
        controls: [control],
    });

    if (definition.type === 'password') {
        return withPassword(control, wrap);
    }
    if (definition.type === 'file') {
        return withPreview(definition, control, wrap);
    }
    return wrap(control);
}

function withPassword(control, wrap) {
    const capsWarning = el('p', { class: 'campo-aviso', hidden: true },
        icon('capslock'), el('span', {}, 'Bloq Mayús está activado.'));
    const detectCapsLock = (event) => {
        capsWarning.hidden = !event.getModifierState?.('CapsLock');
    };
    control.addEventListener('keydown', detectCapsLock);
    control.addEventListener('keyup', detectCapsLock);
    return wrap(el('div', { class: 'input-group' }, control, createReveal(control)), capsWarning);
}

function withPreview(definition, control, wrap) {
    const preview = el('img', { class: 'vista-previa', alt: 'Vista previa de la imagen', hidden: true });
    const display = (source) => {
        if (preview.src.startsWith('blob:')) {
            URL.revokeObjectURL(preview.src);
        }
        preview.hidden = !source;
        if (source) {
            preview.src = source;
        } else {
            preview.removeAttribute('src');
        }
    };
    const reset = () => display(definition.currentImage);
    control.addEventListener('change', () => {
        const [file] = control.files;
        if (file?.type.startsWith('image/')) {
            display(URL.createObjectURL(file));
        } else {
            reset();
        }
    });
    reset();
    return { ...wrap(control, preview), reset };
}

function createReveal(control) {
    const toggle = el('button', {
        type: 'button',
        class: 'btn btn-outline-secondary btn-icono',
        'aria-label': 'Mostrar contraseña',
        'aria-pressed': 'false',
    }, icon('eye'));
    toggle.addEventListener('click', () => {
        const reveal = control.type === 'password';
        control.type = reveal ? 'text' : 'password';
        toggle.setAttribute('aria-pressed', String(reveal));
        toggle.replaceChildren(icon(reveal ? 'eye-slash' : 'eye'));
    });
    return toggle;
}

function createGroup(definition, id, describedBy) {
    const type = definition.type === 'radios' ? 'radio' : 'checkbox';
    const controls = definition.options.map((option) => el('input', {
        type,
        name: definition.name,
        value: option.value,
        class: 'form-check-input',
        'aria-describedby': describedBy,
    }));
    const container = el('fieldset', { class: 'campo' },
        el('legend', { class: 'form-label fs-6' }, definition.label),
        el('div', { class: 'opciones' },
            definition.options.map((option, index) => el('label', { class: 'opcion' },
                controls[index],
                el('span', {},
                    el('strong', {}, option.label),
                    option.description && el('small', {}, option.description))))));
    return { container, controls };
}
