package com.campuswork.assessment.assembly;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.campuswork.assessment.dto.AssessmentSaveRequest;
import com.campuswork.assessment.dto.RandomRuleRequest;
import com.campuswork.common.exception.BusinessException;

/**
 * 随机组卷：按题型 / 难度 / 知识点抽题，总分平均分配到各题（最后一题兜底差额）。
 */
@Component
public class RandomPaperAssemblyStrategy implements PaperAssemblyStrategy {

    private final JdbcTemplate jdbcTemplate;

    public RandomPaperAssemblyStrategy(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public String type() {
        return "RANDOM";
    }

    @Override
    public PaperAssembly assemble(AssessmentSaveRequest request) {
        RandomRuleRequest rule = request.randomRule();
        if (rule == null || rule.count() == null || rule.count() < 1) {
            throw new BusinessException("请填写随机组卷规则");
        }
        if (rule.count() > 50) {
            throw new BusinessException("单次随机组卷最多 50 道题");
        }

        StringBuilder sql = new StringBuilder("select id from question where enabled = true");
        List<Object> args = new ArrayList<>();
        if (StringUtils.hasText(rule.type())) {
            sql.append(" and type = ?");
            args.add(rule.type().trim());
        }
        if (StringUtils.hasText(rule.difficulty())) {
            sql.append(" and difficulty = ?");
            args.add(rule.difficulty().trim());
        }
        if (StringUtils.hasText(rule.knowledgePoint())) {
            sql.append(" and coalesce(knowledge_point, '') ilike ?");
            args.add("%" + rule.knowledgePoint().trim() + "%");
        }
        sql.append(" order by random() limit ?");
        args.add(rule.count());
        List<Long> questionIds = jdbcTemplate.queryForList(sql.toString(), Long.class, args.toArray());
        if (questionIds.isEmpty()) {
            throw new BusinessException("没有符合随机组卷规则的题目");
        }

        BigDecimal totalScore = request.totalScore() == null ? BigDecimal.valueOf(100) : request.totalScore();
        if (totalScore.compareTo(BigDecimal.valueOf(questionIds.size() * 0.5)) < 0) {
            throw new BusinessException("总分过低，无法为每道题分配分值");
        }
        BigDecimal base = totalScore.divide(BigDecimal.valueOf(questionIds.size()), 1, RoundingMode.DOWN);
        if (base.compareTo(new BigDecimal("0.5")) < 0) {
            throw new BusinessException("总分不足以覆盖抽出的题目数量");
        }
        BigDecimal last = totalScore.subtract(base.multiply(BigDecimal.valueOf(questionIds.size() - 1L)));
        List<AssembledQuestion> result = new ArrayList<>();
        for (int i = 0; i < questionIds.size(); i++) {
            BigDecimal score = (i == questionIds.size() - 1) ? last : base;
            result.add(new AssembledQuestion(questionIds.get(i), score, i));
        }
        return new PaperAssembly(result, totalScore);
    }
}
