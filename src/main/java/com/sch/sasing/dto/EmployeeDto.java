package com.sch.sasing.dto;

import java.math.BigDecimal;

public class EmployeeDto {
    private Long id;
    private String fullName;
    private String jobTitle;
    private String department;
    private BigDecimal basicSalary;
    private String status;
    // إضافة حقل تاريخ البدء لاستقباله من الواجهة وعرضه في الجدول
    private String startDate;

    public EmployeeDto() {
    }

    // Getters & Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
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

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public BigDecimal getBasicSalary() {
        return basicSalary;
    }

    public void setBasicSalary(BigDecimal basicSalary) {
        this.basicSalary = basicSalary;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // إضافة الـ Getter والـ Setter للتاريخ
    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }
}