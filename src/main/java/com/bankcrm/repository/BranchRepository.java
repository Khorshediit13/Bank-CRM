package com.bankcrm.repository;

import com.bankcrm.entity.Branch;
import org.springframework.data.jpa.repository.*;

public interface BranchRepository
    extends JpaRepository<Branch, Long>, JpaSpecificationExecutor<Branch> {}
