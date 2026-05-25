import {
  Bar,
  CartesianGrid,
  ComposedChart,
  Legend,
  Line,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import type { SimulationResponse } from '../types';

interface ChartsProps {
  data: SimulationResponse;
}

export function Charts({ data }: ChartsProps) {
  const histogramData = data.histogram.map((b) => ({
    center: b.center,
    density: b.density,
    pdf: interpolatePdf(data.pdfCurve, b.center),
  }));

  const cdfData = mergeCdf(data.theoreticalCdf, data.empiricalCdf);

  return (
    <>
      <ResponsiveContainer width="100%" height={320}>
        <ComposedChart data={histogramData} margin={{ top: 8, right: 16, left: 8, bottom: 8 }}>
          <CartesianGrid strokeDasharray="3 3" />
          <XAxis dataKey="center" type="number" domain={['auto', 'auto']} tickFormatter={(v) => v.toFixed(2)} />
          <YAxis />
          <Tooltip formatter={(v) => (typeof v === 'number' ? v.toFixed(4) : String(v))} />
          <Legend />
          <Bar dataKey="density" name="Гистограмма (выборка)" fill="#1677ff" opacity={0.75} />
          <Line
            type="monotone"
            dataKey="pdf"
            name="Теоретическая плотность p(y)"
            stroke="#ff4d4f"
            dot={false}
            strokeWidth={2}
          />
        </ComposedChart>
      </ResponsiveContainer>

      <ResponsiveContainer width="100%" height={320}>
        <ComposedChart data={cdfData} margin={{ top: 8, right: 16, left: 8, bottom: 8 }}>
          <CartesianGrid strokeDasharray="3 3" />
          <XAxis dataKey="x" type="number" domain={['auto', 'auto']} tickFormatter={(v) => v.toFixed(2)} />
          <YAxis domain={[0, 1]} />
          <Tooltip formatter={(v) => (typeof v === 'number' ? v.toFixed(4) : String(v))} />
          <Legend />
          <Line
            type="stepAfter"
            dataKey="empirical"
            name="Выборочная F_n(x)"
            stroke="#1677ff"
            dot={false}
            strokeWidth={2}
          />
          <Line
            type="monotone"
            dataKey="theoretical"
            name="Теоретическая F(x)"
            stroke="#52c41a"
            dot={false}
            strokeWidth={2}
          />
        </ComposedChart>
      </ResponsiveContainer>
    </>
  );
}

function interpolatePdf(curve: { x: number; y: number }[], x: number): number {
  if (curve.length === 0) return 0;
  let best = curve[0];
  let minDist = Math.abs(curve[0].x - x);
  for (const p of curve) {
    const d = Math.abs(p.x - x);
    if (d < minDist) {
      minDist = d;
      best = p;
    }
  }
  return best.y;
}

function mergeCdf(
  theoretical: { x: number; y: number }[],
  empirical: { x: number; y: number }[],
) {
  const xs = new Set<number>();
  theoretical.forEach((p) => xs.add(p.x));
  empirical.forEach((p) => xs.add(p.x));
  const sorted = Array.from(xs).sort((a, b) => a - b);
  return sorted.map((x) => ({
    x,
    theoretical: lookup(theoretical, x),
    empirical: lookupEmpirical(empirical, x),
  }));
}

function lookup(points: { x: number; y: number }[], x: number): number | null {
  let last: number | null = null;
  for (const p of points) {
    if (p.x <= x) last = p.y;
    else break;
  }
  return last;
}

function lookupEmpirical(points: { x: number; y: number }[], x: number): number | null {
  let last: number | null = null;
  for (const p of points) {
    if (p.x <= x) last = p.y;
  }
  return last;
}
