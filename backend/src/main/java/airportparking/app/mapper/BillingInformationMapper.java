package airportparking.app.mapper;

import airportparking.app.database.entity.BillingInformation;
import airportparking.app.dto.BillingInformationResponse;
import airportparking.app.dto.CreateBillingInformationRequest;
import airportparking.app.dto.UpdateBillingInformationRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface BillingInformationMapper {

    BillingInformationResponse toDto(BillingInformation entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "lastUpdated", ignore = true)
    BillingInformation toEntity(CreateBillingInformationRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "lastUpdated", ignore = true)
    void updateEntity(UpdateBillingInformationRequest request, @MappingTarget BillingInformation entity);
}
