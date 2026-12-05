package com.campus.workshop.controller;

import com.campus.workshop.dto.WorkshopRequest;
import com.campus.workshop.entity.Workshop;
import com.campus.workshop.service.WorkshopService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/workshops")
public class WorkshopController {

    private final WorkshopService service;

    public WorkshopController(WorkshopService service) {
        this.service = service;
    }

    @GetMapping
    public List<Workshop> getAll() {
        return service.getAll();
    }

    @GetMapping("/search")
    public List<Workshop> search(@RequestParam(defaultValue = "") String keyword) {
        return service.search(keyword);
    }

    @GetMapping("/{id}")
    public Workshop getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    public ResponseEntity<Workshop> create(@Valid @RequestBody WorkshopRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/{id}")
    public Workshop update(@PathVariable Long id, @Valid @RequestBody WorkshopRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        service.delete(id);
        return Map.of("message", "Workshop deleted successfully");
    }

    /** Internal use by Registration Service: takes one seat. */
    @PostMapping("/{id}/reserve")
    public Workshop reserve(@PathVariable Long id) {
        return service.reserveSeat(id);
    }

    /** Internal use by Registration Service: gives one seat back. */
    @PostMapping("/{id}/release")
    public Workshop release(@PathVariable Long id) {
        return service.releaseSeat(id);
    }
}
