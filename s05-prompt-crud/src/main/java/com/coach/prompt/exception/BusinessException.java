package com.coach.prompt.exception;

/**
 * 任务 1-B：自定义业务异常（继承 RuntimeException）
 *
 * 用于在 Service 层遇到可预期的业务错误时主动抛出，例如：
 * throw new BusinessException(404, "模板不存在: " + id);
 *
 * 抛出后会被 GlobalExceptionHandler 自动捕获并包装成 Result.fail(code, message) 返回给前端！
 */
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(int code, String message) {
        // TODO 1-4: 第一行调用父类构造方法 super(message) 保存错误文案，然后给 this.code 赋值
        super(message);
        this.code = code;
    }

    public int getCode() {
        // TODO 1-5: 返回 this.code
        return this.code;
    }
}
