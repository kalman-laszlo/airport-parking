package airportparking.app.database.repository;

import airportparking.app.database.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {

    Optional<Product> findByName(String name);

    @EntityGraph(attributePaths = {"unitPrices"})
    Page<Product> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"unitPrices"})
    Optional<Product> findById(UUID id);
}
