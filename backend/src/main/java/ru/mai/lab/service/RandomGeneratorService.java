package ru.mai.lab.service;

import org.springframework.stereotype.Service;
import ru.mai.lab.model.DistributionType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Service
public class RandomGeneratorService {

    private final Random random = new Random();

    /**
     * Method of inverse function via left-rectangle numerical integration (lab algorithm).
     * ∫_{-∞}^{η} p(y) dy = k, k ~ U[0,1].
     */
    public double generateInverse(DistributionType type, double mu, double sigma, double lambda,
                                  double lowerBound, double step, double epsilon, int maxSteps) {
        double k = random.nextDouble();
        double y = lowerBound;
        double s = 0;
        int steps = 0;

        while (s < k && steps < maxSteps) {
            s += DistributionFunctions.pdf(type, y, mu, sigma, lambda) * step;
            y += step;
            steps++;
        }
        return y;
    }

    /**
     * Rejection method (метод исключения) per lab manual.
     * y = (b-a)(k-0.5) + (b+a)/2, z ~ U[0,1], accept if z &lt; p(y)/M.
     */
    public double generateRejection(DistributionType type, double mu, double sigma, double lambda,
                                    double a, double b, double m, int maxAttempts) {
        for (int i = 0; i < maxAttempts; i++) {
            double kY = random.nextDouble();
            double y = (b - a) * (kY - 0.5) + (b + a) / 2.0;
            double z = random.nextDouble();
            double density = DistributionFunctions.pdf(type, y, mu, sigma, lambda);
            if (m > 0 && z < density / m) {
                return y;
            }
        }
        throw new IllegalStateException(
                "Не удалось сгенерировать значение методом исключения за " + maxAttempts + " попыток");
    }

    public List<Double> generateSample(DistributionType type, double mu, double sigma, double lambda,
                                       boolean useInverse, double lowerBound, double upperBound,
                                       double step, double epsilon, int sampleSize) {
        double m = findMaxPdf(type, mu, sigma, lambda, lowerBound, upperBound, step);
        List<Double> sample = new ArrayList<Double>(sampleSize);
        int maxAttempts = sampleSize * 5000;
        int maxSteps = (int) Math.ceil((upperBound - lowerBound) / step) + 10000;

        for (int i = 0; i < sampleSize; i++) {
            if (useInverse) {
                sample.add(generateInverse(type, mu, sigma, lambda, lowerBound, step, epsilon, maxSteps));
            } else {
                sample.add(generateRejection(type, mu, sigma, lambda, lowerBound, upperBound, m, maxAttempts));
            }
        }
        return sample;
    }

    public double findMaxPdf(DistributionType type, double mu, double sigma, double lambda,
                             double a, double b, double step) {
        double max = 0;
        for (double y = a; y <= b; y += step) {
            double p = DistributionFunctions.pdf(type, y, mu, sigma, lambda);
            if (p > max) {
                max = p;
            }
        }
        return max;
    }

    /**
     * Find integration/support bounds where p(y) &lt; epsilon (lab step 2 for rejection).
     */
    public double[] findBounds(DistributionType type, double mu, double sigma, double lambda,
                                 double searchFrom, double searchTo, double step, double epsilon) {
        double a = searchFrom;
        double b = searchTo;

        for (double y = searchFrom; y <= searchTo; y += step) {
            if (DistributionFunctions.pdf(type, y, mu, sigma, lambda) >= epsilon) {
                a = y;
                break;
            }
        }
        for (double y = searchTo; y >= searchFrom; y -= step) {
            if (DistributionFunctions.pdf(type, y, mu, sigma, lambda) >= epsilon) {
                b = y;
                break;
            }
        }
        return new double[]{a, b};
    }

    public List<PdfPoint> buildPdfCurve(DistributionType type, double mu, double sigma, double lambda,
                                        double a, double b, int points) {
        List<PdfPoint> curve = new ArrayList<PdfPoint>(points);
        double step = (b - a) / (points - 1);
        for (int i = 0; i < points; i++) {
            double y = a + i * step;
            curve.add(new PdfPoint(y, DistributionFunctions.pdf(type, y, mu, sigma, lambda)));
        }
        return curve;
    }

    public static class PdfPoint {
        public final double x;
        public final double y;

        public PdfPoint(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }
}
