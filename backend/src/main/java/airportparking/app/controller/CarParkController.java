package airportparking.app.controller;

import airportparking.app.api.CarParksApi;
import airportparking.app.dto.CarParkPage;
import airportparking.app.dto.CarParkResponse;
import airportparking.app.dto.CreateCarParkRequest;
import airportparking.app.dto.UpdateCarParkRequest;
import airportparking.app.service.CarParkService;
import airportparking.app.service.CarParkUsageService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
public class CarParkController implements CarParksApi {

    private final CarParkService carParkService;
    private final CarParkUsageService carParkUsageService;

    public CarParkController(CarParkService carParkService, CarParkUsageService carParkUsageService) {
        this.carParkService = carParkService;
        this.carParkUsageService = carParkUsageService;
    }

    @Override
    public ResponseEntity<CarParkPage> listCarParks(Integer page, Integer size) {
        return ResponseEntity.ok(carParkService.findAll(PageRequest.of(page, size)));
    }

    @Override
    public ResponseEntity<CarParkResponse> getCarPark(UUID id) {
        return ResponseEntity.ok(carParkService.findById(id));
    }

    @Override
    public ResponseEntity<CarParkResponse> createCarPark(CreateCarParkRequest request) {
        return ResponseEntity.status(201).body(carParkService.create(request));
    }

    @Override
    public ResponseEntity<CarParkResponse> updateCarPark(UUID id, UpdateCarParkRequest request) {
        return ResponseEntity.ok(carParkService.update(id, request));
    }

    @Override
    public ResponseEntity<Void> deleteCarPark(UUID id) {
        carParkService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Map<String, Integer>> getCarParkUsage(UUID id, Integer year, Integer month) {
        return ResponseEntity.ok(carParkUsageService.getMonthData(id, year, month));
    }
}
