package com.gov.queue.push.controller;

import com.gov.queue.common.result.Result;
import com.gov.queue.domain.push.dto.BigScreenDataDTO;
import com.gov.queue.push.service.BigScreenDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "大屏与推送")
@RestController
@RequestMapping("/api/screen")
@RequiredArgsConstructor
public class BigScreenController {

    private final BigScreenDataService bigScreenDataService;

    @Operation(summary = "获取大厅大屏叫号数据")
    @GetMapping("/{hallId}")
    public Result<BigScreenDataDTO> getBigScreenData(@PathVariable Long hallId) {
        return Result.success(bigScreenDataService.getBigScreenData(hallId));
    }
}
