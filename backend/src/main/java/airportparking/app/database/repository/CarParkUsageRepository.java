package airportparking.app.database.repository;

import airportparking.app.database.entity.CarPark;
import airportparking.app.database.entity.CarParkUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CarParkUsageRepository extends JpaRepository<CarParkUsage, UUID> {

    Optional<CarParkUsage> findByCarParkAndActualDate(CarPark carPark, LocalDate actualDate);

    List<CarParkUsage> findByCarPark_IdAndActualDateBetween(UUID carParkId, LocalDate start, LocalDate end);

    @Query("SELECT c.actualDate, SUM(c.noOfCars) FROM CarParkUsage c WHERE c.actualDate >= :start AND c.actualDate <= :end GROUP BY c.actualDate ORDER BY c.actualDate")
    List<Object[]> sumAllByDateBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);
}
