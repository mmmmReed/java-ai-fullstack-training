package com.coach.prompt.controller;

import com.coach.prompt.dto.CreatePromptRequest;
import com.coach.prompt.model.PromptTemplate;
import com.coach.prompt.service.PromptService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 任务 3：接口层（Controller）
 *
 * 请按 TODO 顺序补全：
 * 1. 类上加 @RestController 和 @RequestMapping("/api/prompts")
 * 2. 用构造方法注入 PromptService
 * 3. 给 3 个接口方法补上路由注解、接参注解和调用逻辑
 */
// TODO 3-1: 在这里加上 @RestController 和 @RequestMapping("/api/prompts")
@RestController
@RequestMapping("/api/prompts")
public class PromptController {

    // TODO 3-2: 声明 private final PromptService promptService; 并写构造方法注入它
    private final PromptService promptService;
    public  PromptController( PromptService promptService){
        this.promptService = promptService;
    }

    /**
     * 接口 1：GET /api/prompts?category=coding（category 为可选参数）
     * - 注解：@GetMapping
     * - 参数：@RequestParam(required = false) String category
     */
    // TODO 3-3: 补上 @GetMapping 和 @RequestParam(required = false)，并调用 promptService.list(category)
    @GetMapping
  
    public List<PromptTemplate> list(@RequestParam(required = false) String category) {
        return promptService.list(category);
    }

    /**
     * 接口 2：GET /api/prompts/{id}
     * - 注解：@GetMapping("/{id}")
     * - 参数：@PathVariable Long id
     * - 返回：查到返回 200 + 数据（ResponseEntity.ok(...)）；查不到返回 404（ResponseEntity.notFound().build()）
     */
    // TODO 3-4: 补上 @GetMapping("/{id}") 和 @PathVariable，并调用 promptService.getById(id)
    @GetMapping("/{id}")
    public ResponseEntity<PromptTemplate> getById(@PathVariable Long id) {
         return promptService.getById(id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * 接口 3：POST /api/prompts（接收 JSON 请求体并触发参数校验）
     * - 注解：@PostMapping
     * - 参数：@Valid @RequestBody CreatePromptRequest request
     */
    // TODO 3-5: 补上 @PostMapping 和 @Valid @RequestBody，并调用 promptService.create(request)
    @PostMapping
    public PromptTemplate create(@Valid @RequestBody CreatePromptRequest request) {
        return promptService.create(request);
    }
}
