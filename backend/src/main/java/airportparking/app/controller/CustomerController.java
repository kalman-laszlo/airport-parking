package airportparking.app.controller;

import airportparking.app.api.CustomersApi;
import airportparking.app.dto.CreateCustomerRequest;
import airportparking.app.dto.CustomerPage;
import airportparking.app.dto.CustomerResponse;
import airportparking.app.dto.UpdateCustomerRequest;
import airportparking.app.service.CustomerService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class CustomerController implements CustomersApi {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @Override
    public ResponseEntity<CustomerPage> listCustomers(Integer page, Integer size) {
        return ResponseEntity.ok(customerService.findAll(PageRequest.of(page, size)));
    }

    @Override
    public ResponseEntity<CustomerResponse> getCustomer(UUID id) {
        return ResponseEntity.ok(customerService.findById(id));
    }

    @Override
    public ResponseEntity<CustomerResponse> createCustomer(CreateCustomerRequest request) {
        return ResponseEntity.status(201).body(customerService.create(request));
    }

    @Override
    public ResponseEntity<CustomerResponse> updateCustomer(UUID id, UpdateCustomerRequest request) {
        return ResponseEntity.ok(customerService.update(id, request));
    }

    @Override
    public ResponseEntity<Void> deleteCustomer(UUID id) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
