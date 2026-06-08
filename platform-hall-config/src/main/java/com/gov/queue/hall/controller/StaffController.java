package com.gov.queue.hall.controller;

import com.gov.queue.common.result.Result;
import com.gov.queue.domain.hall.entity.Staff;
import com.gov.queue.hall.service.StaffService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "工作人员管理")
@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
public class StaffController {

    private final StaffService staffService;

    @Operation(summary = "创建工作人员")
    @PostMapping
    public Result<Staff> create(@RequestBody Staff staff) {
        return Result.success(staffService.create(staff));
    }

    @Operation(summary = "查询工作人员列表")
    @GetMapping("/list")
    public Result<List<Staff>> list(@RequestParam Long hallId,
                                    @RequestParam(required = false) Integer status) {
        return Result.success(staffService.listByHall(hallId, status));
    }
}
