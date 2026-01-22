package com.example.movieTicketBooking.controller;

import com.example.movieTicketBooking.dto.ShowDTO;
import com.example.movieTicketBooking.dto.TheatreShowsByCityDateDTO;
import com.example.movieTicketBooking.service.ShowBrowsingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * REST Controller for show browsing operations
 * Handles B2C read scenarios for customers
 */
@RestController
@RequestMapping("/api/v1/shows")
@Tag(name = "Show Browsing", description = "Customer show browsing and search endpoints")
@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
public class ShowBrowsingController {

    @Autowired
    private ShowBrowsingService showBrowsingService;

    @GetMapping("/browse")
    @Operation(summary = "Browse theatres by movie in city", description = "Get all theatres running a specific movie in a city on a given date with show timings")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved shows")
    @ApiResponse(responseCode = "400", description = "Invalid parameters")
    @ApiResponse(responseCode = "404", description = "No shows found")
    public ResponseEntity<List<TheatreShowsByCityDateDTO>> browseTheatresByMovie(
            @Parameter(description = "City name (e.g., Mumbai, Delhi)") @RequestParam String city,

            @Parameter(description = "Movie ID") @RequestParam Long movieId,

            @Parameter(description = "Date to browse shows (yyyy-MM-dd)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        log.info("Browse request: city={}, movieId={}, date={}", city, movieId, date);

        List<TheatreShowsByCityDateDTO> theatres = showBrowsingService
                .browseTheatresByMovieInCity(city, movieId, date);

        if (theatres.isEmpty()) {
            log.warn("No shows found for movie {} in city {} on date {}", movieId, city, date);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        log.info("Found {} theatres with shows", theatres.size());
        return ResponseEntity.ok(theatres);
    }

    @GetMapping("/theatre/{theatreId}/date")
    @Operation(summary = "Get shows for theatre on specific date")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved shows")
    @ApiResponse(responseCode = "404", description = "Theatre or shows not found")
    public ResponseEntity<List<ShowDTO>> getShowsByTheatreAndDate(
            @Parameter(description = "Theatre ID") @PathVariable Long theatreId,

            @Parameter(description = "Date (yyyy-MM-dd)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        log.info("Get shows for theatre {}, date {}", theatreId, date);

        List<ShowDTO> shows = showBrowsingService.getShowsByTheatreAndDate(theatreId, date);

        if (shows.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.ok(shows);
    }

    @GetMapping("/search")
    @Operation(summary = "Search shows in time range")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved shows")
    public ResponseEntity<List<ShowDTO>> getShowsByTimeRange(
            @Parameter(description = "City name") @RequestParam String city,

            @Parameter(description = "Movie ID") @RequestParam Long movieId,

            @Parameter(description = "Start date-time (yyyy-MM-ddTHH:mm:ss)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,

            @Parameter(description = "End date-time (yyyy-MM-ddTHH:mm:ss)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {

        log.info("Search shows: city={}, movieId={}, timeRange={}..{}", city, movieId, startTime, endTime);

        List<ShowDTO> shows = showBrowsingService.getShowsByCityMovieAndTimeRange(city, movieId, startTime, endTime);
        return ResponseEntity.ok(shows);
    }

    @GetMapping("/{showId}")
    @Operation(summary = "Get show details")
    @ApiResponse(responseCode = "200", description = "Show details retrieved")
    @ApiResponse(responseCode = "404", description = "Show not found")
    public ResponseEntity<ShowDTO> getShowById(
            @Parameter(description = "Show ID") @PathVariable Long showId) {

        log.info("Get show details for showId: {}", showId);

        try {
            ShowDTO show = showBrowsingService.getShowById(showId);
            return ResponseEntity.ok(show);
        } catch (IllegalArgumentException e) {
            log.error("Show not found: {}", showId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}
