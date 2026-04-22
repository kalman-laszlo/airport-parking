package airportparking.app.mapper;

import airportparking.app.database.entity.CarPark;
import airportparking.app.dto.CarParkResponse;
import airportparking.app.dto.CreateCarParkRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CarParkMapper {

    CarParkResponse toResponse(CarPark carPark);

    CarPark toEntity(CreateCarParkRequest request);
}
