package com.tns.calculator.services;

import com.tns.calculator.models.*;

public class BaseStationCalculator {

    public CalculationResult calculate(BaseStationInput input) {
        input.validate();

        double serviceArea = input.getServiceArea();
        double effectiveCoverage = input.getStationType().calculateEffectiveArea(input.getDensity());
        double radius = Math.sqrt(effectiveCoverage / Math.PI);

        // Базовый расчет
        int basicStationsCount = (int) Math.ceil(serviceArea / effectiveCoverage);

        // С учетом хэндовера (15% перекрытие)
        int stationsWithHandover = (int) Math.ceil(serviceArea / (effectiveCoverage * 0.85));

        // Оптимальное количество (гексагональная упаковка)
        double hexagonArea = (3 * Math.sqrt(3) / 2) * Math.pow(radius * 0.9, 2);
        int optimalStationsCount = (int) Math.ceil(serviceArea / hexagonArea);

        // Расчет пересечений (упрощенный)
        double totalOverlapArea = calculateOverlapArea(optimalStationsCount, radius);
        double coveragePercentage = Math.min(100, (effectiveCoverage * optimalStationsCount) / serviceArea * 100);

        return new CalculationResult(
                basicStationsCount,
                stationsWithHandover,
                optimalStationsCount,
                effectiveCoverage,
                radius,
                serviceArea,
                totalOverlapArea,
                coveragePercentage,
                input
        );
    }

    private double calculateOverlapArea(int stationsCount, double radius) {
        if (stationsCount <= 1) return 0;
        double overlapPerPair = Math.PI * radius * radius * 0.15; // 15% перекрытие
        return overlapPerPair * (stationsCount - 1);
    }

    public static class CalculationResult {
        private final int basicStationsCount;
        private final int stationsWithHandover;
        private final int optimalStationsCount;
        private final double effectiveCoveragePerStation;
        private final double coverageRadius;
        private final double totalServiceArea;
        private final double totalOverlapArea;
        private final double coveragePercentage;
        private final BaseStationInput input;

        public CalculationResult(int basicStationsCount, int stationsWithHandover,
                                 int optimalStationsCount, double effectiveCoveragePerStation,
                                 double coverageRadius, double totalServiceArea,
                                 double totalOverlapArea, double coveragePercentage,
                                 BaseStationInput input) {
            this.basicStationsCount = basicStationsCount;
            this.stationsWithHandover = stationsWithHandover;
            this.optimalStationsCount = optimalStationsCount;
            this.effectiveCoveragePerStation = effectiveCoveragePerStation;
            this.coverageRadius = coverageRadius;
            this.totalServiceArea = totalServiceArea;
            this.totalOverlapArea = totalOverlapArea;
            this.coveragePercentage = coveragePercentage;
            this.input = input;
        }

        public String getFormattedReport() {
            return String.format("""
                
                РЕЗУЛЬТАТЫ РАСЧЕТА БАЗОВЫХ СТАНЦИЙ
                
                Зона обслуживания: %.2f км²
                Тип БС: %s
                Стандарт: %s
                Частота: %d Гц
                Антенна: %s
                Хэндовер: %s
                Плотность застройки: %s
                
                Эффективная площадь БС: %.2f км²
                Радиус покрытия: %.2f км
                
                Базовый расчет: %d БС
                С учетом хэндовера (15%%): %d БС
                Оптимальное размещение: %d БС
                
                Покрытие территории: %.1f%%
                Площадь пересечений: %.2f км²
                
                """,
                    totalServiceArea,
                    input.getStationType().getName(),
                    input.getStationType().getStandard(),
                    input.getStationType().getFrequency(),
                    input.getStationType().getAntennaType(),
                    input.getStationType().getHandoverRange(),
                    input.getDensity().getName(),
                    effectiveCoveragePerStation,
                    coverageRadius,
                    basicStationsCount,
                    stationsWithHandover,
                    optimalStationsCount,
                    coveragePercentage,
                    totalOverlapArea
            );
        }

        // Геттеры
        public int getBasicStationsCount() { return basicStationsCount; }
        public int getStationsWithHandover() { return stationsWithHandover; }
        public int getOptimalStationsCount() { return optimalStationsCount; }
        public double getCoverageRadius() { return coverageRadius; }
        public double getCoveragePercentage() { return coveragePercentage; }
        public double getTotalOverlapArea() { return totalOverlapArea; }
    }
}