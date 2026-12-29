package com.coach.prompt.exception;

import com.coach.prompt.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 任务 2：全局异常处理器（对标 Express 的 4 参数错误中间件）
 *
 * 请按 TODO 补全：
 * 1. 给类加上 @RestControllerAdvice 注解
 * 2. 拦截 BusinessException -> 返回 Result.fail(ex.getCode(), ex.getMessage())
 * 3. 拦截 MethodArgumentNotValidException（@Valid 失败）-> 把字段错误拼成一句文案，返回
 * Result.fail(400, msg)
 * 4. 拦截兜底 Exception -> 记录日志，返回 Result.fail(500, "服务器内部错误")（不向前端泄露敏感堆栈）
 */
// TODO 2-1: 在这里加上 @RestControllerAdvice 注解
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理自定义业务异常（如 404 模板不存在）
     */
    // TODO 2-2: 加上 @ExceptionHandler(BusinessException.class) 并返回
    // Result.fail(ex.getCode(), ex.getMessage())
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException ex) {
        return Result.fail(ex.getCode(), ex.getMessage());
    }

    /**
     * 处理 @Valid 参数校验失败异常
     * 提示：用 ex.getBindingResult().getFieldErrors().stream()
     * .map(err -> err.getField() + ": " + err.getDefaultMessage())
     * .collect(Collectors.joining("; "))
     */
    // TODO 2-3: 加上 @ExceptionHandler(MethodArgumentNotValidException.class)
    // 并提取字段错误返回 Result.fail(400, message)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidationException(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return Result.fail(400, message);
    }

    /**
     * 兜底处理所有未预料的异常（防崩溃堆栈泄露给前端）
     */
    // TODO 2-4: 加上 @ExceptionHandler(Exception.class)，先 log.error("系统异常", ex); 再返回
    // Result.fail(500, "服务器内部错误")
    @ExceptionHandler(Exception.class)
    public Result<Void> handleUnknownException(Exception ex) {
        log.error("系统异常", ex);
        return Result.fail(500, "服务器内部错误");
    }
}
