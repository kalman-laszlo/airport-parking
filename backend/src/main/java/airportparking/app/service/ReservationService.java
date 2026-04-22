package airportparking.app.service;

import airportparking.app.database.entity.CarPark;
import airportparking.app.database.entity.Customer;
import airportparking.app.database.entity.Reservation;
import airportparking.app.database.repository.CarParkRepository;
import airportparking.app.database.repository.CustomerRepository;
import airportparking.app.database.repository.ReservationRepository;
import airportparking.app.dto.CreateReservationRequest;
import airportparking.app.dto.ReservationCalendarResponse;
import airportparking.app.dto.ReservationPage;
import airportparking.app.dto.ReservationResponse;
import airportparking.app.dto.UpdateReservationRequest;
import airportparking.app.exception.CarParkNotFoundException;
import airportparking.app.exception.CustomerNotFoundException;
import airportparking.app.exception.ReservationNotFoundException;
import airportparking.app.mapper.ReservationMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final CarParkRepository carParkRepository;
    private final ReservationMapper reservationMapper;
    private final CarParkUsageService carParkUsageService;

    public ReservationService(
            ReservationRepository reservationRepository,
            CustomerRepository customerRepository,
            CarParkRepository carParkRepository,
            ReservationMapper reservationMapper,
            CarParkUsageService carParkUsageService) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.carParkRepository = carParkRepository;
        this.reservationMapper = reservationMapper;
        this.carParkUsageService = carParkUsageService;
    }

    public ReservationPage findAll(Pageable pageable, LocalDate bookedToDate, Boolean bookedToNull, Boolean unsettled, Boolean noOrder) {
        Page<Reservation> page;
        if (Boolean.TRUE.equals(unsettled)) {
            page = reservationRepository.findUnsettled(pageable);
        } else if (Boolean.TRUE.equals(bookedToNull)) {
            page = reservationRepository.findByBookedToIsNull(pageable);
        } else if (Boolean.TRUE.equals(noOrder)) {
            page = reservationRepository.findWithoutOrder(pageable);
        } else if (bookedToDate != null) {
            OffsetDateTime start = OffsetDateTime.of(bookedToDate, LocalTime.MIDNIGHT, ZoneOffset.UTC);
            OffsetDateTime end = start.plusDays(1);
            page = reservationRepository.findByOverlappingDate(start, end, pageable);
        } else {
            page = reservationRepository.findAll(pageable);
        }
        List<ReservationResponse> content = page.getContent().stream()
                .map(reservationMapper::toResponse)
                .toList();
        return new ReservationPage()
                .content(content)
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .number(page.getNumber())
                .size(page.getSize());
    }

    public ReservationCalendarResponse getCalendar(int year, int month) {
        OffsetDateTime start = OffsetDateTime.of(year, month, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime end = start.plusMonths(1);
        return new ReservationCalendarResponse()
                .dailyCounts(carParkUsageService.getAllCarParksMonthData(year, month))
                .totalReservations((int) reservationRepository.countOverlappingMonth(start, end));
    }

    public ReservationResponse findById(UUID id) {
        return reservationRepository.findById(id)
                .map(reservationMapper::toResponse)
                .orElseThrow(() -> new ReservationNotFoundException(id));
    }

    @Transactional
    public ReservationResponse create(CreateReservationRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new CustomerNotFoundException(request.getCustomerId()));
        CarPark carPark = carParkRepository.findById(request.getCarParkId())
                .orElseThrow(() -> new CarParkNotFoundException(request.getCarParkId()));

        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setCarPark(carPark);
        reservation.setBookedFrom(request.getBookedFrom());
        reservation.setBookedTo(request.getBookedTo());
        reservation.setReservationNumber(request.getReservationNumber());
        reservation.setVehicleRegistrationPlate(request.getVehicleRegistrationPlate());
        reservation.setVehicleManufacturer(request.getVehicleManufacturer());
        reservation.setVehicleModel(request.getVehicleModel());
        reservation.setFlightIataIcao(request.getFlightIataIcao());
        reservation.setFlightDetails(request.getFlightDetails());
        if (request.getNoOfPersons() != null) {
            reservation.setNoOfPersons(BigDecimal.valueOf(request.getNoOfPersons()));
        }
        reservation.setKeyHangerNumber(request.getKeyHangerNumber());
        reservation.setRemark(request.getRemark());

        reservationRepository.save(reservation);

        if (request.getBookedTo() != null) {
            carParkUsageService.addOccupancy(carPark,
                    toDate(request.getBookedFrom()), toDate(request.getBookedTo()));
        }

        return reservationMapper.toResponse(reservation);
    }

    @Transactional
    public ReservationResponse update(UUID id, UpdateReservationRequest request) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException(id));

        OffsetDateTime oldFrom = reservation.getBookedFrom();
        OffsetDateTime oldTo   = reservation.getBookedTo();

        if (request.getBookedFrom() != null) reservation.setBookedFrom(request.getBookedFrom());
        reservation.setBookedTo(request.getBookedTo()); // null explicitly clears bookedTo
        if (request.getVehicleRegistrationPlate() != null) reservation.setVehicleRegistrationPlate(request.getVehicleRegistrationPlate());
        if (request.getVehicleManufacturer() != null) reservation.setVehicleManufacturer(request.getVehicleManufacturer());
        if (request.getVehicleModel() != null) reservation.setVehicleModel(request.getVehicleModel());
        if (request.getFlightIataIcao() != null) reservation.setFlightIataIcao(request.getFlightIataIcao());
        if (request.getFlightDetails() != null) reservation.setFlightDetails(request.getFlightDetails());
        if (request.getNoOfPersons() != null) reservation.setNoOfPersons(BigDecimal.valueOf(request.getNoOfPersons()));
        if (request.getKeyHangerNumber() != null) reservation.setKeyHangerNumber(request.getKeyHangerNumber());
        if (request.getRemark() != null) reservation.setRemark(request.getRemark());

        OffsetDateTime newFrom = reservation.getBookedFrom();
        OffsetDateTime newTo   = reservation.getBookedTo();

        if (!Objects.equals(oldFrom, newFrom) || !Objects.equals(oldTo, newTo)) {
            CarPark carPark = reservation.getCarPark();
            if (oldTo != null) {
                carParkUsageService.removeOccupancy(carPark, toDate(oldFrom), toDate(oldTo));
            }
            if (newTo != null) {
                carParkUsageService.addOccupancy(carPark, toDate(newFrom), toDate(newTo));
            }
        }

        return reservationMapper.toResponse(reservation);
    }

    @Transactional
    public void delete(UUID id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException(id));

        if (reservation.getBookedTo() != null) {
            carParkUsageService.removeOccupancy(reservation.getCarPark(),
                    toDate(reservation.getBookedFrom()), toDate(reservation.getBookedTo()));
        }

        reservationRepository.delete(reservation);
    }

    private LocalDate toDate(OffsetDateTime dt) {
        return dt.withOffsetSameInstant(ZoneOffset.UTC).toLocalDate();
    }
}
