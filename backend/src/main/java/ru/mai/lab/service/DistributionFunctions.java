package ru.mai.lab.service;

import ru.mai.lab.model.DistributionType;

/**
 * PDF p(y), CDF F(y) and parameters for lab distributions.
 */
public final class DistributionFunctions {

    private DistributionFunctions() {
    }

    public static double pdf(DistributionType type, double y, double mu, double sigma, double lambda) {
        switch (type) {
            case NORMAL:
                return normalPdf(y, mu, sigma);
            case EXPONENTIAL:
                return exponentialPdf(y, lambda);
            case UNIFORM:
                return uniformPdf(y, mu, sigma);
            default:
                throw new IllegalArgumentException("Unknown distribution: " + type);
        }
    }

    public static double cdf(DistributionType type, double x, double mu, double sigma, double lambda) {
        switch (type) {
            case NORMAL:
                return normalCdf(x, mu, sigma);
            case EXPONENTIAL:
                return exponentialCdf(x, lambda);
            case UNIFORM:
                return uniformCdf(x, mu, sigma);
            default:
                throw new IllegalArgumentException("Unknown distribution: " + type);
        }
    }

    public static String label(DistributionType type) {
        switch (type) {
            case NORMAL:
                return "Нормальное N(μ, σ²)";
            case EXPONENTIAL:
                return "Экспоненциальное Exp(λ)";
            case UNIFORM:
                return "Равномерное U[a, b]";
            default:
                return type.name();
        }
    }

    private static double normalPdf(double y, double mu, double sigma) {
        double s2 = sigma * sigma;
        return Math.exp(-0.5 * (y - mu) * (y - mu) / s2) / (sigma * Math.sqrt(2.0 * Math.PI));
    }

    private static double normalCdf(double x, double mu, double sigma) {
        return 0.5 * (1.0 + erf((x - mu) / (sigma * Math.sqrt(2.0))));
    }

    private static double exponentialPdf(double y, double lambda) {
        if (y < 0) {
            return 0;
        }
        return lambda * Math.exp(-lambda * y);
    }

    private static double exponentialCdf(double x, double lambda) {
        if (x < 0) {
            return 0;
        }
        return 1.0 - Math.exp(-lambda * x);
    }

    /** mu = a (left bound), sigma = b (right bound) for uniform on [a,b]. */
    private static double uniformPdf(double y, double a, double b) {
        if (y < a || y > b || b <= a) {
            return 0;
        }
        return 1.0 / (b - a);
    }

    private static double uniformCdf(double x, double a, double b) {
        if (x < a) {
            return 0;
        }
        if (x >= b || b <= a) {
            return 1;
        }
        return (x - a) / (b - a);
    }

    /** Approximation of erf for Java 8 (no Math.erf). */
    private static double erf(double x) {
        double t = 1.0 / (1.0 + 0.3275911 * Math.abs(x));
        double y = 1.0 - (((((1.061405429 * t - 1.453152027) * t) + 1.421413741) * t
                - 0.284496736) * t + 0.254829592) * t * Math.exp(-x * x);
        return x < 0 ? -y : y;
    }
}
