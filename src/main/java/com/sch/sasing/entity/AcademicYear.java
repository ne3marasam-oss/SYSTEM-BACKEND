package com.sch.sasing.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "academic_years")
public class AcademicYear {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ربط الحقل name بعمود year_name في قاعدة البيانات كما طلبت
    @Column(name = "year_name", nullable = false)
    private String name;

    // ربط الحقل academicYearName بعمود academic_year_name
    @Column(name = "academic_year_name")
    private String academicYearName;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "status")
    private String status = "ACTIVE";

    public AcademicYear() {
    }

    // --- الدوال الأساسية (Getters & Setters) ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    } // هذه الدالة ستحل الخط الأحمر في الـ Controller

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAcademicYearName() {
        return academicYearName;
    }

    public void setAcademicYearName(String academicYearName) {
        this.academicYearName = academicYearName;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getYearName() {
        return name; // أو اسم المتغير الذي تستخدمه لتخزين اسم السنة (مثلاً 2023/2024)
    }
}