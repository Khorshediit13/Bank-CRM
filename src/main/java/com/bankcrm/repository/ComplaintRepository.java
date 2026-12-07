package com.bankcrm.repository;

import com.bankcrm.entity.Complaint;
import org.springframework.data.jpa.repository.*;

public interface ComplaintRepository
    extends JpaRepository<Complaint, Long>, JpaSpecificationExecutor<Complaint> {}
