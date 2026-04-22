package airportparking.app.service;

import airportparking.app.database.entity.CarPark;
import airportparking.app.database.entity.CarParkUsage;
import airportparking.app.database.repository.CarParkUsageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class CarParkUsageService {

    private final CarParkUsageRepository carParkUsageRepository;

    public CarParkUsageService(CarParkUsageRepository carParkUsageRepository) {
        this.carParkUsageRepository = carParkUsageRepository;
    }

    @Transactional
    public void addOccupancy(CarPark carPark, LocalDate from, LocalDate to) {
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            final LocalDate date = d;
            carParkUsageRepository.findByCarParkAndActualDate(carPark, date)
                    .ifPresentOrElse(
                            u -> u.setNoOfCars(u.getNoOfCars().add(BigDecimal.ONE)),
                            () -> {
                                CarParkUsage u = new CarParkUsage();
                                u.setCarPark(carPark);
                                u.setActualDate(date);
                                u.setNoOfCars(BigDecimal.ONE);
                                carParkUsageRepository.save(u);
                            }
                    );
        }
    }

    @Transactional
    public void removeOccupancy(CarPark carPark, LocalDate from, LocalDate to) {
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            carParkUsageRepository.findByCarParkAndActualDate(carPark, d)
                    .ifPresent(u -> {
                        BigDecimal newValue = u.getNoOfCars().subtract(BigDecimal.ONE);
                        u.setNoOfCars(newValue.compareTo(BigDecimal.ZERO) >= 0 ? newValue : BigDecimal.ZERO);
                    });
        }
    }

    public Map<String, Integer> getMonthData(UUID carParkId, int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        Map<String, Integer> result = new LinkedHashMap<>();
        carParkUsageRepository.findByCarPark_IdAndActualDateBetween(carParkId, start, end)
                .forEach(u -> result.put(u.getActualDate().toString(), u.getNoOfCars().intValue()));
        return result;
    }

    public Map<String, Integer> getAllCarParksMonthData(int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        Map<String, Integer> result = new LinkedHashMap<>();
        carParkUsageRepository.sumAllByDateBetween(start, end)
                .forEach(row -> result.put(((LocalDate) row[0]).toString(), ((Number) row[1]).intValue()));
        return result;
    }
}
