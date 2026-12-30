package com.campuswork.judging.adapter;

import java.util.Locale;

import org.springframework.stereotype.Component;

/**
 * 演示用模拟评测器（非安全隔离方案）：
 * - 代码为空 或 含 SYNTAX_ERROR → 编译错误
 * - 含 TIMEOUT → 超时；含 RUNTIME_ERROR → 运行错误
 * - 含 WRONG → 答案错误；其余 → 通过
 */
@Component
public class MockJudgeAdapter implements JudgeAdapter {

    @Override
    public JudgeResult judge(JudgeRequest request) {
        String code = request.code() == null ? "" : request.code();
        String upper = code.toUpperCase(Locale.ROOT);
        if (code.isBlank()) {
            return new JudgeResult("COMPILE_ERROR", false, 0, 3, "代码为空，无法编译");
        }
        if (upper.contains("SYNTAX_ERROR")) {
            return new JudgeResult("COMPILE_ERROR", false, 0, 3, "演示评测：代码包含 SYNTAX_ERROR，判定为编译错误");
        }
        if (upper.contains("TIMEOUT")) {
            return new JudgeResult("TIME_LIMIT_EXCEEDED", false, 0, 3, "演示评测：超过运行时间限制");
        }
        if (upper.contains("RUNTIME_ERROR")) {
            return new JudgeResult("RUNTIME_ERROR", false, 0, 3, "演示评测：运行时异常");
        }
        if (upper.contains("WRONG")) {
            return new JudgeResult("WRONG_ANSWER", false, 1, 3, "演示评测：仅通过 1/3 组测试用例");
        }
        return new JudgeResult("ACCEPTED", true, 3, 3, "演示评测：通过全部 3 组测试用例（Mock 模式，非真实沙箱）");
    }
}
