package com.sch.sasing.repository;

import com.sch.sasing.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

        // مضافة لإصلاح خطأ [ERROR] cannot find symbol method findByDepartment
        List<Employee> findByDepartment(String department);

        Optional<Employee> findByFullName(String fullName);

        @Query("SELECT e.basicSalary FROM Employee e WHERE e.id = ?1")
        BigDecimal findBasicSalaryById(Long id);

        List<Employee> findByJobTitle(String jobTitle);

        List<Employee> findByFullNameContainingIgnoreCase(String fullName);

        Long countByStatus(String status);

        // أضف هذه الدالة في EmployeeRepository
        @Query(value = "SELECT COUNT(*) > 0 FROM payroll_records p WHERE p.employee_id = :employeeId " +
                        "AND p.payroll_month = :month AND p.payroll_year = :year", nativeQuery = true)
        boolean isSalaryAlreadyPaid(@Param("employeeId") Long employeeId,
                        @Param("month") Integer month,
                        @Param("year") Integer year);
}