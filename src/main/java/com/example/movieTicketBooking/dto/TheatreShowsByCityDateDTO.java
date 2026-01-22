package com.example.movieTicketBooking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TheatreShowsByCityDateDTO {
    private Long theatreId;
    private String theatreName;
    private String city;
    private String address;
    private LocalDate date;
    private List<ShowDTO> shows;
}
