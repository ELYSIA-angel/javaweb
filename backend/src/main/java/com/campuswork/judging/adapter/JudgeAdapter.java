package com.campuswork.judging.adapter;

/**
 * 评测后端适配器：后续可替换为 Docker 沙箱 / Judge0 实现，业务代码无需改动。
 */
public interface JudgeAdapter {

    JudgeResult judge(JudgeRequest request);
}
