package ru.mai.lab.service;

import org.springframework.stereotype.Service;
import ru.mai.lab.model.DistributionType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class StatisticsService {

    /**
     * Empirical distribution: sort sample, F(X_i) = (i-1)/n (lab formula).
     */
    public List<EmpiricalPoint> buildEmpiricalDistribution(List<Double> sample) {
        List<Double> sorted = new ArrayList<Double>(sample);
        Collections.sort(sorted);
        int n = sorted.size();
        List<EmpiricalPoint> points = new ArrayList<EmpiricalPoint>(n);

        for (int i = 0; i < n; i++) {
            double x = sorted.get(i);
            double f = (double) i / n;
            points.add(new EmpiricalPoint(x, f));
        }
        return points;
    }

    public List<HistogramBin> buildHistogram(List<Double> sample, int binCount) {
        if (sample.isEmpty()) {
            return Collections.emptyList();
        }
        List<Double> sorted = new ArrayList<Double>(sample);
        Collections.sort(sorted);
        double min = sorted.get(0);
        double max = sorted.get(sorted.size() - 1);
        double width = (max - min) / binCount;
        if (width == 0) {
            width = 1.0;
        }

        int[] counts = new int[binCount];
        for (Double v : sample) {
            int idx = (int) ((v - min) / width);
            if (idx >= binCount) {
                idx = binCount - 1;
            }
            if (idx < 0) {
                idx = 0;
            }
            counts[idx]++;
        }

        List<HistogramBin> bins = new ArrayList<HistogramBin>(binCount);
        int n = sample.size();
        for (int i = 0; i < binCount; i++) {
            double left = min + i * width;
            double center = left + width / 2.0;
            double density = (double) counts[i] / (n * width);
            bins.add(new HistogramBin(left, left + width, center, counts[i], density));
        }
        return bins;
    }

    public List<TheoreticalCdfPoint> buildTheoreticalCdf(DistributionType type, double mu, double sigma,
                                                         double lambda, double a, double b, int points) {
        List<TheoreticalCdfPoint> curve = new ArrayList<TheoreticalCdfPoint>(points);
        double step = (b - a) / (points - 1);
        for (int i = 0; i < points; i++) {
            double x = a + i * step;
            curve.add(new TheoreticalCdfPoint(x, DistributionFunctions.cdf(type, x, mu, sigma, lambda)));
        }
        return curve;
    }

    /**
     * Kolmogorov distance D_n = sup_x |F_n(x) - F(x)| and K_n = sqrt(n) * D_n.
     */
    public KolmogorovResult kolmogorovTest(List<Double> sample, DistributionType type,
                                           double mu, double sigma, double lambda) {
        List<Double> sorted = new ArrayList<Double>(sample);
        Collections.sort(sorted);
        int n = sorted.size();
        double dMax = 0;

        for (int i = 0; i < n; i++) {
            double x = sorted.get(i);
            double fTheory = DistributionFunctions.cdf(type, x, mu, sigma, lambda);
            double fEmpirical = (double) (i + 1) / n;
            double fEmpiricalLeft = (double) i / n;

            double d1 = Math.abs(fEmpirical - fTheory);
            double d2 = Math.abs(fEmpiricalLeft - fTheory);
            dMax = Math.max(dMax, Math.max(d1, d2));
        }

        double kN = Math.sqrt(n) * dMax;
        return new KolmogorovResult(dMax, kN, n);
    }

    public static class EmpiricalPoint {
        public final double x;
        public final double f;

        public EmpiricalPoint(double x, double f) {
            this.x = x;
            this.f = f;
        }
    }

    public static class HistogramBin {
        public final double left;
        public final double right;
        public final double center;
        public final int count;
        public final double density;

        public HistogramBin(double left, double right, double center, int count, double density) {
            this.left = left;
            this.right = right;
            this.center = center;
            this.count = count;
            this.density = density;
        }
    }

    public static class TheoreticalCdfPoint {
        public final double x;
        public final double f;

        public TheoreticalCdfPoint(double x, double f) {
            this.x = x;
            this.f = f;
        }
    }

    public static class KolmogorovResult {
        public final double dN;
        public final double kN;
        public final int n;

        public KolmogorovResult(double dN, double kN, int n) {
            this.dN = dN;
            this.kN = kN;
            this.n = n;
        }
    }
}
