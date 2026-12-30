package com.campuswork.assessment.assembly;

import com.campuswork.assessment.dto.AssessmentSaveRequest;

/**
 * 组卷策略：手动组卷 / 随机组卷。新增组卷方式只需新增实现并注册为 Bean。
 */
public interface PaperAssemblyStrategy {

    String type();

    PaperAssembly assemble(AssessmentSaveRequest request);
}
