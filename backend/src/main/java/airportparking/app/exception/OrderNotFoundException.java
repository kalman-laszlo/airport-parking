package airportparking.app.exception;

import java.util.UUID;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(UUID reservationId) {
        super("Order not found for reservation: " + reservationId);
    }
}
