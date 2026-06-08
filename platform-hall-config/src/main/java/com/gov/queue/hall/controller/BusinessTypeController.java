package com.gov.queue.hall.controller;

import com.gov.queue.common.result.Result;
import com.gov.queue.domain.hall.entity.BusinessType;
import com.gov.queue.hall.service.BusinessTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "业务类型管理")
@RestController
@RequestMapping("/api/business")
@RequiredArgsConstructor
public class BusinessTypeController {

    private final BusinessTypeService businessTypeService;

    @Operation(summary = "创建业务类型")
    @PostMapping
    public Result<BusinessType> create(@RequestBody BusinessType biz) {
        return Result.success(businessTypeService.create(biz));
    }

    @Operation(summary = "更新业务类型")
    @PutMapping
    public Result<BusinessType> update(@RequestBody BusinessType biz) {
        return Result.success(businessTypeService.update(biz));
    }

    @Operation(summary = "获取业务类型详情")
    @GetMapping("/{id}")
    public Result<BusinessType> getById(@PathVariable Long id) {
        return Result.success(businessTypeService.getById(id));
    }

    @Operation(summary = "查询业务类型列表")
    @GetMapping("/list")
    public Result<List<BusinessType>> list(@RequestParam Long hallId,
                                           @RequestParam(required = false) Integer status) {
        return Result.success(businessTypeService.listByHall(hallId, status));
    }
}
