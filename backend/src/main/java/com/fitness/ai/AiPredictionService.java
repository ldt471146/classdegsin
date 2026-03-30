package com.fitness.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.entity.FitnessData;
import com.fitness.entity.RoleEnum;
import com.fitness.entity.User;
import com.fitness.repository.FitnessDataRepository;
import com.fitness.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.Comparator;

@Service
public class AiPredictionService {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final int MAX_RECORDS = 12;
    private static final int MAX_GROUP_RECORDS = 40;
    private static final long CACHE_TTL_SECONDS = 60;
    private static final String OUTPUT_TEMPLATE = "一、整体判断\n二、优势与短板\n三、趋势预测\n四、训练建议";
    private static final String RATE_LIMIT_CODE = "1302";

    private final FitnessDataRepository fitnessDataRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final Map<String, CacheEntry> predictionCache;

    @Value("${app.ai.bigmodel.api-key:}")
    private String apiKey;

    @Value("${app.ai.bigmodel.model:GLM-4-Flash-250414}")
    private String model;

    @Value("${app.ai.bigmodel.base-url:https://open.bigmodel.cn/api/paas/v4/chat/completions}")
    private String baseUrl;

    public AiPredictionService(FitnessDataRepository fitnessDataRepository, UserRepository userRepository, ObjectMapper objectMapper) {
        this.fitnessDataRepository = fitnessDataRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newHttpClient();
        this.predictionCache = new ConcurrentHashMap<>();
    }

    public Map<String, Object> predict(String role, String username, AiPredictionRequest request) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("AI 功能未配置，请先设置 BIGMODEL_API_KEY 环境变量");
        }

        String mode = normalizeMode(role, request == null ? null : request.getMode(), request == null ? null : request.getStudentId());
        PredictionContext context = buildPredictionContext(role, username, request, mode);
        if (context.records().isEmpty()) {
            throw new IllegalArgumentException("当前分析范围内暂无可用于预测的体测数据");
        }

        String prompt = buildPrompt(context, request == null ? null : request.getFocus());
        String cacheKey = buildCacheKey(mode, context.scopeKey(), request == null ? null : request.getFocus());
        CacheEntry cached = predictionCache.get(cacheKey);
        if (cached != null && !cached.isExpired()) {
            return cached.payload();
        }
        String prediction = invokeBigModel(prompt);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("mode", mode);
        result.put("scope", context.scope());
        if (context.student() != null) {
            User targetUser = context.student();
            result.put("student", Map.of(
                    "studentId", targetUser.getStudentId() == null ? "" : targetUser.getStudentId(),
                    "realName", targetUser.getRealName() == null ? "" : targetUser.getRealName(),
                    "classId", targetUser.getClassId() == null ? "" : targetUser.getClassId(),
                    "college", targetUser.getCollege() == null ? "" : targetUser.getCollege(),
                    "gender", targetUser.getGender() == null ? "" : targetUser.getGender()
            ));
        } else {
            result.put("student", null);
        }
        result.put("recordCount", context.records().size());
        result.put("model", model);
        result.put("prediction", prediction);
        predictionCache.put(cacheKey, new CacheEntry(result));
        return result;
    }

    private String normalizeMode(String role, String requestedMode, String studentId) {
        if ("STUDENT".equals(role)) {
            return "single";
        }
        String mode = requestedMode == null ? "" : requestedMode.trim().toLowerCase();
        if (mode.isBlank()) {
            return (studentId != null && !studentId.isBlank()) ? "single" : "all";
        }
        if (List.of("single", "all", "group").contains(mode)) {
            return mode;
        }
        return "all";
    }

    private String buildCacheKey(String mode, String scopeKey, String focus) {
        return mode + "::" + (scopeKey == null ? "" : scopeKey.trim()) + "::" + (focus == null ? "" : focus.trim());
    }

    private PredictionContext buildPredictionContext(String role, String username, AiPredictionRequest request, String mode) {
        if ("single".equals(mode)) {
            User student = resolveTargetUser(role, username, request == null ? null : request.getStudentId());
            List<FitnessData> records = fitnessDataRepository.findByStudentIdOrderByTestDateDesc(student.getStudentId());
            Map<String, Object> scope = new LinkedHashMap<>();
            scope.put("label", "单个学生分析");
            scope.put("studentCount", 1);
            scope.put("classId", emptyFallback(student.getClassId(), ""));
            scope.put("gender", emptyFallback(student.getGender(), ""));
            scope.put("description", emptyFallback(student.getRealName(), "未命名学生") + "（" + emptyFallback(student.getStudentId(), "未填写学号") + "）");
            return new PredictionContext(student, records, scope, student.getStudentId());
        }

        List<User> students = userRepository.findByRoleOrderByStudentIdAsc(RoleEnum.STUDENT);
        if ("group".equals(mode)) {
            String classId = request == null ? null : request.getClassId();
            String gender = request == null ? null : request.getGender();
            students = students.stream()
                    .filter(student -> classId == null || classId.isBlank() || classId.trim().equals(student.getClassId()))
                    .filter(student -> gender == null || gender.isBlank() || gender.trim().equals(student.getGender()))
                    .toList();
        }

        if (students.isEmpty()) {
            throw new IllegalArgumentException("当前分析范围内没有匹配的学生");
        }

        List<String> studentIds = students.stream()
                .map(User::getStudentId)
                .filter(Objects::nonNull)
                .filter(item -> !item.isBlank())
                .toList();
        if (studentIds.isEmpty()) {
            throw new IllegalArgumentException("当前分析范围内学生缺少学号，无法进行 AI 分析");
        }

        List<FitnessData> records = fitnessDataRepository.findByStudentIdInOrderByTestDateDesc(studentIds);
        Map<String, Object> scope = new LinkedHashMap<>();
        scope.put("label", "all".equals(mode) ? "全体学生总览" : "班级/筛选范围分析");
        scope.put("studentCount", students.size());
        scope.put("classId", request == null ? "" : emptyFallback(request.getClassId(), ""));
        scope.put("gender", request == null ? "" : emptyFallback(request.getGender(), ""));
        scope.put("description", buildScopeDescription(mode, students.size(), request));
        String scopeKey = "all".equals(mode)
                ? "all-students"
                : "group:" + emptyFallback(request == null ? null : request.getClassId(), "ALL_CLASS") + ":" + emptyFallback(request == null ? null : request.getGender(), "ALL_GENDER");
        return new PredictionContext(null, records, scope, scopeKey);
    }

    private User resolveTargetUser(String role, String username, String studentId) {
        if ("STUDENT".equals(role)) {
            return userRepository.findByUsername(username)
                    .orElseThrow(() -> new IllegalArgumentException("未找到当前学生档案"));
        }
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("教师或管理员预测时必须提供学号");
        }
        return userRepository.findByStudentIdAndRole(studentId.trim(), com.fitness.entity.RoleEnum.STUDENT)
                .orElseThrow(() -> new IllegalArgumentException("未找到对应学号的学生档案"));
    }

    private String buildPrompt(PredictionContext context, String focus) {
        List<FitnessData> records = context.records();
        User user = context.student();
        List<FitnessData> recentRecords = records.stream().limit(user == null ? MAX_GROUP_RECORDS : MAX_RECORDS).collect(Collectors.toList());
        Map<String, Double> avgByItem = recentRecords.stream()
                .filter(item -> item.getTestItem() != null && item.getScore() != null)
                .collect(Collectors.groupingBy(FitnessData::getTestItem, LinkedHashMap::new,
                        Collectors.averagingDouble(FitnessData::getScore)));

        String recordText = recentRecords.stream()
                .map(item -> String.format("- 日期:%s, 项目:%s, 成绩:%s, 身高:%s, 体重:%s",
                        item.getTestDate() == null ? "未知" : item.getTestDate().format(DATE_FORMATTER),
                        emptyFallback(item.getTestItem()),
                        item.getScore() == null ? "未知" : item.getScore(),
                        item.getHeight() == null ? "未知" : item.getHeight(),
                        item.getWeight() == null ? "未知" : item.getWeight()))
                .collect(Collectors.joining("\n"));

        String itemSummary = avgByItem.entrySet().stream()
                .map(entry -> entry.getKey() + " 平均成绩:" + String.format("%.2f", entry.getValue()))
                .collect(Collectors.joining("；"));

        if (user != null) {
            return "你是一名大学生体测预测与训练建议助手。请基于给定学生资料和近期体测记录，输出中文分析。"
                    + "要求：1) 只根据提供数据分析，禁止编造；2) 结论务实、具体；3) 明确指出预测依据；4) 建议要能直接执行；5) 严格使用以下四个标题输出，不要添加 markdown 符号。\n"
                    + OUTPUT_TEMPLATE + "\n\n"
                    + "学生资料：\n"
                    + "姓名:" + emptyFallback(user.getRealName()) + "\n"
                    + "学号:" + emptyFallback(user.getStudentId()) + "\n"
                    + "班级:" + emptyFallback(user.getClassId()) + "\n"
                    + "学院:" + emptyFallback(user.getCollege()) + "\n"
                    + "性别:" + emptyFallback(user.getGender()) + "\n\n"
                    + "项目均值摘要：\n" + (itemSummary.isBlank() ? "暂无" : itemSummary) + "\n\n"
                    + "近期记录：\n" + recordText + "\n\n"
                    + "关注重点：" + emptyFallback(focus, "请综合预测整体体测表现") + "\n\n"
                    + "输出时每个标题下至少写2句完整中文内容。";
        }

        Map<String, Object> scope = context.scope();
        String recentStudentSummary = summarizeRecentStudents(recentRecords);
        return "你是一名大学生群体体测分析顾问。请基于给定学生群体范围和体测记录，输出中文分析。"
                + "要求：1) 只根据提供数据分析，禁止编造个人隐私细节；2) 重点分析群体体质水平、项目短板和管理建议；3) 明确指出预测依据；4) 建议要兼顾教师/管理员可执行性；5) 严格使用以下四个标题输出，不要添加 markdown 符号。\n"
                + OUTPUT_TEMPLATE + "\n\n"
                + "分析范围：\n"
                + "范围标签:" + emptyFallback(String.valueOf(scope.get("label")), "") + "\n"
                + "范围描述:" + emptyFallback(String.valueOf(scope.get("description")), "") + "\n"
                + "学生人数:" + String.valueOf(scope.get("studentCount")) + "\n"
                + "班级筛选:" + emptyFallback(String.valueOf(scope.get("classId")), "全部") + "\n"
                + "性别筛选:" + emptyFallback(String.valueOf(scope.get("gender")), "全部") + "\n\n"
                + "项目均值摘要：\n" + (itemSummary.isBlank() ? "暂无" : itemSummary) + "\n\n"
                + "近期样本摘要：\n" + recentStudentSummary + "\n\n"
                + "近期记录：\n" + recordText + "\n\n"
                + "关注重点：" + emptyFallback(focus, "请综合预测该群体未来体测走势，并给出体质提升与组织管理建议") + "\n\n"
                + "输出时每个标题下至少写2句完整中文内容。";
    }

    private String summarizeRecentStudents(List<FitnessData> records) {
        return records.stream()
                .collect(Collectors.groupingBy(FitnessData::getStudentId, LinkedHashMap::new, Collectors.toList()))
                .entrySet()
                .stream()
                .limit(12)
                .map(entry -> {
                    List<FitnessData> studentRecords = entry.getValue();
                    FitnessData latest = studentRecords.stream()
                            .max(Comparator.comparing(FitnessData::getTestDate, Comparator.nullsLast(Comparator.naturalOrder())))
                            .orElse(studentRecords.get(0));
                    double avgScore = studentRecords.stream()
                            .map(FitnessData::getScore)
                            .filter(Objects::nonNull)
                            .mapToDouble(Double::doubleValue)
                            .average()
                            .orElse(0);
                    return String.format("- 学号:%s, 姓名:%s, 班级:%s, 平均成绩:%.2f",
                            emptyFallback(entry.getKey(), "未知"),
                            emptyFallback(latest.getName(), "未填写"),
                            emptyFallback(latest.getClassId(), "未填写"),
                            avgScore);
                })
                .collect(Collectors.joining("\n"));
    }

    private String buildScopeDescription(String mode, int studentCount, AiPredictionRequest request) {
        if ("all".equals(mode)) {
            return "面向全体学生的总体体质与体测趋势分析，共 " + studentCount + " 人";
        }
        List<String> segments = new ArrayList<>();
        if (request != null && request.getClassId() != null && !request.getClassId().isBlank()) {
            segments.add("班级：" + request.getClassId().trim());
        }
        if (request != null && request.getGender() != null && !request.getGender().isBlank()) {
            segments.add("性别：" + request.getGender().trim());
        }
        String scopeText = segments.isEmpty() ? "当前筛选范围" : String.join("，", segments);
        return scopeText + "，共 " + studentCount + " 人";
    }

    private String invokeBigModel(String prompt) {
        try {
            String payload = objectMapper.writeValueAsString(Map.of(
                    "model", model,
                    "messages", List.of(
                            Map.of("role", "system", "content", "你是一名严谨、实用的大学生体测分析顾问。"),
                            Map.of("role", "user", "content", prompt)
                    ),
                    "temperature", 0.7,
                    "max_tokens", 2048
            ));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw buildServiceException(response.body());
            }

            JsonNode root = objectMapper.readTree(response.body());
            JsonNode messageNode = root.path("choices").path(0).path("message");
            String content = extractMessageText(messageNode.path("content"));
            if (content.isEmpty()) {
                content = extractMessageText(messageNode.path("reasoning_content"));
            }
            if (content.isEmpty()) {
                throw new IllegalStateException("AI 服务未返回有效内容");
            }
            return normalizePredictionContent(content);
        } catch (IOException | InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("AI 服务调用异常：" + exception.getMessage(), exception);
        }
    }

    private IllegalStateException buildServiceException(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode errorNode = root.path("error");
            String code = errorNode.path("code").asText("");
            if (RATE_LIMIT_CODE.equals(code)) {
                return new IllegalStateException("AI 请求较频繁，请稍等 10~20 秒后重试");
            }
            String message = errorNode.path("message").asText("");
            if (!message.isBlank()) {
                return new IllegalStateException("AI 服务调用失败：" + message);
            }
        } catch (Exception ignored) {
        }
        return new IllegalStateException("AI 服务调用失败，请稍后重试");
    }

    private String extractMessageText(JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return "";
        }
        if (node.isTextual()) {
            return node.asText("").trim();
        }
        if (node.isArray()) {
            List<String> parts = new ArrayList<>();
            node.forEach(item -> {
                JsonNode textNode = item.path("text");
                if (!textNode.isMissingNode() && !textNode.isNull()) {
                    parts.add(textNode.asText());
                }
            });
            return String.join("\n", parts).trim();
        }
        return node.toString().trim();
    }

    private String normalizePredictionContent(String content) {
        String normalized = content.replace("### ", "").replace("## ", "").replace("# ", "").trim();
        if (normalized.contains("一、") && normalized.contains("二、") && normalized.contains("三、") && normalized.contains("四、")) {
            return normalized;
        }
        return OUTPUT_TEMPLATE + "\n" + normalized;
    }

    private String emptyFallback(String value) {
        return emptyFallback(value, "未填写");
    }

    private String emptyFallback(String value, String fallback) {
        return Objects.requireNonNullElse(value == null || value.isBlank() ? null : value, fallback);
    }

    private record CacheEntry(Map<String, Object> payload, Instant createdAt) {
        private CacheEntry(Map<String, Object> payload) {
            this(payload, Instant.now());
        }

        private boolean isExpired() {
            return createdAt.plusSeconds(CACHE_TTL_SECONDS).isBefore(Instant.now());
        }
    }

    private record PredictionContext(User student, List<FitnessData> records, Map<String, Object> scope, String scopeKey) {
    }
}
