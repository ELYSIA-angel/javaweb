package com.campuswork.assessment.assembly;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.campuswork.assessment.dto.AssessmentSaveRequest;
import com.campuswork.assessment.dto.QuestionItemRequest;
import com.campuswork.common.exception.BusinessException;

@Component
public class ManualPaperAssemblyStrategy implements PaperAssemblyStrategy {

    @Override
    public String type() {
        return "MANUAL";
    }

    @Override
    public PaperAssembly assemble(AssessmentSaveRequest request) {
        if (request.questions() == null || request.questions().isEmpty()) {
            throw new BusinessException("请至少选择一道题目");
        }
        List<AssembledQuestion> result = new ArrayList<>();
        Set<Long> seen = new HashSet<>();
        BigDecimal totalScore = BigDecimal.ZERO;
        int order = 0;
        for (QuestionItemRequest item : request.questions()) {
            if (!seen.add(item.questionId())) {
                throw new BusinessException("试卷中存在重复题目");
            }
            if (item.score() == null || item.score().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException("题目分值必须大于 0");
            }
            result.add(new AssembledQuestion(item.questionId(), item.score(), order++));
            totalScore = totalScore.add(item.score());
        }
        return new PaperAssembly(result, totalScore);
    }
}
