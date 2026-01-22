package com.example.movieTicketBooking.controller;

import com.example.movieTicketBooking.dto.ShowCreateUpdateDTO;
import com.example.movieTicketBooking.dto.ShowDTO;
import com.example.movieTicketBooking.service.TheatreShowManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Set;

/**
 * REST Controller for theatre show management
 * Handles B2B operations for theatre partners
 */
@RestController
@RequestMapping("/api/v1/shows/manage")
@Tag(name = "Theatre Show Management", description = "Theatre partner show and seat management endpoints")
@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
public class TheatreShowManagementController {

    @Autowired
    private TheatreShowManagementService theatreShowManagementService;

    @PostMapping
    @Operation(summary = "Create new show")
    public ResponseEntity<ShowDTO> createShow(
            @Valid @RequestBody ShowCreateUpdateDTO showRequest) {

        log.info("Create show: theatre={}, movie={}, timing={}..{}",
                showRequest.getTheatreId(), showRequest.getMovieId(),
                showRequest.getStartTime(), showRequest.getEndTime());

        try {
            ShowDTO show = theatreShowManagementService.createShow(showRequest);
            log.info("Show created: {}", show.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(show);
        } catch (IllegalArgumentException e) {
            log.error("Invalid show data: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PutMapping("/{showId}")
    @Operation(summary = "Update show details")
    public ResponseEntity<ShowDTO> updateShow(
            @Parameter(description = "Show ID") @PathVariable Long showId,

            @Valid @RequestBody ShowCreateUpdateDTO showRequest) {

        log.info("Update show: {}", showId);

        try {
            ShowDTO show = theatreShowManagementService.updateShow(showId, showRequest);
            return ResponseEntity.ok(show);
        } catch (IllegalArgumentException e) {
            log.error("Show not found: {}", showId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @DeleteMapping("/{showId}")
    @Operation(summary = "Cancel/delete show")
    public ResponseEntity<Void> deleteShow(
            @Parameter(description = "Show ID") @PathVariable Long showId) {

        log.info("Delete show: {}", showId);

        try {
            boolean deleted = theatreShowManagementService.deleteShow(showId);
            if (deleted) {
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (IllegalStateException e) {
            log.error("Cannot delete show with active bookings: {}", showId);
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @PostMapping("/{showId}/seats/allocate")
    @Operation(summary = "Allocate seat inventory for show")
    public ResponseEntity<Void> allocateSeatInventory(
            @Parameter(description = "Show ID") @PathVariable Long showId,

            @Parameter(description = "Seat numbers to allocate") @RequestBody Set<String> seatNumbers) {

        log.info("Allocate {} seats to show {}", seatNumbers.size(), showId);

        try {
            theatreShowManagementService.allocateSeatInventory(showId, seatNumbers);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            log.error("Allocation failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PutMapping("/{showId}/seats")
    @Operation(summary = "Update seat inventory")
    public ResponseEntity<Void> updateSeatInventory(
            @Parameter(description = "Show ID") @PathVariable Long showId,

            @Parameter(description = "Seat numbers to update") @RequestBody Set<String> seatNumbers) {

        log.info("Update {} seats for show {}", seatNumbers.size(), showId);

        try {
            theatreShowManagementService.updateSeatInventory(showId, seatNumbers);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            log.error("Update failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping("/{showId}/seats/available")
    @Operation(summary = "Get available seats for show")
    public ResponseEntity<Set<String>> getAvailableSeats(
            @Parameter(description = "Show ID") @PathVariable Long showId) {

        log.info("Get available seats for show: {}", showId);

        try {
            Set<String> seats = theatreShowManagementService.getAvailableSeats(showId);
            return ResponseEntity.ok(seats);
        } catch (IllegalArgumentException e) {
            log.error("Show not found: {}", showId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}
