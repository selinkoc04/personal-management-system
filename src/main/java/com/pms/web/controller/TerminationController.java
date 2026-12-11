package com.pms.web.controller;

import com.pms.domain.TerminationReason;
import com.pms.dto.TerminationSearchCriteria;
import com.pms.service.TerminationService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.Clock;
import java.time.LocalDate;
import java.util.stream.IntStream;

@Controller
@RequestMapping("/terminations")
public class TerminationController {

    private final TerminationService terminationService;
    private final Clock clock;

    public TerminationController(TerminationService terminationService, Clock clock) {
        this.terminationService = terminationService;
        this.clock = clock;
    }

    @GetMapping
    public String list(TerminationSearchCriteria criteria,
                       @PageableDefault(size = 15, sort = "terminationDate", direction = Sort.Direction.DESC) Pageable pageable,
                       Model model) {
        int currentYear = LocalDate.now(clock).getYear();
        model.addAttribute("page", terminationService.search(criteria, pageable));
        model.addAttribute("criteria", criteria);
        model.addAttribute("reasons", TerminationReason.values());
        model.addAttribute("years", IntStream.rangeClosed(currentYear - 5, currentYear).boxed()
                .sorted((a, b) -> b - a).toList());
        return "terminations/list";
    }
}
