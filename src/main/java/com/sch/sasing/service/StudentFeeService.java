package com.sch.sasing.service;

import com.sch.sasing.dto.StudentFeeDto;
import com.sch.sasing.entity.Account;
import com.sch.sasing.entity.JournalEntry;
import com.sch.sasing.entity.StudentFee;
import com.sch.sasing.entity.StudentFeeInstallment;
import com.sch.sasing.entity.StudentFeeStatus;
import com.sch.sasing.repository.AcademicYearRepository;
import com.sch.sasing.repository.AccountRepository;
import com.sch.sasing.repository.FeeTypeRepository;
import com.sch.sasing.repository.JournalEntryRepository;
import com.sch.sasing.repository.StudentInstallmentRepository;
import com.sch.sasing.repository.StudentFeeRepository;
import com.sch.sasing.repository.StudentRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentFeeService {

    @Autowired
    private StudentFeeRepository studentFeeRepository;
    @Autowired
    private FeeTypeRepository feeTypeRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private AcademicYearRepository academicYearRepository;
    @Autowired
    private JournalEntryRepository journalEntryRepository;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private StudentInstallmentRepository studentInstallmentRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public List<StudentFeeDto> getAllStudentFeesAsDtos() {
        List<StudentFee> fees = studentFeeRepository.findAll();
        return fees.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public List<StudentFee> getAllStudentFees() {
        return studentFeeRepository.findAll();
    }

    @Transactional
    public StudentFeeDto saveStudentFeeAsDto(StudentFeeDto dto) {
        StudentFee savedFee = saveStudentFeeEntity(dto);
        return convertToDto(savedFee);
    }

    @Transactional
    public StudentFee saveStudentFee(StudentFeeDto dto) {
        return saveStudentFeeEntity(dto);
    }

    private StudentFee saveStudentFeeEntity(StudentFeeDto dto) {
        StudentFee fee = new StudentFee();

        studentRepository.findById(dto.getStudentId()).ifPresent(fee::setStudent);
        academicYearRepository.findById(dto.getAcademicYearId()).ifPresent(fee::setAcademicYear);
        var feeTypeOpt = feeTypeRepository.findById(dto.getFeeTypeId());
        feeTypeOpt.ifPresent(fee::setFeeType);

        BigDecimal tuition = dto.getTuitionFee() != null ? dto.getTuitionFee() : BigDecimal.ZERO;
        BigDecimal reg = dto.getRegistrationFee() != null ? dto.getRegistrationFee() : BigDecimal.ZERO;
        BigDecimal books = dto.getBooksFee() != null ? dto.getBooksFee() : BigDecimal.ZERO;
        BigDecimal trans = dto.getTransportFee() != null ? dto.getTransportFee() : BigDecimal.ZERO;
        BigDecimal act = dto.getActivitiesFee() != null ? dto.getActivitiesFee() : BigDecimal.ZERO;
        BigDecimal uniform = dto.getUniformFee() != null ? dto.getUniformFee() : BigDecimal.ZERO; 
        BigDecimal discPerc = dto.getDiscountPercentage() != null ? dto.getDiscountPercentage() : BigDecimal.ZERO;

        BigDecimal discountVal = tuition.multiply(discPerc).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        BigDecimal finalTotal = tuition.subtract(discountVal).add(reg).add(books).add(trans).add(act).add(uniform);

        fee.setTuitionFee(tuition);
        fee.setRegistrationFee(reg);
        fee.setBooksFee(books);
        fee.setTransportFee(trans);
        fee.setActivitiesFee(act);
        fee.setUniformFee(uniform); 
        fee.setDiscountPercentage(discPerc);
        fee.setDiscount(discountVal);
        fee.setTotalAllocatedAmount(finalTotal); 
        fee.setAmountDue(finalTotal);
        fee.setRemainingAmount(finalTotal);
        fee.setPaidAmount(BigDecimal.ZERO);
        fee.setStatus(StudentFeeStatus.PENDING);
        fee.setDueDate(dto.getDueDate());
        fee.setAmount(feeTypeOpt.map(f -> f.getAmount()).orElse(BigDecimal.ZERO));

        StudentFee savedFee = studentFeeRepository.save(fee);

        if (dto.getInstallments() != null && !dto.getInstallments().isEmpty()) {
            for (StudentFeeDto.InstallmentDto instDto : dto.getInstallments()) {
                StudentFeeInstallment installment = new StudentFeeInstallment();
                installment.setStudentFee(savedFee);
                installment.setInstallmentNumber(instDto.getInstallmentNumber());
                installment.setAmount(instDto.getAmount());
                installment.setPaidAmount(BigDecimal.ZERO);
                installment.setRemainingAmount(instDto.getAmount()); 
                installment.setDueDate(instDto.getDueDate());
                installment.setStatus(StudentFeeStatus.PENDING);
                
                studentInstallmentRepository.save(installment);
            }
        } else {
            StudentFeeInstallment defaultInstallment = new StudentFeeInstallment();
            defaultInstallment.setStudentFee(savedFee);
            defaultInstallment.setInstallmentNumber(1);
            defaultInstallment.setAmount(finalTotal);
            defaultInstallment.setPaidAmount(BigDecimal.ZERO);
            defaultInstallment.setRemainingAmount(finalTotal);
            defaultInstallment.setDueDate(dto.getDueDate());
            defaultInstallment.setStatus(StudentFeeStatus.PENDING);
            
            studentInstallmentRepository.save(defaultInstallment);
        }

        createJournalEntriesForFee(savedFee);

        return savedFee;
    }

    private StudentFeeDto convertToDto(StudentFee fee) {
        StudentFeeDto dto = new StudentFeeDto();
        dto.setId(fee.getId());
        
        if (fee.getStudent() != null) {
            dto.setStudentId(fee.getStudent().getId());
            dto.setStudent(fee.getStudent());
            dto.setStudentName(fee.getStudent().getFullName());
        } else {
            dto.setStudentName("غير محدد");
        }

        if (fee.getAcademicYear() != null) {
            dto.setAcademicYearId(fee.getAcademicYear().getId());
            dto.setAcademicYear(fee.getAcademicYear());
            dto.setAcademicYearName(fee.getAcademicYear().getName());
        } else {
            dto.setAcademicYearName("غير محدد");
        }

        dto.setFeeTypeId(fee.getFeeType() != null ? fee.getFeeType().getId() : null);
        
        BigDecimal baseAmount = fee.getAmount();
        if ((baseAmount == null || baseAmount.compareTo(BigDecimal.ZERO) == 0) && fee.getFeeType() != null) {
            baseAmount = fee.getFeeType().getAmount();
        }
        dto.setAmount(baseAmount != null ? baseAmount : BigDecimal.ZERO);

        dto.setRegistrationFee(fee.getRegistrationFee());
        dto.setTuitionFee(fee.getTuitionFee());
        dto.setOriginalTuitionFee(fee.getTotalAllocatedAmount());
        dto.setDiscountPercentage(fee.getDiscountPercentage());
        dto.setTransportFee(fee.getTransportFee());
        dto.setBooksFee(fee.getBooksFee());
        dto.setActivitiesFee(fee.getActivitiesFee());
        dto.setUniformFee(fee.getUniformFee());
        dto.setAmountDue(fee.getAmountDue());
        dto.setPaidAmount(fee.getPaidAmount());
        dto.setRemainingAmount(fee.getRemainingAmount());
        dto.setStatus(fee.getStatus() != null ? fee.getStatus().name() : null);
        dto.setDueDate(fee.getDueDate());

        // 🌟 التعديل هنا لتمرير كافة تفاصيل القسط (بما فيها المدفوع والمتبقي والحالة) إلى الـ DTO
        if (fee.getInstallments() != null && !fee.getInstallments().isEmpty()) {
            List<StudentFeeDto.InstallmentDto> instDtos = fee.getInstallments().stream().map(inst -> {
                StudentFeeDto.InstallmentDto iDto = new StudentFeeDto.InstallmentDto();
                iDto.setInstallmentNumber(inst.getInstallmentNumber());
                iDto.setAmount(inst.getAmount());
                iDto.setPaidAmount(inst.getPaidAmount());
                iDto.setRemainingAmount(inst.getRemainingAmount());
                iDto.setDueDate(inst.getDueDate());
                iDto.setStatus(inst.getStatus() != null ? inst.getStatus().name() : null);
                return iDto;
            }).collect(Collectors.toList());
            dto.setInstallments(instDtos);
        }

        return dto;
    }

    private void createJournalEntriesForFee(StudentFee fee) {
        // 🌟 التعديل هنا: البحث عن حساب "ذمم الطلاب" بالكود الصحيح 1103 بدلاً من 1102 (صندوق المحاسب)
        Account debitAcc = accountRepository.findByAccountCode("1103").orElse(null);
        if (debitAcc == null) {
            throw new RuntimeException("فشل إنشاء القيد: لم يتم العثور على حساب ذمم الطلاب برمز 1103");
        }

        String studentName = (fee.getStudent() != null) ? fee.getStudent().getFullName() : "طالب غير معروف";
        String yearName = (fee.getAcademicYear() != null) ? " - للعام الدراسي: " + fee.getAcademicYear().getName() : "";

        BigDecimal netTuition = fee.getTuitionFee().subtract(fee.getDiscount() != null ? fee.getDiscount() : BigDecimal.ZERO);
        if (netTuition.compareTo(BigDecimal.ZERO) > 0) {
            saveSingleJournalEntry(debitAcc, "4101", netTuition, "FEE_ACCRUAL", "استحقاق الرسوم الدراسية - الطالب: " + studentName + yearName, fee);
        }

        if (fee.getRegistrationFee() != null && fee.getRegistrationFee().compareTo(BigDecimal.ZERO) > 0) {
            saveSingleJournalEntry(debitAcc, "4102", fee.getRegistrationFee(), "FEE_ACCRUAL", "استحقاق رسوم التسجيل - الطالب: " + studentName, fee);
        }

        if (fee.getBooksFee() != null && fee.getBooksFee().compareTo(BigDecimal.ZERO) > 0) {
            saveSingleJournalEntry(debitAcc, "4103", fee.getBooksFee(), "FEE_ACCRUAL", "استحقاق رسوم الكتب - الطالب: " + studentName, fee);
        }

        if (fee.getTransportFee() != null && fee.getTransportFee().compareTo(BigDecimal.ZERO) > 0) {
            saveSingleJournalEntry(debitAcc, "4104", fee.getTransportFee(), "FEE_ACCRUAL", "استحقاق رسوم الباص - الطالب: " + studentName, fee);
        }

        if (fee.getActivitiesFee() != null && fee.getActivitiesFee().compareTo(BigDecimal.ZERO) > 0) {
            saveSingleJournalEntry(debitAcc, "4105", fee.getActivitiesFee(), "FEE_ACCRUAL", "استحقاق رسوم الأنشطة - الطالب: " + studentName, fee);
        }

        if (fee.getUniformFee() != null && fee.getUniformFee().compareTo(BigDecimal.ZERO) > 0) {
            saveSingleJournalEntry(debitAcc, "4106", fee.getUniformFee(), "FEE_ACCRUAL", "استحقاق رسوم الزي المدرسي - الطالب: " + studentName, fee);
        }
    }
    private void saveSingleJournalEntry(Account debitAcc, String creditAccountCode, BigDecimal amount, String type, String description, StudentFee fee) {
        Account creditAcc = accountRepository.findByAccountCode(creditAccountCode).orElse(null);
        if (creditAcc == null) {
            throw new RuntimeException("فشل إنشاء القيد المحاسبي: الحساب الفرعي للإيرادات برمز (" + creditAccountCode + ") غير موجود.");
        }

        JournalEntry entry = new JournalEntry();
        entry.setAmount(amount);
        entry.setTransactionType(type);
        entry.setDescription(description);
        entry.setEntryDate(LocalDateTime.now());
        entry.setAcademicYear(fee.getAcademicYear());
        entry.setDebitAccount(debitAcc);
        entry.setCreditAccount(creditAcc);

        journalEntryRepository.save(entry);
    }
}