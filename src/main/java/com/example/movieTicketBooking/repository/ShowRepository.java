package com.example.movieTicketBooking.repository;

import com.example.movieTicketBooking.model.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShowRepository extends JpaRepository<Show, Long> {

    // Read Scenario: Browse theatres/shows in a town by date
    @Query("SELECT s FROM Show s JOIN s.theatre t JOIN s.movie m " +
            "WHERE t.city = :city AND s.movie.id = :movieId " +
            "AND s.startTime BETWEEN :startTime AND :endTime " +
            "AND s.status = 'ACTIVE'")
    List<Show> findByTheatreCityAndMovieIdAndStartTimeBetween(
            @Param("city") String city,
            @Param("movieId") Long movieId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    // Write Scenario: Lock the show record during booking
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Show s WHERE s.id = :id")
    Optional<Show> findByIdWithLock(@Param("id") Long id);

    List<Show> findByTheatreId(Long theatreId);

    List<Show> findByTheatreIdAndStartTimeBetween(Long theatreId, LocalDateTime startTime, LocalDateTime endTime);

    List<Show> findByMovieIdAndTheatreId(Long movieId, Long theatreId);

    @Query("SELECT s FROM Show s WHERE s.theatre.id = :theatreId " +
            "AND DATE(s.startTime) = DATE(:date)")
    List<Show> findShowsByTheatreAndDate(@Param("theatreId") Long theatreId, @Param("date") LocalDateTime date);

    @Query("SELECT s FROM Show s WHERE s.theatre.city = :city " +
            "AND s.movie.id = :movieId AND DATE(s.startTime) = DATE(:date)")
    List<Show> findShowsByCityMovieAndDate(@Param("city") String city, @Param("movieId") Long movieId,
            @Param("date") LocalDateTime date);
}