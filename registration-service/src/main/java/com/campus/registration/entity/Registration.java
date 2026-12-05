package com.campus.registration.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "registrations",
        uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "workshop_id"}))
public class Registration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "workshop_id", nullable = false)
    private Long workshopId;

    // Stored so "My Registrations" can show the name without calling the Workshop Service again
    @Column(name = "workshop_title", nullable = false)
    private String workshopTitle;

    @Column(name = "registration_date", nullable = false)
    private LocalDate registrationDate;

    @Column(nullable = false, length = 20)
    private String status;

    public Registration() {
    }

    public Registration(Long studentId, Long workshopId, String workshopTitle, LocalDate registrationDate, String status) {
        this.studentId = studentId;
        this.workshopId = workshopId;
        this.workshopTitle = workshopTitle;
        this.registrationDate = registrationDate;
        this.status = status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getWorkshopId() { return workshopId; }
    public void setWorkshopId(Long workshopId) { this.workshopId = workshopId; }
    public String getWorkshopTitle() { return workshopTitle; }
    public void setWorkshopTitle(String workshopTitle) { this.workshopTitle = workshopTitle; }
    public LocalDate getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDate registrationDate) { this.registrationDate = registrationDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
