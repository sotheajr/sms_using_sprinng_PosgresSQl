package com.school.transport;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BusRouteRepository extends JpaRepository<BusRoute, Long> {

    List<BusRoute> findAllByIsDeletedOrderByCreatedAtDesc(Integer isDeleted);

    List<BusRoute> findAllByIsActiveAndIsDeletedOrderByNameAsc(Integer isActive, Integer isDeleted);

    Optional<BusRoute> findByIdAndIsDeleted(Long id, Integer isDeleted);

    long countByIsDeleted(Integer isDeleted);
}
