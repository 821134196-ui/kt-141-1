package com.gov.queue.hall.controller;

import com.gov.queue.common.result.Result;
import com.gov.queue.domain.hall.entity.HallFloor;
import com.gov.queue.hall.service.FloorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "楼层管理")
@RestController
@RequestMapping("/api/floor")
@RequiredArgsConstructor
public class FloorController {

    private final FloorService floorService;

    @Operation(summary = "创建楼层")
    @PostMapping
    public Result<HallFloor> create(@RequestBody HallFloor floor) {
        return Result.success(floorService.create(floor));
    }

    @Operation(summary = "查询大厅楼层列表")
    @GetMapping("/list")
    public Result<List<HallFloor>> list(@RequestParam Long hallId) {
        return Result.success(floorService.listByHall(hallId));
    }
}
