package airportparking.app.controller;

import airportparking.app.api.OrdersApi;
import airportparking.app.dto.AddPaymentRequest;
import airportparking.app.dto.OrderResponse;
import airportparking.app.dto.PaymentHistoryDto;
import airportparking.app.dto.SendReceiptEmailResponse;
import airportparking.app.dto.UpsertOrderRequest;
import airportparking.app.exception.OrderNotFoundException;
import airportparking.app.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class OrderController implements OrdersApi {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @Override
    public ResponseEntity<OrderResponse> getOrder(UUID reservationId) {
        return orderService.findByReservationId(reservationId)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new OrderNotFoundException(reservationId));
    }

    @Override
    public ResponseEntity<OrderResponse> createOrder(UUID reservationId, UpsertOrderRequest upsertOrderRequest) {
        return ResponseEntity.status(201).body(orderService.create(reservationId, upsertOrderRequest));
    }

    @Override
    public ResponseEntity<OrderResponse> updateOrder(UUID reservationId, UpsertOrderRequest upsertOrderRequest) {
        return ResponseEntity.ok(orderService.update(reservationId, upsertOrderRequest));
    }

    @Override
    public ResponseEntity<Void> deleteOrder(UUID reservationId) {
        orderService.delete(reservationId);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<PaymentHistoryDto> addPayment(UUID reservationId, AddPaymentRequest addPaymentRequest) {
        return ResponseEntity.status(201).body(orderService.addPayment(reservationId, addPaymentRequest));
    }

    @Override
    public ResponseEntity<Void> deletePayment(UUID reservationId, UUID paymentId) {
        orderService.deletePayment(reservationId, paymentId);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<SendReceiptEmailResponse> sendReceiptEmail(UUID reservationId) {
        return ResponseEntity.ok(orderService.sendReceiptEmail(reservationId));
    }
}
