package airportparking.app.exception;

import java.util.UUID;

public class BillingInformationNotFoundException extends RuntimeException {
    public BillingInformationNotFoundException(UUID id) {
        super("Billing information not found: " + id);
    }
}
