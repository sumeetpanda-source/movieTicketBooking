package com.example.movieTicketBooking.service.impl;

import com.example.movieTicketBooking.dto.BookingRequestDTO;
import com.example.movieTicketBooking.dto.BookingResponseDTO;
import com.example.movieTicketBooking.dto.BulkBookingRequestDTO;
import com.example.movieTicketBooking.model.Booking;
import com.example.movieTicketBooking.model.Customer;
import com.example.movieTicketBooking.model.Show;
import com.example.movieTicketBooking.model.enums.BookingStatus;
import com.example.movieTicketBooking.repository.BookingRepository;
import com.example.movieTicketBooking.repository.CustomerRepository;
import com.example.movieTicketBooking.repository.ShowRepository;
import com.example.movieTicketBooking.service.BookingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class BookingServiceImpl implements BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private CustomerRepository customerRepository;

    private static final double THIRD_TICKET_DISCOUNT_RATE = 0.50; // 50% discount
    private static final double AFTERNOON_SHOW_DISCOUNT_RATE = 0.20; // 20% discount

    // Cities and theatres eligible for third ticket discount
    private static final Set<String> DISCOUNT_CITIES = Set.of("Mumbai", "Delhi", "Bangalore", "Hyderabad");

    @Override
    public BookingResponseDTO bookTickets(BookingRequestDTO bookingRequest) {
        log.info("Processing booking for customer {} on show {} with {} seats",
                bookingRequest.getCustomerId(), bookingRequest.getShowId(), bookingRequest.getSeatNumbers().size());

        // Validate and fetch customer
        Customer customer = customerRepository.findById(bookingRequest.getCustomerId())
                .orElseThrow(
                        () -> new IllegalArgumentException("Customer not found: " + bookingRequest.getCustomerId()));

        // Fetch and lock show for pessimistic locking
        Show show = showRepository.findByIdWithLock(bookingRequest.getShowId())
                .orElseThrow(() -> new IllegalArgumentException("Show not found: " + bookingRequest.getShowId()));

        // Validate seat availability
        Set<String> requestedSeats = bookingRequest.getSeatNumbers();
        if (!show.getSeatInventory().containsAll(requestedSeats)) {
            throw new IllegalArgumentException("Some requested seats are not available");
        }

        if (requestedSeats.size() > show.getAvailableSeats()) {
            throw new IllegalArgumentException("Not enough seats available. Available: " + show.getAvailableSeats());
        }

        // Calculate pricing with discounts
        double basePrice = show.getPrice() * requestedSeats.size();
        DiscountResult discountResult = calculateDiscounts(show, requestedSeats.size(), customer);
        double finalPrice = basePrice - discountResult.discountAmount;

        // Create booking
        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setShow(show);
        booking.setBookedSeats(new HashSet<>(requestedSeats));
        booking.setTotalPrice(basePrice);
        booking.setDiscountApplied(discountResult.discountAmount);
        booking.setFinalPrice(finalPrice);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setConfirmationNumber(generateConfirmationNumber());
        booking.setDiscountRemarks(discountResult.remarks);
        booking.setIsBulkBooking(false);

        // Save booking
        Booking savedBooking = bookingRepository.save(booking);

        // Update show seat inventory
        show.getSeatInventory().removeAll(requestedSeats);
        show.setAvailableSeats(show.getAvailableSeats() - requestedSeats.size());
        showRepository.save(show);

        log.info("Booking created successfully with confirmation number: {}", savedBooking.getConfirmationNumber());

        return convertToBookingResponseDTO(savedBooking);
    }

    @Override
    public boolean cancelBooking(Long bookingId) {
        log.info("Cancelling booking ID: {}", bookingId);

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            log.warn("Booking {} is already cancelled", bookingId);
            return false;
        }

        // Update booking status
        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        // Return seats to show inventory
        Show show = booking.getShow();
        show.getSeatInventory().addAll(booking.getBookedSeats());
        show.setAvailableSeats(show.getAvailableSeats() + booking.getBookedSeats().size());
        showRepository.save(show);

        log.info("Booking {} cancelled successfully", bookingId);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponseDTO getBookingByConfirmationNumber(String confirmationNumber) {
        log.info("Fetching booking with confirmation number: {}", confirmationNumber);

        Booking booking = bookingRepository.findByConfirmationNumber(confirmationNumber)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + confirmationNumber));

        return convertToBookingResponseDTO(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponseDTO> getCustomerBookings(Long customerId) {
        log.info("Fetching all bookings for customer: {}", customerId);

        List<Booking> bookings = bookingRepository.findByCustomerId(customerId);
        return bookings.stream()
                .map(this::convertToBookingResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingResponseDTO> bulkBookTickets(BulkBookingRequestDTO bulkBookingRequest) {
        log.info("Processing bulk booking for customer {} with {} shows",
                bulkBookingRequest.getCustomerId(), bulkBookingRequest.getShowIds().size());

        List<BookingResponseDTO> bookingResponses = new ArrayList<>();
        Long bulkBookingId = System.nanoTime(); // Use current time as bulk booking reference

        try {
            for (int i = 0; i < bulkBookingRequest.getShowIds().size(); i++) {
                Long showId = bulkBookingRequest.getShowIds().get(i);
                Set<String> seats = bulkBookingRequest.getSeatNumbersList().get(i);

                BookingRequestDTO individualBooking = BookingRequestDTO.builder()
                        .customerId(bulkBookingRequest.getCustomerId())
                        .showId(showId)
                        .seatNumbers(seats)
                        .build();

                try {
                    BookingResponseDTO response = bookTickets(individualBooking);

                    // Mark as bulk booking
                    Booking booking = bookingRepository.findByConfirmationNumber(response.getConfirmationNumber())
                            .orElseThrow();
                    booking.setIsBulkBooking(true);
                    booking.setBulkBookingId(bulkBookingId);
                    bookingRepository.save(booking);

                    bookingResponses.add(response);
                } catch (Exception e) {
                    log.error("Error booking show {} in bulk booking", showId, e);
                    // Continue with other shows in bulk booking
                }
            }

            log.info("Bulk booking completed. Total bookings: {}", bookingResponses.size());
        } catch (Exception e) {
            log.error("Error processing bulk booking", e);
            throw new RuntimeException("Error processing bulk booking", e);
        }

        return bookingResponses;
    }

    @Override
    public boolean bulkCancelBookings(List<Long> bookingIds) {
        log.info("Cancelling {} bookings in bulk", bookingIds.size());

        boolean allSuccessful = true;
        for (Long bookingId : bookingIds) {
            try {
                cancelBooking(bookingId);
            } catch (Exception e) {
                log.error("Error cancelling booking {}", bookingId, e);
                allSuccessful = false;
            }
        }

        log.info("Bulk cancellation completed. Success status: {}", allSuccessful);
        return allSuccessful;
    }

    /**
     * Calculate applicable discounts based on show time and location
     */
    private DiscountResult calculateDiscounts(Show show, int seatCount, Customer customer) {
        double discountAmount = 0;
        StringBuilder discountRemarks = new StringBuilder();

        // Check for third ticket 50% discount
        if (seatCount >= 3 && DISCOUNT_CITIES.contains(show.getTheatre().getCity())) {
            double thirdTicketDiscount = show.getPrice() * THIRD_TICKET_DISCOUNT_RATE;
            discountAmount += thirdTicketDiscount;
            discountRemarks.append("50% discount on 3rd ticket applied. ");
        }

        // Check for afternoon show 20% discount (12:00 PM to 4:59 PM)
        LocalTime showStartTime = show.getStartTime().toLocalTime();
        if (isAfternoonShow(showStartTime)) {
            double afternoonDiscount = (show.getPrice() * seatCount) * AFTERNOON_SHOW_DISCOUNT_RATE;
            discountAmount += afternoonDiscount;
            discountRemarks.append("20% discount for afternoon show applied. ");
        }

        return new DiscountResult(discountAmount, discountRemarks.toString().trim());
    }

    /**
     * Check if show time is in afternoon (12:00 PM to 4:59 PM)
     */
    private boolean isAfternoonShow(LocalTime showTime) {
        LocalTime afternoonStart = LocalTime.of(12, 0);
        LocalTime afternoonEnd = LocalTime.of(17, 0); // 5:00 PM
        return !showTime.isBefore(afternoonStart) && showTime.isBefore(afternoonEnd);
    }

    /**
     * Generate unique confirmation number
     */
    private String generateConfirmationNumber() {
        return "BK" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Convert Booking entity to BookingResponseDTO
     */
    private BookingResponseDTO convertToBookingResponseDTO(Booking booking) {
        return BookingResponseDTO.builder()
                .bookingId(booking.getId())
                .confirmationNumber(booking.getConfirmationNumber())
                .customerId(booking.getCustomer().getId())
                .showId(booking.getShow().getId())
                .bookedSeats(booking.getBookedSeats())
                .totalPrice(booking.getTotalPrice())
                .discountApplied(booking.getDiscountApplied())
                .finalPrice(booking.getFinalPrice())
                .status(booking.getStatus().toString())
                .bookingDate(booking.getBookingDate())
                .discountRemarks(booking.getDiscountRemarks())
                .build();
    }

    /**
     * Inner class to hold discount calculation result
     */
    private static class DiscountResult {
        double discountAmount;
        String remarks;

        DiscountResult(double discountAmount, String remarks) {
            this.discountAmount = discountAmount;
            this.remarks = remarks;
        }
    }
}
