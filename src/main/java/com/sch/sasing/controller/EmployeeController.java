package com.sch.sasing.controller;
import com.sch.sasing.dto.EmployeeDto;
import com.sch.sasing.entity.Employee;
import com.sch.sasing.service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.stream.Collectors;
@RestController

@RequestMapping("/api/employees")

public class EmployeeController {

    private final EmployeeService employeeService;



    public EmployeeController(EmployeeService employeeService) {

        this.employeeService = employeeService;

    }



    @GetMapping

    public ResponseEntity<?> getAll() {

        return ResponseEntity.ok(employeeService.getAllEmployees().stream()

                .map(this::convertToDto).collect(Collectors.toList()));

    }



    @PostMapping

    public ResponseEntity<?> save(@RequestBody EmployeeDto dto) {

        Employee savedEmployee = employeeService.saveEmployee(convertToEntity(dto));

        return new ResponseEntity<>(convertToDto(savedEmployee), HttpStatus.CREATED);

    }

// أضف هذه الدالة داخل EmployeeController.java
@GetMapping("/search")
public ResponseEntity<?> search(@RequestParam String name) {
    // استدعاء خدمة البحث وتحويل النتائج إلى DTO
    return ResponseEntity.ok(employeeService.searchEmployeesByName(name).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList()));
}


@GetMapping("/{id}")
public ResponseEntity<?> getById(@PathVariable Long id) {
    return employeeService.getEmployeeById(id)
            .map(employee -> ResponseEntity.ok(convertToDto(employee)))
            .orElse(ResponseEntity.notFound().build());
}


    @PutMapping("/{id}")

    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody EmployeeDto dto) {

        return employeeService.getEmployeeById(id).map(existingEmployee -> {

            // تحديث الحقول الأساسية

            existingEmployee.setFullName(dto.getFullName());

            existingEmployee.setJobTitle(dto.getJobTitle());

            existingEmployee.setDepartment(dto.getDepartment());

            existingEmployee.setBasicSalary(dto.getBasicSalary());

            existingEmployee.setStatus(dto.getStatus());



            // تحديث التاريخ من الـ DTO إذا كان موجوداً

            if (dto.getStartDate() != null && !dto.getStartDate().isEmpty()) {

                existingEmployee.setStartDate(LocalDate.parse(dto.getStartDate()));

            }



            Employee updated = employeeService.saveEmployee(existingEmployee);

            return ResponseEntity.ok(convertToDto(updated));

        }).orElse(ResponseEntity.notFound().build());

    }



    @DeleteMapping("/{id}")

    public ResponseEntity<?> delete(@PathVariable Long id) {

        try {

            employeeService.deleteEmployee(id);

            return ResponseEntity.ok().build();

        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.CONFLICT)

                    .body("لا يمكن حذف الموظف لوجود بيانات مرتبطة به.");

        }

    }



    // --- دوال التحويل المحدثة لدعم حقل التاريخ ---



    private EmployeeDto convertToDto(Employee employee) {

        if (employee == null)

            return null;

        EmployeeDto dto = new EmployeeDto();

        dto.setId(employee.getId());

        dto.setFullName(employee.getFullName());

        dto.setJobTitle(employee.getJobTitle());

        dto.setDepartment(employee.getDepartment());

        dto.setBasicSalary(employee.getBasicSalary());

        dto.setStatus(employee.getStatus());



        // إرسال التاريخ كـ String للواجهة الأمامية ليعرض في الجدول

        if (employee.getStartDate() != null) {

            dto.setStartDate(employee.getStartDate().toString());

        }



        return dto;

    }



    private Employee convertToEntity(EmployeeDto dto) {

        if (dto == null)

            return null;

        Employee employee = new Employee();



        if (dto.getId() != null) {

            employee.setId(dto.getId());

        }



        employee.setFullName(dto.getFullName());

        employee.setJobTitle(dto.getJobTitle());

        employee.setDepartment(dto.getDepartment());

        employee.setBasicSalary(dto.getBasicSalary());

        employee.setStatus(dto.getStatus());



        // تحويل التاريخ من String إلى LocalDate لحفظه في قاعدة البيانات

        if (dto.getStartDate() != null && !dto.getStartDate().isEmpty()) {

            employee.setStartDate(LocalDate.parse(dto.getStartDate()));

        }



        return employee;

    }

}