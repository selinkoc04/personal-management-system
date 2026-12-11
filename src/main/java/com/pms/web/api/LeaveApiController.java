package com.pms.web.api;

import com.pms.dto.LeaveForm;
import com.pms.dto.LeaveSearchCriteria;
import com.pms.service.LeaveService;
import com.pms.web.api.dto.LeaveResponse;
import com.pms.web.api.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@Tag(name = "İzin", description = "İzin kayıtları")
public class LeaveApiController {

    private final LeaveService leaveService;
    private final Clock clock;

    public LeaveApiController(LeaveService leaveService, Clock clock) {
        this.leaveService = leaveService;
        this.clock = clock;
    }

    @GetMapping
    @Operation(summary = "İzin kayıtları (filtreleme ve sayfalama destekli)")
    public PageResponse<LeaveResponse> list(@ParameterObject LeaveSearchCriteria criteria,
                                            @ParameterObject @PageableDefault(size = 20, sort = "startDate",
                                                    direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.of(leaveService.search(criteria, pageable), LeaveResponse::from);
    }

    @GetMapping("/today")
    @Operation(summary = "Bugün izinde olan personeller")
    public List<LeaveResponse> today() {
        return leaveService.findOnLeave(LocalDate.now(clock)).stream().map(LeaveResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Yeni izin kaydı (izin türüne ait kurallar uygulanır)")
    public LeaveResponse create(@Valid @RequestBody LeaveForm form) {
        return LeaveResponse.from(leaveService.create(form));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "İzin kaydını iptal et")
    public void cancel(@PathVariable Long id) {
        leaveService.cancel(id);
    }
}
