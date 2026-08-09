package com.sch.sasing.service;



import com.sch.sasing.entity.Employee;

import com.sch.sasing.repository.EmployeeRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional; // مهم للحذف

import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

import java.util.Optional;



@Service

public class EmployeeService {



    @Autowired

    private EmployeeRepository employeeRepository;



    /**

     * جلب قائمة بجميع الموظفين.

     */

    public List<Employee> getAllEmployees() {

        return employeeRepository.findAll();

    }



       


    /**

     * البحث عن موظف بواسطة الرقم التعريفي.

     */

    public Optional<Employee> getEmployeeById(Long id) {

        return employeeRepository.findById(id);

    }



    /**

     * حفظ بيانات الموظف.

     * تضمن هذه الدالة تعيين الحالة "Active" تلقائياً إذا لم تكن موجودة.

     */

    @Transactional

    public Employee saveEmployee(Employee employee) {

        if (!StringUtils.hasText(employee.getStatus())) {

            employee.setStatus("Active");

        }

        

        // Hibernate سيهتم بحفظ حقل startDate تلقائياً إذا كان موجوداً في الـ Entity

        return employeeRepository.save(employee);

    }



    /**

     * حذف موظف من النظام.

     * أضفنا @Transactional لضمان نجاح الحذف إذا كانت هناك قيود.

     */

    @Transactional

    public void deleteEmployee(Long id) {

        if (employeeRepository.existsById(id)) {

            employeeRepository.deleteById(id);

        }

    }



    /**

     * البحث المتقدم عن الموظفين بالاسم.

     */

    public List<Employee> searchEmployeesByName(String name) {
        if (!StringUtils.hasText(name)) {
            return employeeRepository.findAll();
        }
        return employeeRepository.findByFullNameContainingIgnoreCase(name);
    }



    /**

     * جلب الموظفين بناءً على القسم.

     */

    public List<Employee> getEmployeesByDepartment(String department) {

        return employeeRepository.findByDepartment(department);

    }


   

}

