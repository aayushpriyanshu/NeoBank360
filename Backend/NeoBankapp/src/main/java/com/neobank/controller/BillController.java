package com.neobank.controller;

import com.neobank.dto.*;
import com.neobank.service.BillService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/bills")
public class BillController {
    private final BillService billService;

    public BillController(BillService billService) {
        this.billService = billService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BillResponse create(@Valid @RequestBody BillRequest request) {
        return billService.create(request);
    }

    @PatchMapping("/{id}/status")
    public BillResponse updateStatus(@PathVariable Long id, @Valid @RequestBody BillStatusUpdateRequest request) {
        return billService.updateStatus(id, request);
    }

    @GetMapping
    public List<BillResponse> listMine() {
        return billService.listMine();
    }
}