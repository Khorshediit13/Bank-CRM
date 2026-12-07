package com.bankcrm.repository;

import com.bankcrm.entity.Interaction;
import org.springframework.data.jpa.repository.*;

public interface InteractionRepository
    extends JpaRepository<Interaction, Long>, JpaSpecificationExecutor<Interaction> {}
