import type { FormInstance } from 'antd';
import type { Rule } from 'antd/es/form';

const toNum = (value: unknown): number | null => {
  if (value === null || value === undefined || value === '') {
    return null;
  }
  const n = typeof value === 'number' ? value : Number(value);
  return Number.isNaN(n) ? null : n;
};

export const requiredNumber = (label: string): Rule => ({
  validator: (_rule, value: unknown) => {
    if (toNum(value) === null) {
      return Promise.reject(new Error(`Укажите ${label}`));
    }
    return Promise.resolve();
  },
});

export const minNumber = (min: number, label: string): Rule => ({
  validator: (_rule, value: unknown) => {
    const n = toNum(value);
    if (n === null) {
      return Promise.resolve();
    }
    if (n <= min) {
      return Promise.reject(new Error(`${label} должно быть больше ${min}`));
    }
    return Promise.resolve();
  },
});

/** Сравнение границ поиска — через form, т.к. 3-й аргумент validator в antd ненадёжен */
export const createBoundsRule = (form: FormInstance): Rule => ({
  validator: async () => {
    const from = toNum(form.getFieldValue('searchFrom'));
    const to = toNum(form.getFieldValue('searchTo'));
    if (from === null || to === null) {
      return Promise.resolve();
    }
    if (to <= from) {
      return Promise.reject(new Error('Правая граница поиска должна быть больше левой'));
    }
    return Promise.resolve();
  },
});

export const createUniformBoundsRule = (form: FormInstance): Rule => ({
  validator: async () => {
    const a = toNum(form.getFieldValue('mu'));
    const b = toNum(form.getFieldValue('sigma'));
    if (a === null || b === null) {
      return Promise.resolve();
    }
    if (b <= a) {
      return Promise.reject(new Error('b должно быть больше a'));
    }
    return Promise.resolve();
  },
});
