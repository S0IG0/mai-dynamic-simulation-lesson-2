package ru.mai.lab.service;

import org.springframework.stereotype.Service;
import ru.mai.lab.dto.SimulationRequest;
import ru.mai.lab.dto.SimulationResponse;
import ru.mai.lab.model.DistributionType;
import ru.mai.lab.model.GenerationMethod;

import java.util.ArrayList;
import java.util.List;

@Service
public class SimulationService {

    private final RandomGeneratorService generatorService;
    private final StatisticsService statisticsService;

    public SimulationService(RandomGeneratorService generatorService,
                             StatisticsService statisticsService) {
        this.generatorService = generatorService;
        this.statisticsService = statisticsService;
    }

    public SimulationResponse run(SimulationRequest request) {
        int bins = Math.min(request.getHistogramBins(), request.getSampleSize());
        if (bins < 5) {
            throw new IllegalArgumentException(
                    "Число интервалов гистограммы не может быть больше размера выборки n (минимум 5)");
        }
        request.setHistogramBins(bins);

        DistributionType type = request.getDistribution();
        double mu = request.getMu();
        double sigma = request.getSigma();
        double lambda = request.getLambda();

        double[] bounds = generatorService.findBounds(
                type, mu, sigma, lambda,
                request.getSearchFrom(), request.getSearchTo(),
                request.getStep(), request.getEpsilon());

        double lower = bounds[0];
        double upper = bounds[1];
        double maxPdf = generatorService.findMaxPdf(
                type, mu, sigma, lambda, lower, upper, request.getStep());

        boolean useInverse = request.getMethod() == GenerationMethod.INVERSE;
        List<Double> sample = generatorService.generateSample(
                type, mu, sigma, lambda, useInverse,
                lower, upper, request.getStep(), request.getEpsilon(),
                request.getSampleSize());

        List<StatisticsService.EmpiricalPoint> empirical =
                statisticsService.buildEmpiricalDistribution(sample);
        List<StatisticsService.HistogramBin> histogram =
                statisticsService.buildHistogram(sample, request.getHistogramBins());
        List<StatisticsService.TheoreticalCdfPoint> theoreticalCdf =
                statisticsService.buildTheoreticalCdf(type, mu, sigma, lambda, lower, upper, 200);
        List<RandomGeneratorService.PdfPoint> pdfCurve =
                generatorService.buildPdfCurve(type, mu, sigma, lambda, lower, upper, 200);

        StatisticsService.KolmogorovResult kolmogorov =
                statisticsService.kolmogorovTest(sample, type, mu, sigma, lambda);

        SimulationResponse response = new SimulationResponse();
        response.setDistributionLabel(DistributionFunctions.label(type));
        response.setMethodLabel(useInverse ? "Метод обратной функции" : "Метод исключения");
        response.setSample(sample);
        response.setPdfCurve(toPoints(pdfCurve));
        response.setEmpiricalCdf(toEmpirical(empirical));
        response.setTheoreticalCdf(toTheoretical(theoreticalCdf));
        response.setHistogram(toHistogram(histogram));
        response.setLowerBound(lower);
        response.setUpperBound(upper);
        response.setMaxPdf(maxPdf);
        response.setKolmogorovDn(kolmogorov.dN);
        response.setKolmogorovKn(kolmogorov.kN);
        response.setSampleSize(sample.size());
        return response;
    }

    public SimulationResponse runCompare(SimulationRequest request) {
        return run(request);
    }

    private List<SimulationResponse.PointDto> toPoints(List<RandomGeneratorService.PdfPoint> points) {
        List<SimulationResponse.PointDto> result = new ArrayList<SimulationResponse.PointDto>();
        for (RandomGeneratorService.PdfPoint p : points) {
            result.add(new SimulationResponse.PointDto(p.x, p.y));
        }
        return result;
    }

    private List<SimulationResponse.PointDto> toEmpirical(List<StatisticsService.EmpiricalPoint> points) {
        List<SimulationResponse.PointDto> result = new ArrayList<SimulationResponse.PointDto>();
        for (StatisticsService.EmpiricalPoint p : points) {
            result.add(new SimulationResponse.PointDto(p.x, p.f));
        }
        return result;
    }

    private List<SimulationResponse.PointDto> toTheoretical(List<StatisticsService.TheoreticalCdfPoint> points) {
        List<SimulationResponse.PointDto> result = new ArrayList<SimulationResponse.PointDto>();
        for (StatisticsService.TheoreticalCdfPoint p : points) {
            result.add(new SimulationResponse.PointDto(p.x, p.f));
        }
        return result;
    }

    private List<SimulationResponse.HistogramBinDto> toHistogram(List<StatisticsService.HistogramBin> bins) {
        List<SimulationResponse.HistogramBinDto> result = new ArrayList<SimulationResponse.HistogramBinDto>();
        for (StatisticsService.HistogramBin b : bins) {
            result.add(new SimulationResponse.HistogramBinDto(
                    b.left, b.right, b.center, b.count, b.density));
        }
        return result;
    }
}
