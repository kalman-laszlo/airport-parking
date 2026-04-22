package airportparking.app.database.repository;

import airportparking.app.database.entity.Product;
import airportparking.app.database.entity.UnitPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UnitPriceRepository extends JpaRepository<UnitPrice, UUID> {

    Optional<UnitPrice> findByProductAndAmount(Product product, BigDecimal amount);
}
