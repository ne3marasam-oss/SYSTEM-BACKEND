package com.sch.sasing.repository;

import com.sch.sasing.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    // 1. لجلب الحسابات حسب النوع (تستخدم في التقارير والإقفال السنوي)
    List<Account> findByAccountType(String accountType);

    // 2. للبحث عن حساب معين بالاسم
    Optional<Account> findByName(String name);

    // 3. للبحث بكود الحساب المقترن بالحقلين code و accountCode
    Optional<Account> findByCode(String code);

    Optional<Account> findByAccountCode(String accountCode);

    // 4. لجلب الحسابات الجذرية الرئيسية (التي ليس لها أب) لبناء الشجرة
    List<Account> findByParentIsNull();

    // 💡 دالة مرنة إضافية للبحث عن الحساب بالكود بأي من الحقلين لمنع الأخطاء أثناء الإضافة
    @Query("SELECT a FROM Account a WHERE a.accountCode = :code OR a.code = :code")
    Optional<Account> findByAnyCode(@Param("code") String code);

    // 5. لجلب الحسابات الفرعية الإيرادية بطريقة آمنة ومتوافقة مع Hibernate 6
    @Query("SELECT a FROM Account a WHERE a.accountType = 'REVENUE'")
    List<Account> findRevenueSubAccounts();
}