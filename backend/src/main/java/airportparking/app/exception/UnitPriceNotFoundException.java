package airportparking.app.exception;

import java.util.UUID;

public class UnitPriceNotFoundException extends RuntimeException {
    public UnitPriceNotFoundException(UUID id) {
        super("Unit price not found: " + id);
    }
}
