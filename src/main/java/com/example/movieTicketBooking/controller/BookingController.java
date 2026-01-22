package com.example.movieTicketBooking.controller;

import com.example.movieTicketBooking.dto.BookingRequestDTO;
import com.example.movieTicketBooking.dto.BookingResponseDTO;
import com.example.movieTicketBooking.dto.BulkBookingRequestDTO;
import com.example.movieTicketBooking.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * REST Controller for booking operations
 * Handles B2C write scenarios for customers
 */
@RestController
@RequestMapping("/api/v1/bookings")
@Tag(name = "Bookings", description = "Customer ticket booking and management endpoints")
@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @PostMapping
    @Operation(summary = "Book movie tickets", description = "Book tickets for a show with automatic discount calculation (50% on 3rd ticket, 20% for afternoon shows)")
    @ApiResponse(responseCode = "201", description = "Booking created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid booking request")
    @ApiResponse(responseCode = "409", description = "Seats not available")
    public ResponseEntity<BookingResponseDTO> bookTickets(
            @Valid @RequestBody BookingRequestDTO bookingRequest) {

        log.info("Booking request: customerId={}, showId={}, seats={}",
                bookingRequest.getCustomerId(), bookingRequest.getShowId(), bookingRequest.getSeatNumbers().size());

        try {
            BookingResponseDTO response = bookingService.bookTickets(bookingRequest);
            log.info("Booking created: confirmation={}", response.getConfirmationNumber());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            log.error("Booking failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception e) {
            log.error("Error creating booking", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PostMapping("/bulk")
    @Operation(summary = "Bulk book tickets", description = "Book tickets for multiple shows at once (group booking)")
    @ApiResponse(responseCode = "201", description = "Bulk booking created")
    @ApiResponse(responseCode = "400", description = "Invalid bulk booking request")
    public ResponseEntity<List<BookingResponseDTO>> bulkBookTickets(
            @Valid @RequestBody BulkBookingRequestDTO bulkBookingRequest) {

        log.info("Bulk booking request: customerId={}, shows={}",
                bulkBookingRequest.getCustomerId(), bulkBookingRequest.getShowIds().size());

        try {
            List<BookingResponseDTO> responses = bookingService.bulkBookTickets(bulkBookingRequest);
            log.info("Bulk booking created: {} bookings", responses.size());
            return ResponseEntity.status(HttpStatus.CREATED).body(responses);
        } catch (Exception e) {
            log.error("Error creating bulk booking", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping("/{bookingId}")
    @Operation(summary = "Get booking details")
    @ApiResponse(responseCode = "200", description = "Booking details retrieved")
    @ApiResponse(responseCode = "404", description = "Booking not found")
    public ResponseEntity<BookingResponseDTO> getBooking(
            @Parameter(description = "Booking ID") @PathVariable Long bookingId) {

        log.info("Get booking: {}", bookingId);
        return ResponseEntity.ok().build(); // Implement as needed
    }

    @GetMapping("/confirmation/{confirmationNumber}")
    @Operation(summary = "Get booking by confirmation number")
    @ApiResponse(responseCode = "200", description = "Booking retrieved")
    @ApiResponse(responseCode = "404", description = "Booking not found")
    public ResponseEntity<BookingResponseDTO> getBookingByConfirmation(
            @Parameter(description = "Confirmation number") @PathVariable String confirmationNumber) {

        log.info("Get booking by confirmation: {}", confirmationNumber);

        try {
            BookingResponseDTO response = bookingService.getBookingByConfirmationNumber(confirmationNumber);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Booking not found: {}", confirmationNumber);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get customer's all bookings")
    @ApiResponse(responseCode = "200", description = "Bookings retrieved")
    public ResponseEntity<List<BookingResponseDTO>> getCustomerBookings(
            @Parameter(description = "Customer ID") @PathVariable Long customerId) {

        log.info("Get all bookings for customer: {}", customerId);

        List<BookingResponseDTO> bookings = bookingService.getCustomerBookings(customerId);
        return ResponseEntity.ok(bookings);
    }

    @DeleteMapping("/{bookingId}")
    @Operation(summary = "Cancel booking")
    @ApiResponse(responseCode = "204", description = "Booking cancelled")
    @ApiResponse(responseCode = "404", description = "Booking not found")
    public ResponseEntity<Void> cancelBooking(
            @Parameter(description = "Booking ID") @PathVariable Long bookingId) {

        log.info("Cancel booking: {}", bookingId);

        boolean cancelled = bookingService.cancelBooking(bookingId);
        if (cancelled) {
            log.info("Booking cancelled: {}", bookingId);
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @DeleteMapping("/bulk")
    @Operation(summary = "Bulk cancel bookings")
    @ApiResponse(responseCode = "204", description = "Bookings cancelled")
    public ResponseEntity<Void> bulkCancelBookings(
            @Parameter(description = "List of booking IDs") @RequestParam List<Long> bookingIds) {

        log.info("Bulk cancel: {} bookings", bookingIds.size());

        bookingService.bulkCancelBookings(bookingIds);
        return ResponseEntity.noContent().build();
    }
}
