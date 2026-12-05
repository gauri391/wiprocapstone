package com.campus.registration.repository;

import com.campus.registration.entity.Registration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    boolean existsByStudentIdAndWorkshopId(Long studentId, Long workshopId);

    List<Registration> findByStudentIdOrderByRegistrationDateDescIdDesc(Long studentId);
}
