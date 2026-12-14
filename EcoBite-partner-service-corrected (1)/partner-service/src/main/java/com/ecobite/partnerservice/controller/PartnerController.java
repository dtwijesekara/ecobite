package com.ecobite.partnerservice.controller;

import com.ecobite.partnerservice.dto.PartnerRequestDTO;
import com.ecobite.partnerservice.dto.PartnerResponseDTO;
import com.ecobite.partnerservice.entity.PartnerType;
import com.ecobite.partnerservice.service.PartnerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/partners")
@RequiredArgsConstructor
public class PartnerController {

    private final PartnerService service;

    @PostMapping("/donors")
    public ResponseEntity<PartnerResponseDTO> createDonor(@Valid @RequestBody PartnerRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createPartner(dto, PartnerType.DONOR));
    }

    @PostMapping("/charities")
    public ResponseEntity<PartnerResponseDTO> createCharity(@Valid @RequestBody PartnerRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createPartner(dto, PartnerType.CHARITY));
    }

    @GetMapping
    public ResponseEntity<List<PartnerResponseDTO>> getAll() {
        return ResponseEntity.ok(service.getAllPartners());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PartnerResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getPartnerById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PartnerResponseDTO> update(@PathVariable Long id, @Valid @RequestBody PartnerRequestDTO dto) {
        return ResponseEntity.ok(service.updatePartner(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deletePartner(id);
        return ResponseEntity.noContent().build();
    }
}