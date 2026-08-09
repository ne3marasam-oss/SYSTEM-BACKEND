package com.sch.sasing.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "employees")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "start_date")
    private LocalDate startDate;

    // جعل الحقول تقبل القيمة الفارغة لتجنب خطأ الحفظ أثناء التجربة
    @Column(name = "full_name")
    private String fullName;
    @Column(name = "job_title")
    private String jobTitle;

    private String firstName;
    private String lastName;
    @Column(name = "department")
    private String department;
    @Column(name = "status")
    private String status;

    @Column(name = "basic_salary", precision = 10, scale = 2)

    private BigDecimal basicSalary;

    // --- الدوال (Getters & Setters) ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    // تحسين: إذا تم تعيين firstName و lastName، قم بتحديث fullName تلقائياً
    public String getFullName() {
        if (fullName == null && firstName != null) {
            return firstName + " " + (lastName != null ? lastName : "");
        }
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public BigDecimal getBasicSalary() {
        return basicSalary != null ? basicSalary : BigDecimal.ZERO;
    }

    public void setBasicSalary(BigDecimal basicSalary) {
        this.basicSalary = basicSalary;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public java.time.LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(java.time.LocalDate startDate) {
        this.startDate = startDate;
    }

    public Employee() {
    }
}