package com.example.movieTicketBooking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BulkBookingRequestDTO {
    private Long customerId;
    private List<Long> showIds;
    private List<java.util.Set<String>> seatNumbersList; // List of seat sets for each show
}
