package com.example.movieTicketBooking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingResponseDTO {
    private Long bookingId;
    private String confirmationNumber;
    private Long customerId;
    private Long showId;
    private Set<String> bookedSeats;
    private Double totalPrice;
    private Double discountApplied;
    private Double finalPrice;
    private String status;
    private LocalDateTime bookingDate;
    private String discountRemarks;
}
