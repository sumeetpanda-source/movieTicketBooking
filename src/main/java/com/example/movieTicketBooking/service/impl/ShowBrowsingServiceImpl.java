package com.example.movieTicketBooking.service.impl;

import com.example.movieTicketBooking.dto.ShowDTO;
import com.example.movieTicketBooking.dto.TheatreShowsByCityDateDTO;
import com.example.movieTicketBooking.model.Show;
import com.example.movieTicketBooking.model.Theatre;
import com.example.movieTicketBooking.repository.ShowRepository;
import com.example.movieTicketBooking.repository.TheatreRepository;
import com.example.movieTicketBooking.service.ShowBrowsingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional(readOnly = true)
public class ShowBrowsingServiceImpl implements ShowBrowsingService {

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private TheatreRepository theatreRepository;

    @Override
    public List<TheatreShowsByCityDateDTO> browseTheatresByMovieInCity(String city, Long movieId, LocalDate date) {
        log.info("Browsing theatres for movie {} in city {} on date {}", movieId, city, date);

        // Convert LocalDate to LocalDateTime range (start and end of day)
        LocalDateTime startDateTime = date.atStartOfDay();
        LocalDateTime endDateTime = date.atTime(LocalTime.MAX);

        // Fetch shows from repository
        List<Show> shows = showRepository.findShowsByCityMovieAndDate(city, movieId, startDateTime);

        if (shows.isEmpty()) {
            log.warn("No shows found for movie {} in city {} on date {}", movieId, city, date);
            return new ArrayList<>();
        }

        // Group shows by theatre
        Map<Long, List<Show>> showsByTheatre = shows.stream()
                .collect(Collectors.groupingBy(show -> show.getTheatre().getId()));

        // Build result DTOs
        List<TheatreShowsByCityDateDTO> result = showsByTheatre.entrySet().stream()
                .map(entry -> {
                    Long theatreId = entry.getKey();
                    List<Show> theatreShows = entry.getValue();
                    Theatre theatre = theatreShows.get(0).getTheatre();

                    return TheatreShowsByCityDateDTO.builder()
                            .theatreId(theatreId)
                            .theatreName(theatre.getName())
                            .city(theatre.getCity())
                            .address(theatre.getAddress())
                            .date(date)
                            .shows(theatreShows.stream()
                                    .map(this::convertToShowDTO)
                                    .collect(Collectors.toList()))
                            .build();
                })
                .collect(Collectors.toList());

        log.info("Found {} theatres with shows for movie {} in city {}", result.size(), movieId, city);
        return result;
    }

    @Override
    public List<ShowDTO> getShowsByTheatreAndDate(Long theatreId, LocalDate date) {
        log.info("Fetching shows for theatre {} on date {}", theatreId, date);

        LocalDateTime startDateTime = date.atStartOfDay();
        LocalDateTime endDateTime = date.atTime(LocalTime.MAX);

        List<Show> shows = showRepository.findByTheatreIdAndStartTimeBetween(theatreId, startDateTime, endDateTime);

        log.info("Found {} shows for theatre {} on date {}", shows.size(), theatreId, date);
        return shows.stream()
                .map(this::convertToShowDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ShowDTO> getShowsByCityMovieAndTimeRange(String city, Long movieId, LocalDateTime startDateTime,
            LocalDateTime endDateTime) {
        log.info("Fetching shows for movie {} in city {} between {} and {}", movieId, city, startDateTime, endDateTime);

        List<Show> shows = showRepository.findByTheatreCityAndMovieIdAndStartTimeBetween(city, movieId, startDateTime,
                endDateTime);

        log.info("Found {} shows for movie {} in city {} in time range", shows.size(), movieId, city);
        return shows.stream()
                .map(this::convertToShowDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ShowDTO getShowById(Long showId) {
        log.info("Fetching show details for show ID: {}", showId);

        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new IllegalArgumentException("Show not found with ID: " + showId));

        return convertToShowDTO(show);
    }

    /**
     * Helper method to convert Show entity to ShowDTO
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
