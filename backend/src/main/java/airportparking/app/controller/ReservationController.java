package airportparking.app.controller;

import airportparking.app.api.ReservationsApi;
import airportparking.app.dto.CreateReservationRequest;
import airportparking.app.dto.ReservationCalendarResponse;
import airportparking.app.dto.ReservationPage;
import airportparking.app.dto.ReservationResponse;
import airportparking.app.dto.UpdateReservationRequest;
import airportparking.app.service.ReservationService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

@RestController
public class ReservationController implements ReservationsApi {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @Override
    public ResponseEntity<ReservationCalendarResponse> getReservationCalendar(Integer year, Integer month) {
        return ResponseEntity.ok(reservationService.getCalendar(year, month));
    }

    @Override
    public ResponseEntity<ReservationPage> listReservations(Integer page, Integer size, LocalDate bookedToDate, Boolean bookedToNull, Boolean unsettled, Boolean noOrder) {
        return ResponseEntity.ok(reservationService.findAll(PageRequest.of(page, size), bookedToDate, bookedToNull, unsettled, noOrder));
    }

    @Override
    public ResponseEntity<ReservationResponse> getReservation(UUID id) {
        return ResponseEntity.ok(reservationService.findById(id));
    }

    @Override
    public ResponseEntity<ReservationResponse> createReservation(CreateReservationRequest request) {
        return ResponseEntity.status(201).body(reservationService.create(request));
    }

    @Override
    public ResponseEntity<ReservationResponse> updateReservation(UUID id, UpdateReservationRequest request) {
        return ResponseEntity.ok(reservationService.update(id, request));
    }

    @Override
    public ResponseEntity<Void> deleteReservation(UUID id) {
        reservationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
