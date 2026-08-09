package com.sch.sasing.repository;

import com.sch.sasing.entity.RevenueVoucher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RevenueVoucherRepository extends JpaRepository<RevenueVoucher, Long> {
}