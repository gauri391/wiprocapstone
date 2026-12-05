package com.campus.workshop.repository;

import com.campus.workshop.entity.Workshop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WorkshopRepository extends JpaRepository<Workshop, Long> {

    List<Workshop> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(String title, String category);

    /** Atomic: only decrements when a seat is left. Returns the number of rows changed (0 or 1). */
    @Modifying(clearAutomatically = true)
    @Query("UPDATE Workshop w SET w.seats = w.seats - 1 WHERE w.id = :id AND w.seats > 0")
    int decrementSeat(@Param("id") Long id);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Workshop w SET w.seats = w.seats + 1 WHERE w.id = :id")
    int incrementSeat(@Param("id") Long id);
}
