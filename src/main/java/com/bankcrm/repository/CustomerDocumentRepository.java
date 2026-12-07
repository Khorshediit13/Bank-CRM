package com.bankcrm.repository;

import com.bankcrm.entity.CustomerDocument;
import org.springframework.data.jpa.repository.*;

public interface CustomerDocumentRepository
    extends JpaRepository<CustomerDocument, Long>, JpaSpecificationExecutor<CustomerDocument> {}
