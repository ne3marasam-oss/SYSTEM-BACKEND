package com.sch.sasing.repository;

import com.sch.sasing.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByAcademicYearId(Long academicYearId);

    List<Transaction> findByTransactionDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    List<Transaction> findByAcademicYear_Id(Long academicYearId);

    List<Transaction> findByDebitAccount_IdOrCreditAccount_Id(Long debitAccountId, Long creditAccountId);

    List<Transaction> findByDebitAccount_IdAndAcademicYear_IdOrCreditAccount_IdAndAcademicYear_Id(
        Long debitId, 
        Long debitAcademicYearId, 
        Long creditId, 
        Long creditAcademicYearId
    );
}