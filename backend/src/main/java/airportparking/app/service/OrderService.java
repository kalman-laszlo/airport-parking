package airportparking.app.service;

import airportparking.app.database.entity.PaymentMethodType;
import airportparking.app.database.entity.Order;
import airportparking.app.database.entity.OrderLine;
import airportparking.app.database.entity.TimeOfPaymentType;
import airportparking.app.database.entity.PaymentHistory;
import airportparking.app.database.entity.UnitPrice;
import airportparking.app.database.repository.BillingInformationRepository;
import airportparking.app.database.repository.OrderRepository;
import airportparking.app.database.repository.PaymentHistoryRepository;
import airportparking.app.database.repository.ReservationRepository;
import airportparking.app.database.repository.UnitPriceRepository;
import airportparking.app.dto.AddPaymentRequest;
import airportparking.app.dto.OrderResponse;
import airportparking.app.dto.PaymentHistoryDto;
import airportparking.app.dto.SendReceiptEmailResponse;
import airportparking.app.dto.UpsertOrderRequest;
import airportparking.app.exception.OrderAlreadyExistsException;
import airportparking.app.exception.OrderNotFoundException;
import airportparking.app.exception.ReservationNotFoundException;
import airportparking.app.exception.UnitPriceNotFoundException;
import airportparking.app.mapper.OrderMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final ReservationRepository reservationRepository;
    private final UnitPriceRepository unitPriceRepository;
    private final PaymentHistoryRepository paymentHistoryRepository;
    private final BillingInformationRepository billingInformationRepository;
    private final OrderMapper mapper;
    private final EmailService emailService;

    public OrderService(OrderRepository orderRepository,
                        ReservationRepository reservationRepository,
                        UnitPriceRepository unitPriceRepository,
                        PaymentHistoryRepository paymentHistoryRepository,
                        BillingInformationRepository billingInformationRepository,
                        OrderMapper mapper,
                        EmailService emailService) {
        this.orderRepository = orderRepository;
        this.reservationRepository = reservationRepository;
        this.unitPriceRepository = unitPriceRepository;
        this.paymentHistoryRepository = paymentHistoryRepository;
        this.billingInformationRepository = billingInformationRepository;
        this.mapper = mapper;
        this.emailService = emailService;
    }

    public Optional<OrderResponse> findByReservationId(UUID reservationId) {
        return orderRepository.findByReservation_Id(reservationId)
                .map(mapper::toResponse);
    }

    @Transactional
    public OrderResponse create(UUID reservationId, UpsertOrderRequest request) {
        if (orderRepository.findByReservation_Id(reservationId).isPresent()) {
            throw new OrderAlreadyExistsException(reservationId);
        }
        var reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException(reservationId));

        Order order = new Order();
        order.setReservation(reservation);
        order.setInvoiceNo(request.getInvoiceNo());
        order.setInvoiceEmailSent(Boolean.TRUE.equals(request.getInvoiceEmailSent()));
        if (request.getBillingInformationId() != null) {
            billingInformationRepository.findById(request.getBillingInformationId())
                    .ifPresent(order::setBillingInformation);
        }

        BigDecimal total = BigDecimal.ZERO;
        for (var input : request.getDetails()) {
            UnitPrice up = unitPriceRepository.findById(input.getUnitPriceId())
                    .orElseThrow(() -> new UnitPriceNotFoundException(input.getUnitPriceId()));
            OrderLine line = new OrderLine();
            line.setOrder(order);
            line.setUnitPrice(up);
            order.getDetails().add(line);
            total = total.add(up.getPrice());
        }
        order.setTotalPrice(total);

        return mapper.toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse update(UUID reservationId, UpsertOrderRequest request) {
        Order order = orderRepository.findByReservation_Id(reservationId)
                .orElseThrow(() -> new OrderNotFoundException(reservationId));

        order.setInvoiceNo(request.getInvoiceNo());
        order.setInvoiceEmailSent(Boolean.TRUE.equals(request.getInvoiceEmailSent()));
        order.setBillingInformation(request.getBillingInformationId() != null
                ? billingInformationRepository.findById(request.getBillingInformationId()).orElse(null)
                : null);

        mergeDetails(order, request.getDetails());

        return mapper.toResponse(order);
    }

    private void mergeDetails(Order order, List<airportparking.app.dto.OrderLineInput> inputs) {
        Set<UUID> incomingIds = inputs.stream()
                .map(airportparking.app.dto.OrderLineInput::getUnitPriceId)
                .collect(Collectors.toSet());

        // Remove lines no longer in the incoming list
        order.getDetails().removeIf(d -> !incomingIds.contains(d.getUnitPrice().getId()));

        // Build set of already-present unit price IDs (after removal)
        Set<UUID> existingIds = order.getDetails().stream()
                .map(d -> d.getUnitPrice().getId())
                .collect(Collectors.toSet());

        // Start total from kept lines
        BigDecimal total = order.getDetails().stream()
                .map(d -> d.getUnitPrice().getPrice())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Add lines for incoming unit prices not already present
        for (var input : inputs) {
            if (!existingIds.contains(input.getUnitPriceId())) {
                UnitPrice up = unitPriceRepository.findById(input.getUnitPriceId())
                        .orElseThrow(() -> new UnitPriceNotFoundException(input.getUnitPriceId()));
                OrderLine line = new OrderLine();
                line.setOrder(order);
                line.setUnitPrice(up);
                order.getDetails().add(line);
                total = total.add(up.getPrice());
            }
        }

        order.setTotalPrice(total);
    }

    @Transactional
    public void delete(UUID reservationId) {
        Order order = orderRepository.findByReservation_Id(reservationId)
                .orElseThrow(() -> new OrderNotFoundException(reservationId));
        orderRepository.delete(order);
    }

    @Transactional
    public PaymentHistoryDto addPayment(UUID reservationId, AddPaymentRequest addPaymentRequest) {
        Order order = orderRepository.findByReservation_Id(reservationId)
                .orElseThrow(() -> new OrderNotFoundException(reservationId));

        PaymentHistory payment = new PaymentHistory();
        payment.setOrder(order);
        payment.setPaymentDate(addPaymentRequest.getPaymentDate());
        payment.setAmount(addPaymentRequest.getAmount());
        payment.setStage(TimeOfPaymentType
                .valueOf(addPaymentRequest.getStage().getValue()));
        payment.setMethod(PaymentMethodType
                .valueOf(addPaymentRequest.getMethod().getValue()));
        payment.setComment(addPaymentRequest.getComment());

        return mapper.toPaymentDto(paymentHistoryRepository.save(payment));
    }

    @Transactional
    public SendReceiptEmailResponse sendReceiptEmail(UUID reservationId) {
        Order order = orderRepository.findByReservation_Id(reservationId)
                .orElseThrow(() -> new OrderNotFoundException(reservationId));
        String customerEmail = order.getReservation().getCustomer().getEmail();
        emailService.sendOrderReceipt(order);
        order.setInvoiceEmailSent(true);
        return new SendReceiptEmailResponse().sentTo(customerEmail);
    }

    @Transactional
    public void deletePayment(UUID reservationId, UUID paymentId) {
        PaymentHistory payment = paymentHistoryRepository
                .findByIdAndOrder_Reservation_Id(paymentId, reservationId)
                .orElseThrow(() -> new OrderNotFoundException(reservationId));
        paymentHistoryRepository.delete(payment);
    }
}
