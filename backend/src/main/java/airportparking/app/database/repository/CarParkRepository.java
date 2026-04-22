package airportparking.app.database.repository;

import airportparking.app.database.entity.CarPark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CarParkRepository extends JpaRepository<CarPark, UUID> {
    Optional<CarPark> findByName(String name);
}
