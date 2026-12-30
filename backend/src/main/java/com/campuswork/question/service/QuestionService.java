package com.campuswork.question.service;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.campuswork.common.api.PageResult;
import com.campuswork.common.exception.BusinessException;
import com.campuswork.common.security.AuthUtils;
import com.campuswork.identity.dto.UserInfo;
import com.campuswork.question.Difficulty;
import com.campuswork.question.QuestionType;
import com.campuswork.question.dto.QuestionOptionView;
import com.campuswork.question.dto.QuestionSaveRequest;
import com.campuswork.question.dto.QuestionView;

@Service
public class QuestionService {

    private static final String BASE_SELECT = """
            select q.id, q.type, q.title, q.difficulty, q.knowledge_point, q.default_score,
                   q.standard_answer, q.programming_language, q.created_by,
                   u.real_name as creator_name, q.enabled, q.created_at, q.updated_at
            from question q
            join sys_user u on u.id = q.created_by
            """;

    private final JdbcTemplate jdbcTemplate;

    public QuestionService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public PageResult<QuestionView> list(String type, String difficulty, String keyword, int page, int size) {
        StringBuilder where = new StringBuilder(" where 1 = 1 ");
        List<Object> args = new ArrayList<>();
        if (StringUtils.hasText(type)) {
            where.append(" and q.type = ? ");
            args.add(type.trim());
        }
        if (StringUtils.hasText(difficulty)) {
            where.append(" and q.difficulty = ? ");
            args.add(difficulty.trim());
        }
        if (StringUtils.hasText(keyword)) {
            where.append(" and (q.title ilike ? or coalesce(q.knowledge_point, '') ilike ?) ");
            String like = "%" + keyword.trim() + "%";
            args.add(like);
            args.add(like);
        }
        Long total = jdbcTemplate.queryForObject(
                "select count(*) from question q " + where, Long.class, args.toArray());
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        List<Object> pageArgs = new ArrayList<>(args);
        pageArgs.add(safeSize);
        pageArgs.add((safePage - 1) * safeSize);
        List<QuestionView> items = jdbcTemplate.query(
                BASE_SELECT + where + " order by q.id desc limit ? offset ?",
                (rs, rowNum) -> mapRow(rs),
                pageArgs.toArray());
        return new PageResult<>(items, total == null ? 0L : total, safePage, safeSize);
    }

    /**
     * 按筛选条件返回全部题目（不分页），用于 Excel 导出。
     */
    public List<QuestionView> listAll(String type, String difficulty, String keyword) {
        StringBuilder where = new StringBuilder(" where 1 = 1 ");
        List<Object> args = new ArrayList<>();
        if (StringUtils.hasText(type)) {
            where.append(" and q.type = ? ");
            args.add(type.trim());
        }
        if (StringUtils.hasText(difficulty)) {
            where.append(" and q.difficulty = ? ");
            args.add(difficulty.trim());
        }
        if (StringUtils.hasText(keyword)) {
            where.append(" and (q.title ilike ? or coalesce(q.knowledge_point, '') ilike ?) ");
            String like = "%" + keyword.trim() + "%";
            args.add(like);
            args.add(like);
        }
        return jdbcTemplate.query(
                BASE_SELECT + where + " order by q.id",
                (rs, rowNum) -> mapRow(rs),
                args.toArray());
    }

    public QuestionView get(long id) {
        List<QuestionView> rows = jdbcTemplate.query(BASE_SELECT + " where q.id = ?",
                (rs, rowNum) -> mapRow(rs), id);
        if (rows.isEmpty()) {
            throw new BusinessException("题目不存在");
        }
        return rows.get(0);
    }

    @Transactional
    public QuestionView create(QuestionSaveRequest request, UserInfo user) {
        Validated validated = validate(request);
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement("""
                    insert into question (type, title, difficulty, knowledge_point, default_score,
                                          standard_answer, programming_language, created_by)
                    values (?, ?, ?, ?, ?, ?, ?, ?)
                    """, new String[]{"id"});
            ps.setString(1, validated.type().name());
            ps.setString(2, validated.title());
            ps.setString(3, validated.difficulty().name());
            ps.setString(4, validated.knowledgePoint());
            ps.setBigDecimal(5, validated.defaultScore());
            ps.setString(6, validated.standardAnswer());
            ps.setString(7, validated.programmingLanguage());
            ps.setLong(8, user.id());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) {
            throw new BusinessException("题目创建失败");
        }
        long id = key.longValue();
        insertOptions(id, validated.options());
        return get(id);
    }

    @Transactional
    public QuestionView update(long id, QuestionSaveRequest request, UserInfo user) {
        QuestionView existing = get(id);
        ensureManagePermission(existing, user);
        Validated validated = validate(request);
        jdbcTemplate.update("""
                        update question
                        set type = ?, title = ?, difficulty = ?, knowledge_point = ?, default_score = ?,
                            standard_answer = ?, programming_language = ?, updated_at = now()
                        where id = ?
                        """,
                validated.type().name(), validated.title(), validated.difficulty().name(),
                validated.knowledgePoint(), validated.defaultScore(), validated.standardAnswer(),
                validated.programmingLanguage(), id);
        jdbcTemplate.update("delete from question_option where question_id = ?", id);
        insertOptions(id, validated.options());
        return get(id);
    }

    @Transactional
    public void delete(long id, UserInfo user) {
        QuestionView existing = get(id);
        ensureManagePermission(existing, user);
        Long used = jdbcTemplate.queryForObject(
                "select count(*) from assessment_question where question_id = ?", Long.class, id);
        if (used != null && used > 0) {
            throw new BusinessException("该题目已被作业/考试引用，无法删除");
        }
        jdbcTemplate.update("delete from question where id = ?", id);
    }

    private void ensureManagePermission(QuestionView question, UserInfo user) {
        if (AuthUtils.isAdminRole(user.primaryRole()) || question.createdBy().equals(user.id())) {
            return;
        }
        throw new BusinessException("只能维护自己创建的题目");
    }

    private Validated validate(QuestionSaveRequest request) {
        QuestionType type = QuestionType.parse(request.type().trim());
        Difficulty difficulty = Difficulty.parseOrDefault(request.difficulty());
        String title = request.title().trim();
        String knowledgePoint = trimToNull(request.knowledgePoint());
        BigDecimal defaultScore = request.defaultScore() == null
                ? BigDecimal.valueOf(5)
                : request.defaultScore();
        if (defaultScore.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("默认分值必须大于 0");
        }
        String standardAnswer = trimToNull(request.standardAnswer());
        String programmingLanguage = trimToNull(request.programmingLanguage());
        List<QuestionOptionView> options = List.of();

        switch (type) {
            case SINGLE_CHOICE, MULTIPLE_CHOICE -> {
                if (request.options() == null || request.options().size() < 2) {
                    throw new BusinessException("选择题至少需要 2 个选项");
                }
                options = normalizeOptions(request.options());
                if (standardAnswer == null) {
                    throw new BusinessException("请设置标准答案");
                }
                Set<String> optionKeys = options.stream()
                        .map(QuestionOptionView::key)
                        .collect(Collectors.toSet());
                List<String> answerKeys = parseChoiceKeys(standardAnswer);
                if (answerKeys.isEmpty()) {
                    throw new BusinessException("标准答案格式错误，应为选项字母（多选用英文逗号分隔）");
                }
                for (String key : answerKeys) {
                    if (!optionKeys.contains(key)) {
                        throw new BusinessException("标准答案包含不存在的选项：" + key);
                    }
                }
                if (type == QuestionType.SINGLE_CHOICE && answerKeys.size() != 1) {
                    throw new BusinessException("单选题标准答案只能有一个选项");
                }
                standardAnswer = String.join(",", answerKeys);
            }
            case TRUE_FALSE -> {
                if (standardAnswer == null) {
                    throw new BusinessException("请设置标准答案（正确 / 错误）");
                }
                standardAnswer = normalizeBoolean(standardAnswer);
            }
            case FILL_BLANK -> {
                if (standardAnswer == null) {
                    throw new BusinessException("请设置填空题标准答案（多个答案可用 | 分隔）");
                }
            }
            case SHORT_ANSWER -> {
                // 简答题标准答案仅作批改参考，可为空
            }
            case PROGRAMMING -> {
                if (programmingLanguage == null) {
                    programmingLanguage = "java";
                }
            }
            default -> throw new BusinessException("不支持的题型");
        }
        return new Validated(type, difficulty, title, knowledgePoint, defaultScore,
                standardAnswer, programmingLanguage, options);
    }

    private List<QuestionOptionView> normalizeOptions(List<QuestionOptionView> rawOptions) {
        List<QuestionOptionView> result = new ArrayList<>();
        Set<String> keys = new LinkedHashSet<>();
        for (QuestionOptionView option : rawOptions) {
            String key = option.key() == null ? "" : option.key().trim().toUpperCase();
            String text = option.text() == null ? "" : option.text().trim();
            if (key.isEmpty() || text.isEmpty()) {
                throw new BusinessException("选项标识和内容不能为空");
            }
            if (!key.matches("[A-Z]")) {
                throw new BusinessException("选项标识应为单个大写字母，如 A、B、C");
            }
            if (!keys.add(key)) {
                throw new BusinessException("选项标识重复：" + key);
            }
            result.add(new QuestionOptionView(key, text));
        }
        return result;
    }

    private List<String> parseChoiceKeys(String raw) {
        return java.util.Arrays.stream(raw.split("[,，\\s]+"))
                .map(token -> token.trim().toUpperCase())
                .filter(token -> !token.isEmpty())
                .distinct()
                .sorted()
                .toList();
    }

    private String normalizeBoolean(String raw) {
        String value = raw.trim();
        if (value.equalsIgnoreCase("true") || value.equals("T") || value.equals("对")
                || value.equals("正确")) {
            return "true";
        }
        if (value.equalsIgnoreCase("false") || value.equals("F") || value.equals("错")
                || value.equals("错误")) {
            return "false";
        }
        throw new BusinessException("判断题标准答案应为 正确 或 错误");
    }

    private void insertOptions(long questionId, List<QuestionOptionView> options) {
        for (int i = 0; i < options.size(); i++) {
            QuestionOptionView option = options.get(i);
            jdbcTemplate.update(
                    "insert into question_option (question_id, option_key, content, sort_order) values (?, ?, ?, ?)",
                    questionId, option.key(), option.text(), i);
        }
    }

    private QuestionView mapRow(ResultSet rs) throws SQLException {
        QuestionType type = QuestionType.parse(rs.getString("type"));
        Difficulty difficulty = Difficulty.parseOrDefault(rs.getString("difficulty"));
        return new QuestionView(
                rs.getLong("id"),
                type.name(),
                type.getLabel(),
                rs.getString("title"),
                difficulty.name(),
                difficulty.getLabel(),
                rs.getString("knowledge_point"),
                rs.getBigDecimal("default_score"),
                loadOptions(rs.getLong("id")),
                rs.getString("standard_answer"),
                rs.getString("programming_language"),
                rs.getLong("created_by"),
                rs.getString("creator_name"),
                rs.getBoolean("enabled"),
                rs.getObject("created_at", OffsetDateTime.class),
                rs.getObject("updated_at", OffsetDateTime.class));
    }

    private List<QuestionOptionView> loadOptions(long questionId) {
        return jdbcTemplate.query(
                "select option_key, content from question_option where question_id = ? order by sort_order, id",
                (rs, rowNum) -> new QuestionOptionView(rs.getString("option_key"), rs.getString("content")),
                questionId);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private record Validated(
            QuestionType type,
            Difficulty difficulty,
            String title,
            String knowledgePoint,
            BigDecimal defaultScore,
            String standardAnswer,
            String programmingLanguage,
            List<QuestionOptionView> options) {
    }
}
