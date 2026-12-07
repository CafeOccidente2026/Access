package com.cafeoccidente.backend.accounting.repository;

import com.cafeoccidente.backend.accounting.entity.AccountingAccount;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountingAccountRepository extends JpaRepository<AccountingAccount, Long> {

    List<AccountingAccount> findAllByOrderByFileDescTypeAscSequenceAsc();
}
