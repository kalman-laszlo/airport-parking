package airportparking.app.mapper;

import airportparking.app.database.entity.Product;
import airportparking.app.database.entity.UnitPrice;
import airportparking.app.dto.CreateProductRequest;
import airportparking.app.dto.ProductResponse;
import airportparking.app.dto.UnitPriceTierDto;
import airportparking.app.dto.UnitPriceTierInput;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    ProductResponse toResponse(Product product);

    UnitPriceTierDto toTierDto(UnitPrice unitPrice);

    @Mapping(target = "unitPrices", ignore = true)
    Product toEntity(CreateProductRequest request);

    @Mapping(target = "product", ignore = true)
    UnitPrice toUnitPrice(UnitPriceTierInput input);
}
