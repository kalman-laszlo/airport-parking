package airportparking.app.controller;

import airportparking.app.api.BillingInformationApi;
import airportparking.app.dto.BillingInformationResponse;
import airportparking.app.dto.CreateBillingInformationRequest;
import airportparking.app.dto.UpdateBillingInformationRequest;
import airportparking.app.service.BillingInformationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
public class BillingInformationController implements BillingInformationApi {

    private final BillingInformationService billingInformationService;

    public BillingInformationController(BillingInformationService billingInformationService) {
        this.billingInformationService = billingInformationService;
    }

    @Override
    public ResponseEntity<List<BillingInformationResponse>> listBillingInformation(UUID customerId) {
        return ResponseEntity.ok(billingInformationService.listByCustomer(customerId));
    }

    @Override
    public ResponseEntity<BillingInformationResponse> createBillingInformation(UUID customerId, CreateBillingInformationRequest request) {
        return ResponseEntity.status(201).body(billingInformationService.create(customerId, request));
    }

    @Override
    public ResponseEntity<BillingInformationResponse> updateBillingInformation(UUID customerId, UUID id, UpdateBillingInformationRequest request) {
        return ResponseEntity.ok(billingInformationService.update(customerId, id, request));
    }

    @Override
    public ResponseEntity<Void> deleteBillingInformation(UUID customerId, UUID id) {
        billingInformationService.delete(customerId, id);
        return ResponseEntity.noContent().build();
    }
}
