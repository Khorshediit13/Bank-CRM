package com.bankcrm.repository;

import com.bankcrm.entity.Task;
import org.springframework.data.jpa.repository.*;

public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {}
