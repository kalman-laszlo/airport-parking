package airportparking.app.exception;

import java.util.UUID;

public class OrderAlreadyExistsException extends RuntimeException {
    public OrderAlreadyExistsException(UUID reservationId) {
        super("Order already exists for reservation: " + reservationId);
    }
}
