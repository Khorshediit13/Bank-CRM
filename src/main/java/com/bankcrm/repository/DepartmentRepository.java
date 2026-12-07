package com.bankcrm.repository;

import com.bankcrm.entity.Department;
import org.springframework.data.jpa.repository.*;

public interface DepartmentRepository
    extends JpaRepository<Department, Long>, JpaSpecificationExecutor<Department> {}
