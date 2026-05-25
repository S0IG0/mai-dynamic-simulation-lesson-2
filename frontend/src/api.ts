import axios from 'axios';
import type { BothMethodsResponse, LabInfo, SimulationRequest, SimulationResponse } from './types';

const client = axios.create({
  baseURL: '/api',
});

export async function fetchLabInfo(): Promise<LabInfo> {
  const { data } = await client.get<LabInfo>('/info');
  return data;
}

export async function runSimulation(req: SimulationRequest): Promise<SimulationResponse> {
  const { data } = await client.post<SimulationResponse>('/simulate', req);
  return data;
}

export async function runBothMethods(req: SimulationRequest): Promise<BothMethodsResponse> {
  const { data } = await client.post<BothMethodsResponse>('/simulate/both', req);
  return data;
}
