package com.bankcrm.repository;

import com.bankcrm.entity.CustomerAddress;
import org.springframework.data.jpa.repository.*;

public interface CustomerAddressRepository
    extends JpaRepository<CustomerAddress, Long>, JpaSpecificationExecutor<CustomerAddress> {}
