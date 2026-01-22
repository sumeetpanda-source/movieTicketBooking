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
public class ShowDTO {
    private Long id;
    private Long movieId;
    private String movieTitle;
    private Long theatreId;
    private String theatreName;
    private String theatreCity;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Double price;
    private Integer totalSeats;
    private Integer availableSeats;
    private Set<String> seatInventory;
    private String status;
}
