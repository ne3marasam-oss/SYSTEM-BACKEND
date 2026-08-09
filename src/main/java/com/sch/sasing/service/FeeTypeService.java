package com.sch.sasing.service;

import com.sch.sasing.entity.FeeType;
import com.sch.sasing.repository.FeeTypeRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class FeeTypeService {

    private final FeeTypeRepository feeTypeRepository;

    public FeeTypeService(FeeTypeRepository feeTypeRepository) {
        this.feeTypeRepository = feeTypeRepository;
    }

    /**
     * جلب جميع أنواع الرسوم
     */
    public List<FeeType> findAll() {
        return feeTypeRepository.findAll();
    }

    /**
     * حفظ نوع رسوم جديد
     */
    public FeeType save(FeeType feeType) {
        return feeTypeRepository.save(feeType);
    }

    /**
     * جلب الرسوم بناءً على السنة الأكاديمية
     */
    public List<FeeType> getFeeTypesByAcademicYear(Long academicYearId) {
        return feeTypeRepository.findByAcademicYearId(academicYearId);
    }

    /**
     * تحديث نوع رسوم موجود
     * هذه الدالة تعالج مشكلة فشل التعديل من خلال ربط الحقول بشكل صحيح
     */
    public FeeType update(Long id, FeeType details) {
        return feeTypeRepository.findById(id).map(feeType -> {
            // تحديث الاسم (سيرتبط بعمود fee_name في قاعدة البيانات بفضل @Column في Entity)
            feeType.setName(details.getName());
            
            // تحديث الحقول الأساسية
            feeType.setAmount(details.getAmount());
            feeType.setDescription(details.getDescription());
            feeType.setIsActive(details.getIsActive());
            
            // تحديث السنة الأكاديمية (الربط ManyToOne)
            if (details.getAcademicYear() != null) {
                feeType.setAcademicYear(details.getAcademicYear());
            }
            
            // حفظ التغييرات وإعادة الكائن المحدث
            return feeTypeRepository.save(feeType);
        }).orElse(null); // يعيد null إذا لم يجد المعرف، والـ Controller سيتعامل معها بإرجاع 404
    }

    /**
     * حذف نوع رسوم
     */
    public void delete(Long id) {
        feeTypeRepository.deleteById(id);
    }
}