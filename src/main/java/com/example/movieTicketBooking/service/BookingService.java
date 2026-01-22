package com.example.movieTicketBooking.service;

import com.example.movieTicketBooking.dto.BookingRequestDTO;
import com.example.movieTicketBooking.dto.BookingResponseDTO;
import com.example.movieTicketBooking.dto.BulkBookingRequestDTO;
import java.util.List;

/**
 * Service interface for booking operations
 * Handles ticket booking with discount logic
 */
public interface BookingService {

    /**
     * Book movie tickets for a show with seat selection
     * Applies discounts:
     * - 50% discount on third ticket for supported cities and theatres
     * - 20% discount for afternoon shows (12:00 PM to 4:59 PM)
     * 
     * @param bookingRequest DTO containing customer ID, show ID, and selected seats
     * @return BookingResponseDTO with confirmation details
     */
    BookingResponseDTO bookTickets(BookingRequestDTO bookingRequest);

    /**
     * Cancel a booking
     * 
     * @param bookingId Booking ID
     * @return true if cancellation successful
     */
    boolean cancelBooking(Long bookingId);

    /**
     * Get booking details by confirmation number
     * 
     * @param confirmationNumber Confirmation number
     * @return BookingResponseDTO
     */
    BookingResponseDTO getBookingByConfirmationNumber(String confirmationNumber);

    /**
     * Get all bookings for a customer
     * 
     * @param customerId Customer ID
     * @return List of bookings
     */
    List<BookingResponseDTO> getCustomerBookings(Long customerId);

    /**
     * Book multiple shows in bulk (e.g., group booking)
     * 
     * @param bulkBookingRequest Contains customer ID and list of shows with seats
     * @return List of booking confirmations
     */
    List<BookingResponseDTO> bulkBookTickets(BulkBookingRequestDTO bulkBookingRequest);

    /**
     * Cancel multiple bookings in bulk
     * 
     * @param bookingIds List of booking IDs to cancel
     * @return true if all cancellations successful
     */
    boolean bulkCancelBookings(List<Long> bookingIds);
}
