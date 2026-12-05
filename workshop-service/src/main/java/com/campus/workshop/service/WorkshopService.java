package com.campus.workshop.service;

import com.campus.workshop.dto.WorkshopRequest;
import com.campus.workshop.entity.Workshop;
import com.campus.workshop.exception.ApiException;
import com.campus.workshop.repository.WorkshopRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WorkshopService {

    private final WorkshopRepository repository;

    public WorkshopService(WorkshopRepository repository) {
        this.repository = repository;
    }

    public List<Workshop> getAll() {
        return repository.findAll();
    }

    public Workshop getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Workshop not found with id " + id));
    }

    public List<Workshop> search(String keyword) {
        String k = keyword == null ? "" : keyword.trim();
        if (k.isEmpty()) {
            return repository.findAll();
        }
        return repository.findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(k, k);
    }

    public Workshop create(WorkshopRequest request) {
        Workshop workshop = new Workshop();
        apply(workshop, request);
        return repository.save(workshop);
    }

    public Workshop update(Long id, WorkshopRequest request) {
        Workshop workshop = getById(id);
        apply(workshop, request);
        return repository.save(workshop);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Workshop not found with id " + id);
        }
        repository.deleteById(id);
    }

    /** Called by the Registration Service when a student registers. */
    @Transactional
    public Workshop reserveSeat(Long id) {
        int updated = repository.decrementSeat(id);
        if (updated == 0) {
            if (!repository.existsById(id)) {
                throw new ApiException(HttpStatus.NOT_FOUND, "Workshop not found with id " + id);
            }
            throw new ApiException(HttpStatus.BAD_REQUEST, "No seats available for this workshop");
        }
        return getById(id);
    }

    /** Gives a seat back (used if saving the registration fails after a seat was reserved). */
    @Transactional
    public Workshop releaseSeat(Long id) {
        if (repository.incrementSeat(id) == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Workshop not found with id " + id);
        }
        return getById(id);
    }

    private void apply(Workshop workshop, WorkshopRequest r) {
        workshop.setTitle(r.title().trim());
        workshop.setCategory(r.category().trim());
        workshop.setDescription(r.description() == null ? null : r.description().trim());
        workshop.setDuration(r.duration().trim());
        workshop.setTrainer(r.trainer().trim());
        workshop.setFee(r.fee());
        workshop.setSeats(r.seats());
    }
}
