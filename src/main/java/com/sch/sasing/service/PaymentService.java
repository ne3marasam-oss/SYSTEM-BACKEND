package com.sch.sasing.service;

import com.sch.sasing.dto.PaymentDto;
import com.sch.sasing.entity.Payment;
import com.sch.sasing.entity.StudentFee;
import com.sch.sasing.entity.StudentFeeInstallment;
import com.sch.sasing.entity.StudentFeeStatus;
import com.sch.sasing.entity.JournalEntry;
import com.sch.sasing.repository.AccountRepository;
import com.sch.sasing.repository.PaymentRepository;
import com.sch.sasing.repository.StudentFeeRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {
    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final StudentFeeRepository studentFeeRepository;
    private final JournalEntryService journalEntryService;
    private final AccountRepository accountRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public PaymentService(PaymentRepository paymentRepository,
            StudentFeeRepository studentFeeRepository,
            JournalEntryService journalEntryService,
            AccountRepository accountRepository) {
        this.paymentRepository = paymentRepository;
        this.studentFeeRepository = studentFeeRepository;
        this.journalEntryService = journalEntryService;
        this.accountRepository = accountRepository;
    }

    @Transactional
    public Payment processPayment(PaymentDto paymentDto) {
        logger.info("بدء معالجة دفعة جديدة لمبلغ: {} للسجل: {}", paymentDto.getAmount(), paymentDto.getStudentFeeId());

        // 1. جلب سجل الرسوم مع التأكد من أحدث بيانات من قاعدة البيانات
        StudentFee studentFee = studentFeeRepository.findById(paymentDto.getStudentFeeId())
                .orElseThrow(() -> new RuntimeException("سجل الرسوم غير موجود"));

        // 2. إنشاء كائن الدفع (الوصل)
        Payment payment = new Payment();

        // --- إضافة منطق رقم السند التسلسلي ---
        Long nextNumber = generateNextReceiptNumber();
        payment.setReceiptNumber(nextNumber);
        // ------------------------------------

        payment.setStudentFee(studentFee);
        payment.setStudent(studentFee.getStudent());
        payment.setAmount(paymentDto.getAmount());
        payment.setPaymentDate(LocalDateTime.now());
        payment.setPaymentMethod(paymentDto.getPaymentMethod());
        payment.setReferenceNumber(paymentDto.getReferenceNumber());
        payment.setBankAccountId(paymentDto.getBankAccountId());
        payment.setAcademicYear(studentFee.getAcademicYear());

        // 3. حفظ سجل الدفع
        Payment savedPayment = paymentRepository.save(payment);

        // 4. توزيع المبلغ المدفوع على الأقساط (تم تمرير paymentDto بالكامل هنا)
        distributePaymentToInstallments(studentFee, paymentDto);

        // 5. تحديث إجمالي المدفوعات في سجل الرسوم الرئيسى
        refreshStudentFeePaidAmount(studentFee);

        // 6. إنشاء القيد المحاسبي مع توضيح الوصف
        // 6. إنشاء القيد المحاسبي مع تمرير كائن الدفع للحصول على رقم السند
           createJournalEntryForPayment(savedPayment, studentFee, paymentDto);

        // تنظيف الكاش لضمان مطابقة البيانات بين الـ Memory والقاعدة
        entityManager.flush();

        logger.info("تم حفظ السند بنجاح برقم تسلسلي: {}", nextNumber);
        return savedPayment;
    }

    /**
     * دالة لتوليد الرقم التسلسلي التالي بناءً على أكبر رقم موجود في القاعدة
     */
    private Long generateNextReceiptNumber() {
        Long maxNumber = paymentRepository.findMaxReceiptNumber();
        return (maxNumber == null) ? 1L : maxNumber + 1;
    }

    /**
     * توزيع مبلغ السداد على الأقساط (مع دعم استهداف قسط محدد أو التوزيع التلقائي)
     */
    private void distributePaymentToInstallments(StudentFee studentFee, PaymentDto paymentDto) {
        if (studentFee.getInstallments() == null || studentFee.getInstallments().isEmpty()) {
            return;
        }

        BigDecimal remainingPayment = paymentDto.getAmount();

        // إذا قامت الواجهة بتحديد قسط معين يتم سداده مباشرة
        if (paymentDto.getInstallmentNumber() != null) {
            for (StudentFeeInstallment installment : studentFee.getInstallments()) {
                if (installment.getInstallmentNumber().equals(paymentDto.getInstallmentNumber())) {
                    BigDecimal instPaid = installment.getPaidAmount() != null ? installment.getPaidAmount() : BigDecimal.ZERO;
                    BigDecimal instAmount = installment.getAmount() != null ? installment.getAmount() : BigDecimal.ZERO;
                    BigDecimal instRemaining = instAmount.subtract(instPaid);

                    BigDecimal amountToPay = remainingPayment.min(instRemaining);
                    BigDecimal newPaid = instPaid.add(amountToPay);
                    BigDecimal newRemaining = instAmount.subtract(newPaid);

                    installment.setPaidAmount(newPaid);
                    installment.setRemainingAmount(newRemaining);

                    if (newRemaining.compareTo(BigDecimal.ZERO) == 0) {
                        installment.setStatus(StudentFeeStatus.PAID);
                    } else {
                        installment.setStatus(StudentFeeStatus.PARTIALLY_PAID);
                    }
                    break;
                }
            }
        } else {
            // التوزيع التلقائي بالترتيب إذا كان السداد عاماً
            for (StudentFeeInstallment installment : studentFee.getInstallments()) {
                if (remainingPayment.compareTo(BigDecimal.ZERO) <= 0) {
                    break;
                }

                BigDecimal instAmount = installment.getAmount() != null ? installment.getAmount() : BigDecimal.ZERO;
                BigDecimal instPaid = installment.getPaidAmount() != null ? installment.getPaidAmount() : BigDecimal.ZERO;
                BigDecimal instRemaining = instAmount.subtract(instPaid);

                if (instRemaining.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal amountToPayOnThis = remainingPayment.min(instRemaining);
                    
                    BigDecimal newPaid = instPaid.add(amountToPayOnThis);
                    BigDecimal newRemaining = instAmount.subtract(newPaid);

                    installment.setPaidAmount(newPaid);
                    installment.setRemainingAmount(newRemaining);

                    if (newRemaining.compareTo(BigDecimal.ZERO) == 0) {
                        installment.setStatus(StudentFeeStatus.PAID);
                    } else {
                        installment.setStatus(StudentFeeStatus.PARTIALLY_PAID);
                    }

                    remainingPayment = remainingPayment.subtract(amountToPayOnThis);
                }
            }
        }

        // حفظ التغييرات الخاصة بالأقساط في قاعدة البيانات
        studentFeeRepository.save(studentFee);
    }

    /**
     * إعادة حساب إجمالي المدفوعات من جدول المدفوعات مباشرة لضمان الدقة
     */
    private void refreshStudentFeePaidAmount(StudentFee fee) {
        List<Payment> allPayments = paymentRepository.findByStudentFeeId(fee.getId());

        BigDecimal totalPaid = allPayments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        fee.setPaidAmount(totalPaid);
        fee.calculateTotals();

        studentFeeRepository.save(fee);
        logger.info("تحديث الحساب: المدفوع الكلي: {} ، المتبقي: {}", totalPaid, fee.getRemainingAmount());
    }
private void createJournalEntryForPayment(Payment savedPayment, StudentFee studentFee, PaymentDto paymentDto) {
        try {
            JournalEntry entry = new JournalEntry();
            entry.setAmount(paymentDto.getAmount());
            entry.setEntryDate(LocalDateTime.now());
            entry.setTransactionType("PAYMENT");

            // ربط رقم السند ليظهر في عمود رقم المستند / السند
            entry.setReferenceNumber(savedPayment.getReceiptNumber().toString()); 
            // أو حسب اسم الحقل لديك في جدول JournalEntry (مثل documentNumber أو referenceNumber)

            // 1. الطرف المدين: الصندوق الرئيسي (كود 1101)
            accountRepository.findByAccountCode("1101").ifPresent(entry::setDebitAccount);

            // 2. الطرف الدائن: ذمم الطلاب (كود 1103)
            accountRepository.findByAccountCode("1103").ifPresent(entry::setCreditAccount); 

            entry.setDescription("سداد رسوم (سند قبض رقم: " + savedPayment.getReceiptNumber() + ") - الطالب: " + studentFee.getStudent().getFullName());
            entry.setAcademicYear(studentFee.getAcademicYear());

            journalEntryService.createEntry(entry);
        } catch (Exception e) {
            logger.error("فشل إنشاء القيد المحاسبي: {}", e.getMessage());
        }
    }
    public List<Payment> getPaymentsByStudentFeeId(Long studentFeeId) {
        return paymentRepository.findByStudentFeeId(studentFeeId);
    }
}