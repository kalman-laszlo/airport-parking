package airportparking.app.database.repository;

import airportparking.app.database.entity.PaymentHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentHistoryRepository extends JpaRepository<PaymentHistory, UUID> {

    Optional<PaymentHistory> findByIdAndOrder_Reservation_Id(UUID paymentId, UUID reservationId);
}
