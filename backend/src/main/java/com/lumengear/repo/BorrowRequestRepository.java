package com.lumengear.repo;

import com.lumengear.domain.BorrowRequest;
import com.lumengear.domain.RequestStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BorrowRequestRepository extends JpaRepository<BorrowRequest, Long> {

    long countByRequestNoStartingWith(String prefix);

    long countByStatus(RequestStatus status);

    long countByStatusIn(Collection<RequestStatus> statuses);

    boolean existsByBorrowerIdAndGearItemIdAndStatusIn(Long borrowerId, Long gearItemId, Collection<RequestStatus> statuses);

    @Query("select r.status, count(r) from BorrowRequest r group by r.status")
    List<Object[]> countGroupByStatus();

    @EntityGraph(attributePaths = {"borrower", "gearItem", "reviewer"})
    @Query("select r from BorrowRequest r order by r.createdAt desc")
    List<BorrowRequest> findAllDetailed();

    @EntityGraph(attributePaths = {"borrower", "gearItem", "reviewer"})
    @Query("select r from BorrowRequest r where r.borrower.id = :borrowerId order by r.createdAt desc")
    List<BorrowRequest> findDetailedByBorrower(@Param("borrowerId") Long borrowerId);

    @EntityGraph(attributePaths = {"borrower", "gearItem", "reviewer"})
    @Query("select r from BorrowRequest r where r.id = :id")
    Optional<BorrowRequest> findDetailedById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"borrower", "gearItem", "reviewer"})
    @Query("select r from BorrowRequest r where r.gearItem.id = :gearId and r.status = :status")
    Optional<BorrowRequest> findByGearAndStatus(@Param("gearId") Long gearId, @Param("status") RequestStatus status);

    @EntityGraph(attributePaths = {"borrower", "gearItem", "reviewer"})
    @Query("select r from BorrowRequest r where r.gearItem.id = :gearId and r.status in :statuses")
    Optional<BorrowRequest> findByGearAndStatusIn(@Param("gearId") Long gearId, @Param("statuses") Collection<RequestStatus> statuses);
}
