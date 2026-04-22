package airportparking.app.mapper;

import airportparking.app.database.entity.Reservation;
import airportparking.app.dto.ReservationResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReservationMapper {

    @Mapping(source = "customer.id", target = "customerId")
    @Mapping(source = "customer.name", target = "customerName")
    @Mapping(source = "carPark.id", target = "carParkId")
    @Mapping(source = "carPark.name", target = "carParkName")
    @Mapping(target = "noOfPersons", expression = "java(reservation.getNoOfPersons() != null ? reservation.getNoOfPersons().intValue() : null)")
    ReservationResponse toResponse(Reservation reservation);
}
