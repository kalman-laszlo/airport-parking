package airportparking.app.service;

import airportparking.app.database.entity.BillingInformation;
import airportparking.app.database.entity.Customer;
import airportparking.app.database.repository.BillingInformationRepository;
import airportparking.app.database.repository.CustomerRepository;
import airportparking.app.dto.BillingInformationResponse;
import airportparking.app.dto.CreateBillingInformationRequest;
import airportparking.app.dto.UpdateBillingInformationRequest;
import airportparking.app.exception.BillingInformationNotFoundException;
import airportparking.app.exception.CustomerNotFoundException;
import airportparking.app.mapper.BillingInformationMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class BillingInformationService {

    private final BillingInformationRepository billingInformationRepository;
    private final CustomerRepository customerRepository;
    private final BillingInformationMapper billingInformationMapper;

    public BillingInformationService(
            BillingInformationRepository billingInformationRepository,
            CustomerRepository customerRepository,
            BillingInformationMapper billingInformationMapper) {
        this.billingInformationRepository = billingInformationRepository;
        this.customerRepository = customerRepository;
        this.billingInformationMapper = billingInformationMapper;
    }

    public List<BillingInformationResponse> listByCustomer(UUID customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new CustomerNotFoundException(customerId);
        }
        return billingInformationRepository.findByCustomer_Id(customerId).stream()
                .map(billingInformationMapper::toDto)
                .toList();
    }

    @Transactional
    public BillingInformationResponse create(UUID customerId, CreateBillingInformationRequest request) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        BillingInformation entity = billingInformationMapper.toEntity(request);
        entity.setCustomer(customer);
        return billingInformationMapper.toDto(billingInformationRepository.save(entity));
    }

    @Transactional
    public BillingInformationResponse update(UUID customerId, UUID id, UpdateBillingInformationRequest request) {
        BillingInformation entity = billingInformationRepository.findById(id)
                .orElseThrow(() -> new BillingInformationNotFoundException(id));
        if (!entity.getCustomer().getId().equals(customerId)) {
            throw new BillingInformationNotFoundException(id);
        }
        billingInformationMapper.updateEntity(request, entity);
        return billingInformationMapper.toDto(billingInformationRepository.save(entity));
    }

    @Transactional
    public void delete(UUID customerId, UUID id) {
        BillingInformation entity = billingInformationRepository.findById(id)
                .orElseThrow(() -> new BillingInformationNotFoundException(id));
        if (!entity.getCustomer().getId().equals(customerId)) {
            throw new BillingInformationNotFoundException(id);
        }
        billingInformationRepository.delete(entity);
    }
}
