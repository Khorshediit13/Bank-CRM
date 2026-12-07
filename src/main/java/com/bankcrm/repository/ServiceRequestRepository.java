package com.bankcrm.repository;

import com.bankcrm.entity.ServiceRequest;
import org.springframework.data.jpa.repository.*;

public interface ServiceRequestRepository
    extends JpaRepository<ServiceRequest, Long>, JpaSpecificationExecutor<ServiceRequest> {}
