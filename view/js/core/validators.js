export const matching = (pattern, message) => (value) => pattern.test(value.trim()) ? null : message;

export const minimumLength = (length) => (value) =>
    value.length >= length ? null : `Use al menos ${length} caracteres. Lleva ${value.length}.`;

export const sameAs = (fieldName, message) => (value, values) => value === values[fieldName] ? null : message;

export const notTaken = (takenValues, message, transform) => (value) =>
    takenValues().some((taken) => transform(taken) === transform(value)) ? message : null;
