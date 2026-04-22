package airportparking.app.exception;

import java.util.UUID;

public class CarParkNotFoundException extends RuntimeException {
    public CarParkNotFoundException(UUID id) {
        super("Car park not found: " + id);
    }
}
