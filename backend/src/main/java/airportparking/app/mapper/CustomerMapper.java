package airportparking.app.mapper;

import airportparking.app.database.entity.Customer;
import airportparking.app.dto.CreateCustomerRequest;
import airportparking.app.dto.CustomerResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

    CustomerResponse toResponse(Customer customer);

    Customer toEntity(CreateCustomerRequest request);
}
