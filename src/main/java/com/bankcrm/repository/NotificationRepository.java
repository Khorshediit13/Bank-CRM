package com.bankcrm.repository;

import com.bankcrm.entity.Notification;
import org.springframework.data.jpa.repository.*;

public interface NotificationRepository
    extends JpaRepository<Notification, Long>, JpaSpecificationExecutor<Notification> {}
