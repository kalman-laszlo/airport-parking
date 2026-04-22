package airportparking.app.mapper;

import airportparking.app.database.entity.Order;
import airportparking.app.database.entity.OrderLine;
import airportparking.app.database.entity.PaymentHistory;
import airportparking.app.dto.OrderLineDto;
import airportparking.app.dto.OrderResponse;
import airportparking.app.dto.PaymentHistoryDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(source = "reservation.customer.email", target = "customerEmail")
    @Mapping(source = "billingInformation.id", target = "billingInformationId")
    OrderResponse toResponse(Order order);

    @Mapping(source = "unitPrice.id",          target = "unitPriceId")
    @Mapping(source = "unitPrice.amount",       target = "amount")
    @Mapping(source = "unitPrice.price",        target = "price")
    @Mapping(source = "unitPrice.product.name", target = "productName")
    OrderLineDto toLineDto(OrderLine line);

    PaymentHistoryDto toPaymentDto(PaymentHistory payment);
}
