package com.fitness.service;

import com.fitness.entity.FitnessData;
import com.fitness.entity.User;
import com.fitness.repository.FitnessDataRepository;
import com.fitness.repository.UserRepository;
import com.fitness.validation.ValidationEngine;
import com.fitness.validation.ValidationResult;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class FitnessDataService {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MM-dd");

    private final FitnessDataRepository repository;
    private final UserRepository userRepository;
    private final ValidationEngine validationEngine;

    public FitnessDataService(FitnessDataRepository repository, UserRepository userRepository, ValidationEngine validationEngine) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.validationEngine = validationEngine;
    }

    public ValidationResult save(FitnessData data) {
        ValidationResult result = validationEngine.validate(data);
        if (result.isSuccess()) {
            repository.save(data);
        }
        return result;
    }

    public List<FitnessData> query(String q) {
        return repository.findByStudentIdContainingOrNameContaining(q, q);
    }

    public List<FitnessData> queryByRole(String q, String role, String username) {
        Optional<String> accessibleStudentId = resolveAccessibleStudentId(role, username);
        if (accessibleStudentId.isPresent()) {
            return repository.findByStudentIdContaining(accessibleStudentId.get());
        }
        String keyword = q == null ? "" : q.trim();
        if (keyword.isBlank()) {
            return List.of();
        }
        return repository.findByStudentIdContainingOrNameContaining(keyword, keyword);
    }

    public List<FitnessData> advancedQuery(String studentId, String classId, String testItem, LocalDateTime startDate, LocalDateTime endDate) {
        return repository.findByMultipleConditions(studentId, classId, testItem, startDate, endDate);
    }

    public List<FitnessData> advancedQueryByRole(String studentId, String classId, String testItem, LocalDateTime startDate, LocalDateTime endDate, String role, String username) {
        Optional<String> accessibleStudentId = resolveAccessibleStudentId(role, username);
        if (accessibleStudentId.isPresent()) {
            return repository.findByMultipleConditions(accessibleStudentId.get(), null, testItem, startDate, endDate);
        }
        return advancedQuery(studentId, classId, testItem, startDate, endDate);
    }

    public Map<String, Object> getStats() {
        return summarizeStats(repository.findAll());
    }

    public Map<String, Object> getStatsByRole(String role, String username) {
        Optional<String> accessibleStudentId = resolveAccessibleStudentId(role, username);
        if (accessibleStudentId.isPresent()) {
            return summarizeStats(repository.findByStudentIdContaining(accessibleStudentId.get()));
        }
        return getStats();
    }

    public Map<String, Object> getTrendAnalysis(LocalDateTime start, LocalDateTime end) {
        return buildTrendAnalysis(repository.findByTestDateBetween(start, end));
    }

    public Map<String, Object> getTrendAnalysisByRole(LocalDateTime start, LocalDateTime end, String role, String username) {
        Optional<String> accessibleStudentId = resolveAccessibleStudentId(role, username);
        if (accessibleStudentId.isPresent()) {
            List<FitnessData> data = repository.findByStudentIdContaining(accessibleStudentId.get()).stream()
                .filter(item -> item.getTestDate() != null)
                .filter(item -> !item.getTestDate().isBefore(start) && !item.getTestDate().isAfter(end))
                .collect(Collectors.toList());
            return buildTrendAnalysis(data);
        }
        return getTrendAnalysis(start, end);
    }

    public Map<String, Object> getAnalysisSummaryByRole(String role, String username) {
        List<FitnessData> accessibleData = getAccessibleData(role, username);
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusDays(30);

        List<FitnessData> trendData = accessibleData.stream()
            .filter(item -> item.getTestDate() != null)
            .filter(item -> !item.getTestDate().isBefore(start) && !item.getTestDate().isAfter(end))
            .collect(Collectors.toList());

        Map<String, Long> itemDistribution = accessibleData.stream()
            .filter(item -> item.getTestItem() != null && !item.getTestItem().isBlank())
            .collect(Collectors.groupingBy(FitnessData::getTestItem, LinkedHashMap::new, Collectors.counting()));

        Map<String, Long> scoreDistribution = new LinkedHashMap<>();
        scoreDistribution.put("优秀", 0L);
        scoreDistribution.put("良好", 0L);
        scoreDistribution.put("及格", 0L);
        scoreDistribution.put("不及格", 0L);

        accessibleData.stream()
            .map(FitnessData::getScore)
            .filter(Objects::nonNull)
            .forEach(score -> scoreDistribution.compute(resolveScoreLevel(score), (key, value) -> value == null ? 1L : value + 1));

        Map<String, Object> correlation = buildCorrelationSummary(accessibleData);

        return Map.of(
            "stats", summarizeStats(accessibleData),
            "trend", buildTrendPoints(trendData),
            "itemDistribution", toChartPairs(itemDistribution),
            "scoreDistribution", toChartPairs(scoreDistribution),
            "correlation", correlation
        );
    }

    private Optional<String> resolveAccessibleStudentId(String role, String username) {
        if (!"STUDENT".equals(role)) {
            return Optional.empty();
        }

        return userRepository.findByUsername(username)
            .map(User::getStudentId)
            .filter(studentId -> studentId != null && !studentId.isBlank());
    }

    private List<FitnessData> getAccessibleData(String role, String username) {
        return resolveAccessibleStudentId(role, username)
            .map(repository::findByStudentIdContaining)
            .orElseGet(repository::findAll);
    }

    private Map<String, Object> summarizeStats(List<FitnessData> all) {
        double avgHeight = all.stream().filter(d -> d.getHeight() != null).mapToDouble(FitnessData::getHeight).average().orElse(0);
        double avgWeight = all.stream().filter(d -> d.getWeight() != null).mapToDouble(FitnessData::getWeight).average().orElse(0);
        return Map.of(
            "total", all.size(),
            "avgHeight", Math.round(avgHeight),
            "avgWeight", Math.round(avgWeight * 10) / 10.0
        );
    }

    private Map<String, Object> buildTrendAnalysis(List<FitnessData> data) {
        return Map.of("trend", buildTrendPoints(data));
    }

    private List<Map<String, Object>> buildTrendPoints(List<FitnessData> data) {
        Map<String, List<FitnessData>> grouped = data.stream()
            .filter(item -> item.getTestDate() != null)
            .collect(Collectors.groupingBy(d -> d.getTestDate().toLocalDate().toString()));

        List<Map<String, Object>> trend = new ArrayList<>();
        grouped.forEach((date, records) -> {
            double avg = records.stream()
                .filter(r -> r.getScore() != null)
                .mapToDouble(FitnessData::getScore)
                .average()
                .orElse(0);

            Map<String, Object> point = new LinkedHashMap<>();
            point.put("date", date);
            point.put("label", DATE_FORMATTER.format(records.get(0).getTestDate()));
            point.put("avgScore", Math.round(avg * 10) / 10.0);
            trend.add(point);
        });

        trend.sort(Comparator.comparing(item -> item.get("date").toString()));
        return trend;
    }

    private List<Map<String, Object>> toChartPairs(Map<String, Long> source) {
        return source.entrySet().stream()
            .map(entry -> createNamedMetric(entry.getKey(), entry.getValue()))
            .collect(Collectors.toList());
    }

    private Map<String, Object> buildCorrelationSummary(List<FitnessData> data) {
        double heightScore = calculateCorrelation(data, FitnessData::getHeight, FitnessData::getScore);
        double weightScore = calculateCorrelation(data, FitnessData::getWeight, FitnessData::getScore);
        double heightWeight = calculateCorrelation(data, FitnessData::getHeight, FitnessData::getWeight);

        List<Map<String, Object>> indicators = List.of(
            createIndicator("身高-成绩", heightScore, formatCorrelation(heightScore)),
            createIndicator("体重-成绩", weightScore, formatCorrelation(weightScore)),
            createIndicator("身高-体重", heightWeight, formatCorrelation(heightWeight))
        );

        Map<String, Double> itemAverageScores = data.stream()
            .filter(item -> item.getTestItem() != null && !item.getTestItem().isBlank())
            .filter(item -> item.getScore() != null)
            .collect(Collectors.groupingBy(FitnessData::getTestItem, LinkedHashMap::new, Collectors.averagingDouble(FitnessData::getScore)));

        Optional<Map.Entry<String, Double>> bestItem = itemAverageScores.entrySet().stream()
            .max(Map.Entry.comparingByValue());
        Optional<Map.Entry<String, Double>> lowestItem = itemAverageScores.entrySet().stream()
            .min(Map.Entry.comparingByValue());

        return Map.of(
            "indicators", indicators,
            "bestItem", bestItem.map(entry -> createNamedMetric(entry.getKey(), roundToOneDecimal(entry.getValue()))).orElseGet(this::createEmptyMetric),
            "lowestItem", lowestItem.map(entry -> createNamedMetric(entry.getKey(), roundToOneDecimal(entry.getValue()))).orElseGet(this::createEmptyMetric)
        );
    }

    private Map<String, Object> createIndicator(String name, double value, String label) {
        Map<String, Object> indicator = new LinkedHashMap<>();
        indicator.put("name", name);
        indicator.put("value", value);
        indicator.put("label", label);
        return indicator;
    }

    private Map<String, Object> createNamedMetric(String name, Object value) {
        Map<String, Object> metric = new LinkedHashMap<>();
        metric.put("name", name);
        metric.put("value", value);
        return metric;
    }

    private Map<String, Object> createEmptyMetric() {
        return createNamedMetric("暂无", 0.0);
    }

    private double calculateCorrelation(List<FitnessData> data, Function<FitnessData, Double> xGetter, Function<FitnessData, Double> yGetter) {
        List<double[]> pairs = data.stream()
            .map(item -> new double[]{valueOrNaN(xGetter.apply(item)), valueOrNaN(yGetter.apply(item))})
            .filter(pair -> !Double.isNaN(pair[0]) && !Double.isNaN(pair[1]))
            .collect(Collectors.toList());

        if (pairs.size() < 2) {
            return 0.0;
        }

        double avgX = pairs.stream().mapToDouble(pair -> pair[0]).average().orElse(0.0);
        double avgY = pairs.stream().mapToDouble(pair -> pair[1]).average().orElse(0.0);

        double numerator = 0.0;
        double sumSquareX = 0.0;
        double sumSquareY = 0.0;

        for (double[] pair : pairs) {
            double diffX = pair[0] - avgX;
            double diffY = pair[1] - avgY;
            numerator += diffX * diffY;
            sumSquareX += diffX * diffX;
            sumSquareY += diffY * diffY;
        }

        double denominator = Math.sqrt(sumSquareX * sumSquareY);
        if (denominator == 0.0) {
            return 0.0;
        }

        return roundToTwoDecimals(numerator / denominator);
    }

    private double valueOrNaN(Double value) {
        return value == null ? Double.NaN : value;
    }

    private String formatCorrelation(double value) {
        double absolute = Math.abs(value);
        if (absolute >= 0.7) {
            return value > 0 ? "强正相关" : "强负相关";
        }
        if (absolute >= 0.4) {
            return value > 0 ? "中等正相关" : "中等负相关";
        }
        if (absolute >= 0.2) {
            return value > 0 ? "弱正相关" : "弱负相关";
        }
        return "相关性较弱";
    }

    private double roundToOneDecimal(double value) {
        return Math.round(value * 10) / 10.0;
    }

    private double roundToTwoDecimals(double value) {
        return Math.round(value * 100) / 100.0;
    }

    private String resolveScoreLevel(Double score) {
        if (score >= 90) {
            return "优秀";
        }
        if (score >= 80) {
            return "良好";
        }
        if (score >= 60) {
            return "及格";
        }
        return "不及格";
    }
}
