import type { DistributionType, SimulationRequest } from './types';

/** Параметры по умолчанию для наглядной демонстрации (гладкая гистограмма, близость к теории). */
export const DEMO_DEFAULTS: Record<DistributionType, SimulationRequest> = {
  NORMAL: {
    distribution: 'NORMAL',
    method: 'INVERSE',
    sampleSize: 1000,
    mu: 0,
    sigma: 1,
    lambda: 1,
    searchFrom: -4,
    searchTo: 4,
    step: 0.02,
    epsilon: 0.001,
    histogramBins: 30,
  },
  EXPONENTIAL: {
    distribution: 'EXPONENTIAL',
    method: 'INVERSE',
    sampleSize: 1000,
    mu: 0,
    sigma: 1,
    lambda: 1,
    searchFrom: 0,
    searchTo: 6,
    step: 0.02,
    epsilon: 0.001,
    histogramBins: 25,
  },
  UNIFORM: {
    distribution: 'UNIFORM',
    method: 'INVERSE',
    sampleSize: 1000,
    mu: -2,
    sigma: 2,
    lambda: 1,
    searchFrom: -2.5,
    searchTo: 2.5,
    step: 0.02,
    epsilon: 0.001,
    histogramBins: 20,
  },
};

export const defaultRequest = DEMO_DEFAULTS.NORMAL;
