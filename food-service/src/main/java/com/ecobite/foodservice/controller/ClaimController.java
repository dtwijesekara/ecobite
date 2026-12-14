package com.ecobite.foodservice.controller;

import com.ecobite.foodservice.dto.ClaimRequest;
import com.ecobite.foodservice.dto.ClaimResponse;
import com.ecobite.foodservice.dto.CompleteClaimRequest;
import com.ecobite.foodservice.service.ClaimService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/claims")
@RequiredArgsConstructor
public class ClaimController {

    private final ClaimService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimResponse claim(@Valid @RequestBody ClaimRequest request) {
        return service.claim(request);
    }

    @PutMapping("/{id}/complete")
    public ClaimResponse complete(@PathVariable Long id, @Valid @RequestBody CompleteClaimRequest request) {
        return service.complete(id, request.pickupCode());
    }
}
