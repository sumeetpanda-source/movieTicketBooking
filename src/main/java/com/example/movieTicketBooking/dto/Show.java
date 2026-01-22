package com.example.movieTicketBooking.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Show {
    private Long id;
    private String movieName;
    private String theatreName;
    private String theatreCity;
    private LocalDateTime startTime;
    private int totalSeats;
    private int availableSeats;
    private double basePrice;
}