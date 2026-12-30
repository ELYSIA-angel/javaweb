package com.campuswork.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 开启定时任务：考试状态自动流转、编程题判题 Worker 轮询等。
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
