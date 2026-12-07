package com.bankcrm.repository;

import com.bankcrm.entity.Customer;
import org.springframework.data.jpa.repository.*;

public interface CustomerRepository
    extends JpaRepository<Customer, Long>, JpaSpecificationExecutor<Customer> {}
