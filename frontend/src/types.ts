export type DistributionType = 'NORMAL' | 'EXPONENTIAL' | 'UNIFORM';
export type GenerationMethod = 'INVERSE' | 'REJECTION';

export interface SimulationRequest {
  distribution: DistributionType;
  method: GenerationMethod;
  sampleSize: number;
  mu: number;
  sigma: number;
  lambda: number;
  searchFrom: number;
  searchTo: number;
  step: number;
  epsilon: number;
  histogramBins: number;
}

export interface PointDto {
  x: number;
  y: number;
}

export interface HistogramBinDto {
  left: number;
  right: number;
  center: number;
  count: number;
  density: number;
}

export interface SimulationResponse {
  distributionLabel: string;
  methodLabel: string;
  sample: number[];
  pdfCurve: PointDto[];
  empiricalCdf: PointDto[];
  theoreticalCdf: PointDto[];
  histogram: HistogramBinDto[];
  lowerBound: number;
  upperBound: number;
  maxPdf: number;
  kolmogorovDn: number;
  kolmogorovKn: number;
  sampleSize: number;
}

export interface LabInfo {
  title: string;
  authors: string;
  tasks: string[];
}

export interface BothMethodsResponse {
  inverse: SimulationResponse;
  rejection: SimulationResponse;
}
