package com.example.movieTicketBooking.repository;

import com.example.movieTicketBooking.model.Theatre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TheatreRepository extends JpaRepository<Theatre, Long> {
    List<Theatre> findByCityIgnoreCase(String city);

    List<Theatre> findByIsActiveTrue();

    List<Theatre> findByCityIgnoreCaseAndIsActiveTrue(String city);
}
