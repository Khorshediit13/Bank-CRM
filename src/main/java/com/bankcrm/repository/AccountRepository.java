package com.bankcrm.repository;

import com.bankcrm.entity.Account;
import org.springframework.data.jpa.repository.*;

public interface AccountRepository
    extends JpaRepository<Account, Long>, JpaSpecificationExecutor<Account> {}
