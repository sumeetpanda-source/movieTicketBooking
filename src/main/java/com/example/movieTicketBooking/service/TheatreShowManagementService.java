package com.example.movieTicketBooking.service;

import com.example.movieTicketBooking.dto.ShowCreateUpdateDTO;
import com.example.movieTicketBooking.dto.ShowDTO;
import java.util.Set;

/**
 * Service interface for theatre operations
 * Allows theatres to manage shows and seat inventory
 */
public interface TheatreShowManagementService {

    /**
     * Create a new show for a theatre
     * 
     * @param showCreateUpdateDTO DTO with show details
     * @return Created show DTO
     */
    ShowDTO createShow(ShowCreateUpdateDTO showCreateUpdateDTO);

    /**
     * Update an existing show
     * 
     * @param showId              Show ID
     * @param showCreateUpdateDTO DTO with updated details
     * @return Updated show DTO
     */
    ShowDTO updateShow(Long showId, ShowCreateUpdateDTO showCreateUpdateDTO);

    /**
     * Delete/cancel a show
     * 
     * @param showId Show ID
     * @return true if deletion successful
     */
    boolean deleteShow(Long showId);

    /**
     * Allocate seat inventory for a show
     * 
     * @param showId      Show ID
     * @param seatNumbers Set of seat numbers to allocate
     * @return true if allocation successful
     */
    boolean allocateSeatInventory(Long showId, Set<String> seatNumbers);

    /**
     * Update seat inventory (add or remove seats)
     * 
     * @param showId      Show ID
     * @param seatNumbers Set of seat numbers to add
     * @return true if update successful
     */
    boolean updateSeatInventory(Long showId, Set<String> seatNumbers);

    /**
     * Get available seats for a show
     * 
     * @param showId Show ID
     * @return Set of available seat numbers
     */
    Set<String> getAvailableSeats(Long showId);
}
