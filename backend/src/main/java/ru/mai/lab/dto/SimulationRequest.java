package ru.mai.lab.dto;

import ru.mai.lab.model.DistributionType;
import ru.mai.lab.model.GenerationMethod;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

public class SimulationRequest {

    @NotNull
    private DistributionType distribution = DistributionType.NORMAL;

    @NotNull
    private GenerationMethod method = GenerationMethod.INVERSE;

    @Min(10)
    @Max(10000)
    private int sampleSize = 1000;

    /** μ for normal, a for uniform, unused for exponential */
    private double mu = 0;

    /** σ for normal, b for uniform */
    private double sigma = 1;

    /** λ for exponential */
    private double lambda = 1;

    /** Lower search bound -A */
    private double searchFrom = -4;

    /** Upper search bound */
    private double searchTo = 4;

    /** Integration step Δy */
    private double step = 0.02;

    /** Tail threshold ε */
    private double epsilon = 0.001;

    /** Не больше размера выборки (проверяется в сервисе). */
    @Min(5)
    private int histogramBins = 30;

    public DistributionType getDistribution() {
        return distribution;
    }

    public void setDistribution(DistributionType distribution) {
        this.distribution = distribution;
    }

    public GenerationMethod getMethod() {
        return method;
    }

    public void setMethod(GenerationMethod method) {
        this.method = method;
    }

    public int getSampleSize() {
        return sampleSize;
    }

    public void setSampleSize(int sampleSize) {
        this.sampleSize = sampleSize;
    }

    public double getMu() {
        return mu;
    }

    public void setMu(double mu) {
        this.mu = mu;
    }

    public double getSigma() {
        return sigma;
    }

    public void setSigma(double sigma) {
        this.sigma = sigma;
    }

    public double getLambda() {
        return lambda;
    }

    public void setLambda(double lambda) {
        this.lambda = lambda;
    }

    public double getSearchFrom() {
        return searchFrom;
    }

    public void setSearchFrom(double searchFrom) {
        this.searchFrom = searchFrom;
    }

    public double getSearchTo() {
        return searchTo;
    }

    public void setSearchTo(double searchTo) {
        this.searchTo = searchTo;
    }

    public double getStep() {
        return step;
    }

    public void setStep(double step) {
        this.step = step;
    }

    public double getEpsilon() {
        return epsilon;
    }

    public void setEpsilon(double epsilon) {
        this.epsilon = epsilon;
    }

    public int getHistogramBins() {
        return histogramBins;
    }

    public void setHistogramBins(int histogramBins) {
        this.histogramBins = histogramBins;
    }
}
