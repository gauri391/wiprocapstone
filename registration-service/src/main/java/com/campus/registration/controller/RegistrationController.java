package com.campus.registration.controller;

import com.campus.registration.dto.RegistrationRequest;
import com.campus.registration.entity.Registration;
import com.campus.registration.exception.ApiException;
import com.campus.registration.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/registrations")
public class RegistrationController {

    private final RegistrationService service;

    public RegistrationController(RegistrationService service) {
        this.service = service;
    }

    /** The student id comes from the JWT, not from the request body, so nobody can register for someone else. */
    @PostMapping
    public ResponseEntity<Registration> register(@Valid @RequestBody RegistrationRequest request,
                                                 @RequestAttribute("userId") Long userId,
                                                 @RequestAttribute("role") String role,
                                                 @RequestHeader("Authorization") String authHeader) {
        if (!"STUDENT".equals(role)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only students can register for workshops");
        }
        Registration saved = service.register(userId, request.workshopId(), authHeader);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/student/{studentId}")
    public List<Registration> getByStudent(@PathVariable Long studentId,
                                           @RequestAttribute("userId") Long userId,
                                           @RequestAttribute("role") String role) {
        if (!"ADMIN".equals(role) && !studentId.equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only view your own registrations");
        }
        return service.getByStudent(studentId);
    }

    @GetMapping("/check")
    public Map<String, Boolean> check(@RequestParam Long studentId, @RequestParam Long workshopId,
                                      @RequestAttribute("userId") Long userId,
                                      @RequestAttribute("role") String role) {
        if (!"ADMIN".equals(role) && !studentId.equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only check your own registrations");
        }
        return Map.of("registered", service.isRegistered(studentId, workshopId));
    }
}
