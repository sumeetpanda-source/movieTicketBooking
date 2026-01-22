package com.example.movieTicketBooking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShowCreateUpdateDTO {
    private Long movieId;
    private Long theatreId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Double price;
    private Integer totalSeats;
}
