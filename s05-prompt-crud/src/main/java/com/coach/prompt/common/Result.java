package com.coach.prompt.common;

/**
 * 任务 1-A：企业级统一接口返回体 Result<T>
 *
 * 所有接口无论成功或失败，最终都返回统一 JSON 结构：
 * { "code": 200, "message": "OK", "data": ... }
 *
 * 请补全下面 3 个静态工厂方法（复习 S3 学的静态泛型！）：
 * 1. ok(T data)                -> code=200, message="OK", data=data
 * 2. ok()                      -> code=200, message="OK", data=null（给无返回值的删除接口用）
 * 3. fail(int code, String msg)-> code=code, message=msg, data=null
 */
public record Result<T>(int code, String message, T data) {

    public static <T> Result<T> ok(T data) {
        // TODO 1-1: 返回成功的 Result（200, "OK", data）
        return new Result<T>(200, "OK", data);
    }

    public static Result<Void> ok() {
        // TODO 1-2: 返回无数据的成功 Result（200, "OK", null）
        return new Result<>(200, "OK", null);
    }

    public static <T> Result<T> fail(int code, String message) {
        // TODO 1-3: 返回失败的 Result（code, message, null）
          return new Result<T>(code, message, null);
    }
}
