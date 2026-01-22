package com.example.movieTicketBooking.model;

import com.example.movieTicketBooking.model.enums.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "bookings", indexes = {
        @Index(name = "idx_customer_date", columnList = "customer_id,booking_date"),
        @Index(name = "idx_show_id", columnList = "show_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(optional = false)
    @JoinColumn(name = "show_id")
    private Show show;

    @ElementCollection
    @CollectionTable(name = "booking_seats", joinColumns = @JoinColumn(name = "booking_id"))
    @Column(name = "seat_number")
    private Set<String> bookedSeats = new HashSet<>();

    @Column(name = "total_price", nullable = false)
    private Double totalPrice;

    @Column(name = "discount_applied", nullable = false)
    private Double discountApplied = 0.0;

    @Column(name = "final_price", nullable = false)
    private Double finalPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private BookingStatus status = BookingStatus.CONFIRMED;

    @Column(name = "booking_date", nullable = false, updatable = false)
    private LocalDateTime bookingDate;

    @Column(name = "confirmation_number", unique = true)
    private String confirmationNumber;

    @Column(columnDefinition = "TEXT")
    private String discountRemarks; // e.g., "Third ticket 50% discount", "Afternoon show 20% discount"

    @Column(name = "is_bulk_booking")
    private Boolean isBulkBooking = false;

    @Column(name = "bulk_booking_id")
    private Long bulkBookingId; // Reference to parent bulk booking if part of bulk booking

    @Version
    private Long version;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        bookingDate = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
