package airportparking.app.service;

import airportparking.app.database.entity.CarPark;
import airportparking.app.database.repository.CarParkRepository;
import airportparking.app.dto.CarParkPage;
import airportparking.app.dto.CarParkResponse;
import airportparking.app.dto.CreateCarParkRequest;
import airportparking.app.dto.UpdateCarParkRequest;
import airportparking.app.exception.CarParkNotFoundException;
import airportparking.app.mapper.CarParkMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class CarParkService {

    private final CarParkRepository carParkRepository;
    private final CarParkMapper carParkMapper;

    public CarParkService(CarParkRepository carParkRepository, CarParkMapper carParkMapper) {
        this.carParkRepository = carParkRepository;
        this.carParkMapper = carParkMapper;
    }

    public CarParkPage findAll(Pageable pageable) {
        Page<CarPark> page = carParkRepository.findAll(pageable);
        List<CarParkResponse> content = page.getContent().stream()
                .map(carParkMapper::toResponse)
                .toList();
        return new CarParkPage()
                .content(content)
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .number(page.getNumber())
                .size(page.getSize());
    }

    public CarParkResponse findById(UUID id) {
        return carParkRepository.findById(id)
                .map(carParkMapper::toResponse)
                .orElseThrow(() -> new CarParkNotFoundException(id));
    }

    @Transactional
    public CarParkResponse create(CreateCarParkRequest request) {
        CarPark carPark = carParkMapper.toEntity(request);
        return carParkMapper.toResponse(carParkRepository.save(carPark));
    }

    @Transactional
    public CarParkResponse update(UUID id, UpdateCarParkRequest request) {
        CarPark carPark = carParkRepository.findById(id)
                .orElseThrow(() -> new CarParkNotFoundException(id));
        if (request.getName() != null) carPark.setName(request.getName());
        if (request.getLocation() != null) carPark.setLocation(request.getLocation());
        if (request.getPhone() != null) carPark.setPhone(request.getPhone());
        if (request.getEmail() != null) carPark.setEmail(request.getEmail());
        return carParkMapper.toResponse(carPark);
    }

    @Transactional
    public void delete(UUID id) {
        CarPark carPark = carParkRepository.findById(id)
                .orElseThrow(() -> new CarParkNotFoundException(id));
        carParkRepository.delete(carPark);
    }
}
