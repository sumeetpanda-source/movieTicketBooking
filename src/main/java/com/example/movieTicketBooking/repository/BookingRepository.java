package com.example.movieTicketBooking.repository;

import com.example.movieTicketBooking.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByCustomerId(Long customerId);

    List<Booking> findByShowId(Long showId);

    Optional<Booking> findByConfirmationNumber(String confirmationNumber);

    @Query("SELECT b FROM Booking b WHERE b.customer.id = :customerId " +
            "AND b.bookingDate BETWEEN :startDate AND :endDate")
    List<Booking> findBookingsByCustomerAndDateRange(@Param("customerId") Long customerId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT b FROM Booking b WHERE b.show.id = :showId AND b.status != 'CANCELLED'")
    List<Booking> findActiveBookingsByShow(@Param("showId") Long showId);

    @Query("SELECT b FROM Booking b WHERE b.isBulkBooking = true AND b.bulkBookingId = :bulkBookingId")
    List<Booking> findBookingsByBulkBookingId(@Param("bulkBookingId") Long bulkBookingId);
}
