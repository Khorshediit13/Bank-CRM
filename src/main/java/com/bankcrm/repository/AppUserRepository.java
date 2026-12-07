package com.bankcrm.repository;

import com.bankcrm.entity.AppUser;
import org.springframework.data.jpa.repository.*;

public interface AppUserRepository
    extends JpaRepository<AppUser, Long>, JpaSpecificationExecutor<AppUser> {
  java.util.Optional<AppUser> findByUsername(String username);
}
