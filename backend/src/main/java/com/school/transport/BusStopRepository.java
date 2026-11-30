package com.school.transport;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BusStopRepository extends JpaRepository<BusStop, Long> {

    List<BusStop> findAllByRouteIdAndIsDeletedOrderBySortOrderAsc(Long routeId, Integer isDeleted);

    Optional<BusStop> findByIdAndIsDeleted(Long id, Integer isDeleted);
}
