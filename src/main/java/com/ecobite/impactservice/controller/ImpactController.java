package com.ecobite.impactservice.controller;

import com.ecobite.impactservice.dto.ImpactRecordResponse;
import com.ecobite.impactservice.dto.ImpactRequest;
import com.ecobite.impactservice.dto.ImpactSummaryResponse;
import com.ecobite.impactservice.service.ImpactService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/impact")
public class ImpactController {

    private final ImpactService impactService;

    public ImpactController(ImpactService impactService) {
        this.impactService = impactService;
    }

    @PostMapping("/records")
    public ResponseEntity<ImpactRecordResponse> recordImpact(@Valid @RequestBody ImpactRequest request) {
        ImpactService.RecordResult result = impactService.recordImpact(request);
        HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(result.record());
    }

    @GetMapping("/records")
    public ResponseEntity<List<ImpactRecordResponse>> getAllRecords() {
        return ResponseEntity.ok(impactService.getAllRecords());
    }

    @GetMapping("/summary")
    public ResponseEntity<ImpactSummaryResponse> getSummary() {
        return ResponseEntity.ok(impactService.getSummary());
    }
}
