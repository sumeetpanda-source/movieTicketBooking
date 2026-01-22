package com.example.movieTicketBooking.model;

import com.example.movieTicketBooking.model.enums.ShowStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "shows", indexes = {
        @Index(name = "idx_theatre_date", columnList = "theatre_id,start_time"),
        @Index(name = "idx_movie_theatre_date", columnList = "movie_id,theatre_id,start_time")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Show {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "movie_id")
    private Movie movie;

    @ManyToOne(optional = false)
    @JoinColumn(name = "theatre_id")
    private Theatre theatre;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(name = "price", nullable = false)
    private Double price;

    @Column(name = "total_seats", nullable = false)
    private Integer totalSeats;

    @Column(name = "available_seats", nullable = false)
    private Integer availableSeats;

    @ElementCollection
    @CollectionTable(name = "show_seat_inventory", joinColumns = @JoinColumn(name = "show_id"))
    @Column(name = "seat_number")
    private Set<String> seatInventory = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ShowStatus status = ShowStatus.ACTIVE;

    @Version
    private Long version; // Optimistic locking for concurrent updates

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        status = ShowStatus.ACTIVE;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
