package com.campuswork.common.exception;

/**
 * 可预期的业务异常，由全局异常处理器转换为 400 + 统一响应。
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
