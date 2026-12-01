package com.lumengear.repo;

import com.lumengear.domain.AccessoryCheck;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccessoryCheckRepository extends JpaRepository<AccessoryCheck, Long> {

    List<AccessoryCheck> findByCheckoutIdOrderByIdAsc(Long checkoutId);

    List<AccessoryCheck> findByReturnRecordIdOrderByIdAsc(Long returnRecordId);
}
