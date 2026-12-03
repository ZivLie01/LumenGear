package com.lumengear.repo;

import com.lumengear.domain.GearItem;
import com.lumengear.domain.GearStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GearItemRepository extends JpaRepository<GearItem, Long> {

    boolean existsByAssetCode(String assetCode);

    long countByStatus(GearStatus status);

    @EntityGraph(attributePaths = "accessories")
    Optional<GearItem> findByAssetCode(String assetCode);

    @EntityGraph(attributePaths = "accessories")
    @Query("select g from GearItem g order by g.assetCode asc")
    List<GearItem> findAllWithAccessories();

    @EntityGraph(attributePaths = "accessories")
    @Query("select g from GearItem g where g.id = :id")
    Optional<GearItem> findDetailedById(@Param("id") Long id);

    @EntityGraph(attributePaths = "accessories")
    @Query("select g from GearItem g where g.qrToken = :token")
    Optional<GearItem> findByQrToken(@Param("token") String token);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from GearItem g where g.id = :id")
    Optional<GearItem> lockById(@Param("id") Long id);
}
