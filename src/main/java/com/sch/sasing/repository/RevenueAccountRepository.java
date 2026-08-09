package com.sch.sasing.repository;


import com.sch.sasing.entity.RevenueAccount; // إن وجدت، أو أنشئها
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RevenueAccountRepository extends JpaRepository<RevenueAccount, Long> {
}