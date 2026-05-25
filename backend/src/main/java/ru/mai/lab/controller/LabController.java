package ru.mai.lab.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mai.lab.dto.LabInfoResponse;
import ru.mai.lab.dto.SimulationRequest;
import ru.mai.lab.dto.SimulationResponse;
import ru.mai.lab.model.GenerationMethod;
import ru.mai.lab.service.SimulationService;

import javax.validation.Valid;
import java.util.Arrays;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"})
public class LabController {

    private static final String LAB_TITLE =
            "Лабораторная работа 1. Моделирование случайных величин с заданной плотностью распределения";

    private static final String AUTHORS =
            "Сделана студентами Чибиток Д.С и Малышев И.Н группа М30-108-СВ";

    private final SimulationService simulationService;

    public LabController(SimulationService simulationService) {
        this.simulationService = simulationService;
    }

    @GetMapping("/info")
    public LabInfoResponse info() {
        return new LabInfoResponse(LAB_TITLE, AUTHORS, Arrays.asList(
                "Смоделировать выборку методом обратной функции (численное интегрирование методом левых прямоугольников)",
                "Смоделировать выборку методом исключения",
                "Построить гистограмму распределения по сгенерированной выборке",
                "Построить выборочную функцию распределения F(x_i) = (i-1)/n",
                "Проверить гипотезу о соответствии выборки теоретическому закону критерием Колмогорова (D_n, K_n)"
        ));
    }

    @PostMapping("/simulate")
    public ResponseEntity<SimulationResponse> simulate(@Valid @RequestBody SimulationRequest request) {
        return ResponseEntity.ok(simulationService.run(request));
    }

    @PostMapping("/simulate/both")
    public ResponseEntity<BothMethodsResponse> simulateBoth(@Valid @RequestBody SimulationRequest request) {
        request.setMethod(GenerationMethod.INVERSE);
        SimulationResponse inverse = simulationService.run(request);
        request.setMethod(GenerationMethod.REJECTION);
        SimulationResponse rejection = simulationService.run(request);
        return ResponseEntity.ok(new BothMethodsResponse(inverse, rejection));
    }

    public static class BothMethodsResponse {
        private SimulationResponse inverse;
        private SimulationResponse rejection;

        public BothMethodsResponse(SimulationResponse inverse, SimulationResponse rejection) {
            this.inverse = inverse;
            this.rejection = rejection;
        }

        public SimulationResponse getInverse() {
            return inverse;
        }

        public void setInverse(SimulationResponse inverse) {
            this.inverse = inverse;
        }

        public SimulationResponse getRejection() {
            return rejection;
        }

        public void setRejection(SimulationResponse rejection) {
            this.rejection = rejection;
        }
    }
}
