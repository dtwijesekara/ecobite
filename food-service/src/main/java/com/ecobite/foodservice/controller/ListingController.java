package com.ecobite.foodservice.controller;

import com.ecobite.foodservice.dto.ListingRequest;
import com.ecobite.foodservice.dto.ListingResponse;
import com.ecobite.foodservice.model.FoodCategory;
import com.ecobite.foodservice.service.ListingService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/listings")
@RequiredArgsConstructor
public class ListingController {

    private final ListingService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ListingResponse create(@Valid @RequestBody ListingRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<ListingResponse> findAll() {
        return service.findAll();
    }

    // Literal "/search" wins over "/{id}" in Spring's mapping, so declaration order doesn't matter.
    @GetMapping("/search")
    public List<ListingResponse> search(@RequestParam(required = false) FoodCategory category,
                                        @RequestParam(required = false) Double maxWeight) {
        return service.search(category, maxWeight);
    }

    @GetMapping("/{id}")
    public ListingResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public ListingResponse update(@PathVariable Long id, @Valid @RequestBody ListingRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
