package com.example.movieTicketBooking.service;

import com.example.movieTicketBooking.dto.ShowDTO;
import com.example.movieTicketBooking.dto.TheatreShowsByCityDateDTO;
import com.example.movieTicketBooking.model.Show;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service interface for browsing shows and theatres
 * Handles read scenarios for customers
 */
public interface ShowBrowsingService {

    /**
     * Browse theatres currently running a specific movie in a town for a given date
     * 
     * @param city    City name
     * @param movieId Movie ID
     * @param date    Date to browse shows
     * @return List of TheatreShowsByCityDateDTO containing theatre and show
     *         information
     */
    List<TheatreShowsByCityDateDTO> browseTheatresByMovieInCity(String city, Long movieId, LocalDate date);

    /**
     * Get all shows for a specific theatre on a given date
     * 
     * @param theatreId Theatre ID
     * @param date      Date
     * @return List of shows
     */
    List<ShowDTO> getShowsByTheatreAndDate(Long theatreId, LocalDate date);

    /**
     * Get available shows between two times (for browsing with time filter)
     * 
     * @param city          City name
     * @param movieId       Movie ID
     * @param startDateTime Start time
     * @param endDateTime   End time
     * @return List of shows
     */
    List<ShowDTO> getShowsByCityMovieAndTimeRange(String city, Long movieId, LocalDateTime startDateTime,
            LocalDateTime endDateTime);

    /**
     * Get show details by ID
     * 
     * @param showId Show ID
     * @return ShowDTO
     */
    ShowDTO getShowById(Long showId);
}
