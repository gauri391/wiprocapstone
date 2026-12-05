package com.campus.registration.service;

import com.campus.registration.dto.WorkshopDto;
import com.campus.registration.entity.Registration;
import com.campus.registration.exception.ApiException;
import com.campus.registration.repository.RegistrationRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class RegistrationService {

    private final RegistrationRepository repository;
    private final WorkshopClient workshopClient;

    public RegistrationService(RegistrationRepository repository, WorkshopClient workshopClient) {
        this.repository = repository;
        this.workshopClient = workshopClient;
    }

    /**
     * 1. Workshop must exist (else 404)
     * 2. Student must not be registered already (else 409)
     * 3. Workshop must have a free seat (else 400)
     * 4. Take a seat in the Workshop Service, then save the registration
     */
    public Registration register(Long studentId, Long workshopId, String authHeader) {
        WorkshopDto workshop = workshopClient.getWorkshop(workshopId, authHeader);

        if (repository.existsByStudentIdAndWorkshopId(studentId, workshopId)) {
            throw new ApiException(HttpStatus.CONFLICT, "You are already registered for this workshop");
        }
        if (workshop.seats() == null || workshop.seats() <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No seats available for this workshop");
        }

        workshopClient.reserveSeat(workshopId, authHeader);
        try {
            return repository.save(new Registration(studentId, workshopId, workshop.title(),
                    LocalDate.now(), "CONFIRMED"));
        } catch (DataIntegrityViolationException e) {
            workshopClient.releaseSeat(workshopId, authHeader);
            throw new ApiException(HttpStatus.CONFLICT, "You are already registered for this workshop");
        }
    }

    public List<Registration> getByStudent(Long studentId) {
        return repository.findByStudentIdOrderByRegistrationDateDescIdDesc(studentId);
    }

    public boolean isRegistered(Long studentId, Long workshopId) {
        return repository.existsByStudentIdAndWorkshopId(studentId, workshopId);
    }
}
