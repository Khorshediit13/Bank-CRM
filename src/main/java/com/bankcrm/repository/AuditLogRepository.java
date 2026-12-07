package com.bankcrm.repository;

import com.bankcrm.entity.AuditLog;
import org.springframework.data.jpa.repository.*;

public interface AuditLogRepository
    extends JpaRepository<AuditLog, Long>, JpaSpecificationExecutor<AuditLog> {}
