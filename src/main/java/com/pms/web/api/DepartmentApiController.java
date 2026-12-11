package com.pms.web.api;

import com.pms.service.DepartmentService;
import com.pms.service.PositionService;
import com.pms.web.api.dto.DepartmentResponse;
import com.pms.web.api.dto.PositionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Organizasyon", description = "Departman ve görev tanımları")
public class DepartmentApiController {

    private final DepartmentService departmentService;
    private final PositionService positionService;

    public DepartmentApiController(DepartmentService departmentService, PositionService positionService) {
        this.departmentService = departmentService;
        this.positionService = positionService;
    }

    @GetMapping("/departments")
    @Operation(summary = "Departman ağacı (hiyerarşik sırada)")
    public List<DepartmentResponse> departments() {
        return departmentService.getTree().stream().map(DepartmentResponse::from).toList();
    }

    @GetMapping("/positions")
    @Operation(summary = "Görev tanımları")
    public List<PositionResponse> positions() {
        return positionService.findAll().stream().map(PositionResponse::from).toList();
    }
}
