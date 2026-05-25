package ru.mai.lab.dto;

import java.util.List;

public class SimulationResponse {

    private String distributionLabel;
    private String methodLabel;
    private List<Double> sample;
    private List<PointDto> pdfCurve;
    private List<PointDto> empiricalCdf;
    private List<PointDto> theoreticalCdf;
    private List<HistogramBinDto> histogram;
    private double lowerBound;
    private double upperBound;
    private double maxPdf;
    private double kolmogorovDn;
    private double kolmogorovKn;
    private int sampleSize;

    public String getDistributionLabel() {
        return distributionLabel;
    }

    public void setDistributionLabel(String distributionLabel) {
        this.distributionLabel = distributionLabel;
    }

    public String getMethodLabel() {
        return methodLabel;
    }

    public void setMethodLabel(String methodLabel) {
        this.methodLabel = methodLabel;
    }

    public List<Double> getSample() {
        return sample;
    }

    public void setSample(List<Double> sample) {
        this.sample = sample;
    }

    public List<PointDto> getPdfCurve() {
        return pdfCurve;
    }

    public void setPdfCurve(List<PointDto> pdfCurve) {
        this.pdfCurve = pdfCurve;
    }

    public List<PointDto> getEmpiricalCdf() {
        return empiricalCdf;
    }

    public void setEmpiricalCdf(List<PointDto> empiricalCdf) {
        this.empiricalCdf = empiricalCdf;
    }

    public List<PointDto> getTheoreticalCdf() {
        return theoreticalCdf;
    }

    public void setTheoreticalCdf(List<PointDto> theoreticalCdf) {
        this.theoreticalCdf = theoreticalCdf;
    }

    public List<HistogramBinDto> getHistogram() {
        return histogram;
    }

    public void setHistogram(List<HistogramBinDto> histogram) {
        this.histogram = histogram;
    }

    public double getLowerBound() {
        return lowerBound;
    }

    public void setLowerBound(double lowerBound) {
        this.lowerBound = lowerBound;
    }

    public double getUpperBound() {
        return upperBound;
    }

    public void setUpperBound(double upperBound) {
        this.upperBound = upperBound;
    }

    public double getMaxPdf() {
        return maxPdf;
    }

    public void setMaxPdf(double maxPdf) {
        this.maxPdf = maxPdf;
    }

    public double getKolmogorovDn() {
        return kolmogorovDn;
    }

    public void setKolmogorovDn(double kolmogorovDn) {
        this.kolmogorovDn = kolmogorovDn;
    }

    public double getKolmogorovKn() {
        return kolmogorovKn;
    }

    public void setKolmogorovKn(double kolmogorovKn) {
        this.kolmogorovKn = kolmogorovKn;
    }

    public int getSampleSize() {
        return sampleSize;
    }

    public void setSampleSize(int sampleSize) {
        this.sampleSize = sampleSize;
    }

    public static class PointDto {
        private double x;
        private double y;

        public PointDto() {
        }

        public PointDto(double x, double y) {
            this.x = x;
            this.y = y;
        }

        public double getX() {
            return x;
        }

        public void setX(double x) {
            this.x = x;
        }

        public double getY() {
            return y;
        }

        public void setY(double y) {
            this.y = y;
        }
    }

    public static class HistogramBinDto {
        private double left;
        private double right;
        private double center;
        private int count;
        private double density;

        public HistogramBinDto() {
        }

        public HistogramBinDto(double left, double right, double center, int count, double density) {
            this.left = left;
            this.right = right;
            this.center = center;
            this.count = count;
            this.density = density;
        }

        public double getLeft() {
            return left;
        }

        public void setLeft(double left) {
            this.left = left;
        }

        public double getRight() {
            return right;
        }

        public void setRight(double right) {
            this.right = right;
        }

        public double getCenter() {
            return center;
        }

        public void setCenter(double center) {
            this.center = center;
        }

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public double getDensity() {
            return density;
        }

        public void setDensity(double density) {
            this.density = density;
        }
    }
}
