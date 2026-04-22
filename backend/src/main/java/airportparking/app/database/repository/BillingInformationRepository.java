package airportparking.app.database.repository;

import airportparking.app.database.entity.BillingInformation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BillingInformationRepository extends JpaRepository<BillingInformation, UUID> {
    List<BillingInformation> findByCustomer_Id(UUID customerId);
}
