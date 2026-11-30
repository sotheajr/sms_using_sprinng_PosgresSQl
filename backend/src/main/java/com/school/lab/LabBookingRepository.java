package com.school.lab;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface LabBookingRepository extends JpaRepository<LabBooking, Long> {

    List<LabBooking> findAllByBranchIdAndIsDeletedOrderByBookingDateDescCreatedAtDesc(Long branchId, Integer isDeleted);

    List<LabBooking> findAllByRoomIdAndBookingDateAndIsDeleted(Long roomId, LocalDate bookingDate, Integer isDeleted);

    List<LabBooking> findAllByBookingDateAndIsDeleted(LocalDate bookingDate, Integer isDeleted);

    Optional<LabBooking> findByIdAndIsDeleted(Long id, Integer isDeleted);

    Optional<LabBooking> findFirstByRoomIdAndBookingDateAndTimeSlotIdAndStatusAndIsDeleted(
            Long roomId, LocalDate bookingDate, Long timeSlotId, String status, Integer isDeleted
    );

    long countByBranchIdAndStatusAndIsDeleted(Long branchId, String status, Integer isDeleted);
}
