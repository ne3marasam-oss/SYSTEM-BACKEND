package com.sch.sasing.repository;

import com.sch.sasing.entity.RevenueView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RevenueViewRepository extends JpaRepository<RevenueView, Long> {
    
    // تعديل الدالة لجلب المقبوضات (PAYMENT) فقط وتجاهل المصروفات (EXPENSE)
    @Query("SELECT r FROM RevenueView r WHERE r.transactionType = 'PAYMENT' ORDER BY r.entryDate DESC")
    List<RevenueView> findOnlyRevenues();
}