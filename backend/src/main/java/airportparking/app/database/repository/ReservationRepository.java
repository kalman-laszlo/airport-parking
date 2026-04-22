package airportparking.app.database.repository;

import airportparking.app.database.entity.Reservation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, UUID> {

    @EntityGraph(attributePaths = {"customer", "carPark"})
    Page<Reservation> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "carPark"})
    Optional<Reservation> findById(UUID id);

    @EntityGraph(attributePaths = {"customer", "carPark"})
    @Query(value = "SELECT r FROM Reservation r WHERE r.bookedFrom < :end AND r.bookedTo >= :start",
           countQuery = "SELECT COUNT(r) FROM Reservation r WHERE r.bookedFrom < :end AND r.bookedTo >= :start")
    Page<Reservation> findByOverlappingDate(@Param("start") OffsetDateTime start, @Param("end") OffsetDateTime end, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "carPark"})
    @Query(value = "SELECT r FROM Reservation r WHERE r.bookedTo IS NULL",
           countQuery = "SELECT COUNT(r) FROM Reservation r WHERE r.bookedTo IS NULL")
    Page<Reservation> findByBookedToIsNull(Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "carPark"})
    @Query(
        value = "SELECT r FROM Reservation r WHERE NOT EXISTS (" +
                "  SELECT o FROM Order o WHERE o.reservation = r" +
                ")",
        countQuery = "SELECT COUNT(r) FROM Reservation r WHERE NOT EXISTS (" +
                     "  SELECT o FROM Order o WHERE o.reservation = r" +
                     ")"
    )
    Page<Reservation> findWithoutOrder(Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "carPark"})
    @Query(
        value = "SELECT r FROM Reservation r WHERE EXISTS (" +
                "  SELECT o FROM Order o WHERE o.reservation = r " +
                "  AND o.totalPrice > COALESCE(" +
                "    (SELECT SUM(ph.amount) FROM PaymentHistory ph WHERE ph.order = o), 0" +
                "  )" +
                ")",
        countQuery = "SELECT COUNT(r) FROM Reservation r WHERE EXISTS (" +
                     "  SELECT o FROM Order o WHERE o.reservation = r " +
                     "  AND o.totalPrice > COALESCE(" +
                     "    (SELECT SUM(ph.amount) FROM PaymentHistory ph WHERE ph.order = o), 0" +
                     "  )" +
                     ")"
    )
    Page<Reservation> findUnsettled(Pageable pageable);

    @Query("SELECT r FROM Reservation r WHERE r.bookedFrom < :end AND (r.bookedTo IS NULL OR r.bookedTo >= :start)")
    List<Reservation> findOverlappingMonth(@Param("start") OffsetDateTime start, @Param("end") OffsetDateTime end);

    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.bookedFrom < :end AND r.bookedTo IS NOT NULL AND r.bookedTo >= :start")
    long countOverlappingMonth(@Param("start") OffsetDateTime start, @Param("end") OffsetDateTime end);

    Optional<Reservation> findByReservationNumber(String reservationNumber);
}
