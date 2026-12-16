package com.telvora.bff.api;

import com.telvora.bff.api.dto.PlanComparison;
import com.telvora.bff.service.PlanComparisonService;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/bff/v1/plans")
public class PlanCompareController {

    private final PlanComparisonService comparisonService;

    public PlanCompareController(PlanComparisonService comparisonService) {
        this.comparisonService = comparisonService;
    }

    /** GET /bff/v1/plans/compare?codes=TV-PP-299,TV-PP-479,TV-PP-719 (2 to 4 plans). */
    @GetMapping("/compare")
    public PlanComparison compare(@RequestParam @Size(min = 2, max = 4) List<String> codes) {
        return comparisonService.compare(codes);
    }
}
