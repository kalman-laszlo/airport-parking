package airportparking.app.database.repository;

import airportparking.app.database.entity.Order;
import airportparking.app.database.entity.Reservation;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    @EntityGraph(attributePaths = {"details.unitPrice.product", "payments"})
    Optional<Order> findByReservation(Reservation reservation);

    @EntityGraph(attributePaths = {"details.unitPrice.product", "payments"})
    Optional<Order> findByReservation_Id(UUID reservationId);
}
