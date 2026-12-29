package com.coach.prompt.controller;

import com.coach.prompt.common.Result;
import com.coach.prompt.dto.CreatePromptRequest;
import com.coach.prompt.dto.UpdatePromptRequest;
import com.coach.prompt.model.PromptTemplate;
import com.coach.prompt.service.PromptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 任务 4：升级 Controller 层（完整 CRUD 5 接口 + Result<T> 统一包装 + OpenAPI 文档注解）
 *
 * 感受一下全局异常处理带来的爽感：
 * Controller 里再也不用写 if 判空、不用写 ResponseEntity.notFound()，每个接口几乎都是优雅的 1 行！
 */
@Tag(name = "Prompt 模板管理", description = "AI 提示词模板的增删改查接口")
@RestController
@RequestMapping("/api/prompts")
public class PromptController {

    private final PromptService promptService;

    public PromptController(PromptService promptService) {
        this.promptService = promptService;
    }

    /** 接口 1：GET /api/prompts?category=coding */
    @Operation(summary = "查询 Prompt 模板列表（支持按分类筛选）")
    @GetMapping
    public Result<List<PromptTemplate>> list(@RequestParam(required = false) String category) {
        // TODO 4-1: 用 Result.ok(...) 包装 promptService.list(category) 返回
        return Result.ok(promptService.list(category));
    }

    /** 接口 2：GET /api/prompts/{id} */
    @Operation(summary = "按 ID 查询单个模板")
    @GetMapping("/{id}")
    public Result<PromptTemplate> getById(@PathVariable Long id) {
        // TODO 4-2: 用 Result.ok(...) 包装 promptService.getById(id) 返回（查不到时 Service 会自动抛异常！）
        return  Result.ok(promptService.getById(id));
    }

    /** 接口 3：POST /api/prompts */
    @Operation(summary = "创建新 Prompt 模板")
    @PostMapping
    public Result<PromptTemplate> create(@Valid @RequestBody CreatePromptRequest request) {
        // TODO 4-3: 用 Result.ok(...) 包装 promptService.create(request) 返回
      return  Result.ok(promptService.create(request));
    }

    /**
     * 接口 4：PUT /api/prompts/{id}（修改模板，需同时接收路径参数 id 和带 @Valid 校验的请求体）
     */
    @Operation(summary = "修改指定 ID 的 Prompt 模板")
    @PutMapping("/{id}")
    // TODO 4-4: 补上 @PutMapping("/{id}")，并在参数上补全 @PathVariable 和 @Valid @RequestBody，最后用 Result.ok(...) 返回
    public Result<PromptTemplate> update(@PathVariable Long id, @Valid  @RequestBody UpdatePromptRequest request) {
        return Result.ok(promptService.update(id,request));
    }

    /**
     * 接口 5：DELETE /api/prompts/{id}（删除模板，成功后返回无数据的 Result.ok()）
     */
    @Operation(summary = "删除指定 ID 的 Prompt 模板")
     @DeleteMapping("/{id}") 
    // TODO 4-5: 补上 @DeleteMapping("/{id}") 和 @PathVariable，调用 promptService.delete(id) 后返回 Result.ok()
    public Result<Void> delete(@PathVariable Long id) {
        promptService.delete(id);
        return Result.ok();
    }
}
