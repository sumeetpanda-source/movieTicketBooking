package com.example.movieTicketBooking.service.impl;

import com.example.movieTicketBooking.dto.ShowCreateUpdateDTO;
import com.example.movieTicketBooking.dto.ShowDTO;
import com.example.movieTicketBooking.model.Movie;
import com.example.movieTicketBooking.model.Show;
import com.example.movieTicketBooking.model.Theatre;
import com.example.movieTicketBooking.model.enums.ShowStatus;
import com.example.movieTicketBooking.repository.MovieRepository;
import com.example.movieTicketBooking.repository.ShowRepository;
import com.example.movieTicketBooking.repository.TheatreRepository;
import com.example.movieTicketBooking.service.TheatreShowManagementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Service
@Slf4j
@Transactional
public class TheatreShowManagementServiceImpl implements TheatreShowManagementService {

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private TheatreRepository theatreRepository;

    @Autowired
    private MovieRepository movieRepository;

    @Override
    public ShowDTO createShow(ShowCreateUpdateDTO showCreateUpdateDTO) {
        log.info("Creating new show for theatre {} and movie {}",
                showCreateUpdateDTO.getTheatreId(), showCreateUpdateDTO.getMovieId());

        // Validate theatre and movie exist
        Theatre theatre = theatreRepository.findById(showCreateUpdateDTO.getTheatreId())
                .orElseThrow(
                        () -> new IllegalArgumentException("Theatre not found: " + showCreateUpdateDTO.getTheatreId()));

        Movie movie = movieRepository.findById(showCreateUpdateDTO.getMovieId())
                .orElseThrow(
                        () -> new IllegalArgumentException("Movie not found: " + showCreateUpdateDTO.getMovieId()));

        // Validate show times
        if (showCreateUpdateDTO.getStartTime().isAfter(showCreateUpdateDTO.getEndTime())) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        // Create show entity
        Show show = new Show();
        show.setMovie(movie);
        show.setTheatre(theatre);
        show.setStartTime(showCreateUpdateDTO.getStartTime());
        show.setEndTime(showCreateUpdateDTO.getEndTime());
        show.setPrice(showCreateUpdateDTO.getPrice());
        show.setTotalSeats(showCreateUpdateDTO.getTotalSeats());
        show.setAvailableSeats(showCreateUpdateDTO.getTotalSeats()); // Initially all seats available
        show.setStatus(ShowStatus.ACTIVE);
        show.setSeatInventory(new HashSet<>()); // Seats will be allocated separately

        Show savedShow = showRepository.save(show);
        log.info("Show created successfully with ID: {}", savedShow.getId());

        return convertToShowDTO(savedShow);
    }

    @Override
    public ShowDTO updateShow(Long showId, ShowCreateUpdateDTO showCreateUpdateDTO) {
        log.info("Updating show with ID: {}", showId);

        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new IllegalArgumentException("Show not found: " + showId));

        // Check if show has active bookings - if yes, restrict certain updates
        if (show.getAvailableSeats() < show.getTotalSeats()) {
            log.warn("Show has bookings. Restricting certain updates for show {}", showId);
            // You can add restrictions here if needed
        }

        // Validate times
        if (showCreateUpdateDTO.getStartTime().isAfter(showCreateUpdateDTO.getEndTime())) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        // Update show details
        show.setPrice(showCreateUpdateDTO.getPrice());
        show.setStartTime(showCreateUpdateDTO.getStartTime());
        show.setEndTime(showCreateUpdateDTO.getEndTime());

        // If total seats increased, add new available seats
        if (showCreateUpdateDTO.getTotalSeats() > show.getTotalSeats()) {
            int additionalSeats = showCreateUpdateDTO.getTotalSeats() - show.getTotalSeats();
            show.setAvailableSeats(show.getAvailableSeats() + additionalSeats);
            show.setTotalSeats(showCreateUpdateDTO.getTotalSeats());
        }

        Show updatedShow = showRepository.save(show);
        log.info("Show updated successfully");

        return convertToShowDTO(updatedShow);
    }

    @Override
    public boolean deleteShow(Long showId) {
        log.info("Deleting show with ID: {}", showId);

        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new IllegalArgumentException("Show not found: " + showId));

        // Check for active bookings
        if (show.getAvailableSeats() < show.getTotalSeats()) {
            log.error("Cannot delete show with active bookings. Show ID: {}", showId);
            throw new IllegalStateException("Cannot delete show with existing bookings");
        }

        show.setStatus(ShowStatus.CANCELLED);
        showRepository.save(show);

        log.info("Show cancelled/deleted successfully");
        return true;
    }

    @Override
    public boolean allocateSeatInventory(Long showId, Set<String> seatNumbers) {
        log.info("Allocating {} seats to show {}", seatNumbers.size(), showId);

        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new IllegalArgumentException("Show not found: " + showId));

        // Validate seat count doesn't exceed total seats
        if (seatNumbers.size() > show.getTotalSeats()) {
            throw new IllegalArgumentException("Allocated seats exceed total theatre capacity");
        }

        // Add seats to inventory
        show.getSeatInventory().addAll(seatNumbers);
        show.setAvailableSeats(seatNumbers.size());

        showRepository.save(show);
        log.info("Seat inventory allocated successfully for show {}", showId);

        return true;
    }

    @Override
    public boolean updateSeatInventory(Long showId, Set<String> seatNumbers) {
        log.info("Updating seat inventory for show {} with {} seats", showId, seatNumbers.size());

        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new IllegalArgumentException("Show not found: " + showId));

        // Check if adding these seats would exceed total capacity
        Set<String> newInventory = new HashSet<>(show.getSeatInventory());
        newInventory.addAll(seatNumbers);

        if (newInventory.size() > show.getTotalSeats()) {
            throw new IllegalArgumentException("Adding these seats would exceed total capacity");
        }

        // Update inventory
        show.getSeatInventory().addAll(seatNumbers);
        show.setAvailableSeats(show.getSeatInventory().size());

        showRepository.save(show);
        log.info("Seat inventory updated successfully for show {}", showId);

        return true;
    }

    @Override
    public Set<String> getAvailableSeats(Long showId) {
        log.info("Fetching available seats for show {}", showId);

        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new IllegalArgumentException("Show not found: " + showId));

        return new HashSet<>(show.getSeatInventory());
    }

    /**
     * Convert Show entity to ShowDTO
     */
    private ShowDTO convertToShowDTO(Show show) {
        return ShowDTO.builder()
                .id(show.getId())
                .movieId(show.getMovie().getId())
                .movieTitle(show.getMovie().getTitle())
                .theatreId(show.getTheatre().getId())
                .theatreName(show.getTheatre().getName())
                .theatreCity(show.getTheatre().getCity())
                .startTime(show.getStartTime())
                .endTime(show.getEndTime())
                .price(show.getPrice())
                .totalSeats(show.getTotalSeats())
                .availableSeats(show.getAvailableSeats())
                .seatInventory(show.getSeatInventory())
                .status(show.getStatus().toString())
                .build();
    }
}
