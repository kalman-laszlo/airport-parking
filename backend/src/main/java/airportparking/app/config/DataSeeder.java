package airportparking.app.config;

import airportparking.app.database.entity.BillingInformation;
import airportparking.app.database.entity.CarPark;
import airportparking.app.database.entity.CarParkUsage;
import airportparking.app.database.entity.Customer;
import airportparking.app.database.entity.PaymentHistory;
import airportparking.app.database.entity.PaymentMethodType;
import airportparking.app.database.entity.TimeOfPaymentType;
import airportparking.app.database.entity.Product;
import airportparking.app.database.entity.ProductUnitType;
import airportparking.app.database.entity.Order;
import airportparking.app.database.entity.OrderLine;
import airportparking.app.database.entity.Reservation;
import airportparking.app.database.entity.Role;
import airportparking.app.database.entity.UnitPrice;
import airportparking.app.database.entity.User;
import airportparking.app.database.repository.BillingInformationRepository;
import airportparking.app.database.repository.CarParkRepository;
import airportparking.app.database.repository.CarParkUsageRepository;
import airportparking.app.database.repository.CustomerRepository;
import airportparking.app.database.repository.PaymentHistoryRepository;
import airportparking.app.database.repository.ProductRepository;
import airportparking.app.database.repository.OrderLineRepository;
import airportparking.app.database.repository.OrderRepository;
import airportparking.app.database.repository.ReservationRepository;
import airportparking.app.database.repository.UnitPriceRepository;
import airportparking.app.database.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;

@Component
@Profile({"dev", "prod"})
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CarParkRepository carParkRepository;
    private final ProductRepository productRepository;
    private final UnitPriceRepository unitPriceRepository;
    private final CustomerRepository customerRepository;
    private final ReservationRepository reservationRepository;
    private final OrderRepository orderRepository;
    private final OrderLineRepository orderLineRepository;
    private final PaymentHistoryRepository paymentHistoryRepository;
    private final BillingInformationRepository billingInformationRepository;
    private final CarParkUsageRepository carParkUsageRepository;

    public DataSeeder(UserRepository userRepository,
                      PasswordEncoder passwordEncoder,
                      CarParkRepository carParkRepository,
                      ProductRepository productRepository,
                      UnitPriceRepository unitPriceRepository,
                      CustomerRepository customerRepository,
                      ReservationRepository reservationRepository,
                      OrderRepository orderRepository,
                      OrderLineRepository orderLineRepository,
                      PaymentHistoryRepository paymentHistoryRepository,
                      BillingInformationRepository billingInformationRepository,
                      CarParkUsageRepository carParkUsageRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.carParkRepository = carParkRepository;
        this.productRepository = productRepository;
        this.unitPriceRepository = unitPriceRepository;
        this.customerRepository = customerRepository;
        this.reservationRepository = reservationRepository;
        this.orderRepository = orderRepository;
        this.orderLineRepository = orderLineRepository;
        this.paymentHistoryRepository = paymentHistoryRepository;
        this.billingInformationRepository = billingInformationRepository;
        this.carParkUsageRepository = carParkUsageRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        seedUsers();
        seedCustomers();
        seedBillingInformation();
        seedCarParks();
        seedProducts();
        seedReservations();
        seedOrders();
        seedPaymentHistory();
        seedCarParkUsage();
    }

    private void seedUsers() {
        if (userRepository.count() > 0) return;

        User admin = new User(
                "admin@airportparking",
                passwordEncoder.encode("admin"),
                "Admin",
                Set.of(Role.ROLE_ADMIN, Role.ROLE_USER)
        );
        User staff = new User(
                "staff@airportparking",
                passwordEncoder.encode("staff"),
                "Staff Member",
                Set.of(Role.ROLE_USER)
        );
        userRepository.saveAll(List.of(admin, staff));
    }

    private void seedCustomers() {
        if (customerRepository.count() > 0) return;

        List<Customer> customers = List.of(
                new Customer("Kovács János", "janos.kovacs@example.hu", "+36 20 123 4567"),
                new Customer("Nagy Éva", "eva.nagy@example.hu", "+36 30 234 5678"),
                new Customer("Szabó Péter", "peter.szabo@example.hu", "+36 70 345 6789"),
                new Customer("Tóth Mária", "maria.toth@example.hu", null),
                new Customer("Varga László", "laszlo.varga@example.hu", "+36 20 456 7890")
        );
        customerRepository.saveAll(customers);
    }

    private void seedBillingInformation() {
        if (billingInformationRepository.count() > 0) return;

        Customer customer = customerRepository.findByName("Kovács János")
                .orElseThrow(() -> new IllegalStateException("Seed customer 'Kovács János' not found"));

        BillingInformation billingInformation = new BillingInformation();
        billingInformation.setCustomer(customer);
        billingInformation.setBillingInfoName("Abc Bt.");
        billingInformation.setName("Abc Bt.");
        billingInformation.setTaxNumber("1234567890");
        billingInformation.setStreet("Fő utca");
        billingInformation.setHouseNo("1");
        billingInformation.setCity("Budapest");
        billingInformation.setPostalCode("1011");
        billingInformation.setCountry("Magyarország");

        billingInformationRepository.save(billingInformation);
    }

    private void seedCarParks() {
        if (carParkRepository.count() > 0) return;

        CarPark carPark = new CarPark();
        carPark.setName("Airport Parking");
        carPark.setLocation("1185 Budapest, 2B Terminál");
        carPark.setPhone("+36201231234");
        carPark.setEmail("info@airportparking");

        carParkRepository.save(carPark);
    }

    private void seedReservations() {
        if (reservationRepository.count() > 0) return;

        CarPark carPark = carParkRepository.findByName("Airport Parking")
                .orElseThrow(() -> new IllegalStateException("Seed car park 'Airport Parking' not found"));
        Customer customer = customerRepository.findByName("Kovács János")
                .orElseThrow(() -> new IllegalStateException("Seed customer 'Kovács János' not found"));

        Reservation reservation = new Reservation();
        reservation.setCarPark(carPark);
        reservation.setCustomer(customer);
        reservation.setBookedFrom(OffsetDateTime.of(2022, 8, 26, 0, 0, 0, 0, ZoneOffset.of("+02:00")));
        reservation.setBookedTo(OffsetDateTime.of(2022, 8, 28, 0, 0, 0, 0, ZoneOffset.of("+02:00")));
        reservation.setReservationNumber("1");
        reservation.setVehicleRegistrationPlate("ABC123");

        reservationRepository.save(reservation);
    }

    private void seedProducts() {
        if (productRepository.count() > 0) return;

        Product product = new Product();
        product.setName("Személyautó - normál méretű parkolóhely");
        product.setAvailableFrom(OffsetDateTime.of(2022, 8, 26, 0, 0, 0, 0, ZoneOffset.of("+02:00")));
        product.setUnit(ProductUnitType.DAY);

        productRepository.save(product);

        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(1), new BigDecimal(6950)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(2), new BigDecimal(7950)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(3), new BigDecimal(8950)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(4), new BigDecimal(9950)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(5), new BigDecimal(11000)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(6), new BigDecimal(12000)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(7), new BigDecimal(13000)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(8), new BigDecimal(14000)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(9), new BigDecimal(14500)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(10), new BigDecimal(15000)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(11), new BigDecimal(15500)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(12), new BigDecimal(16000)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(13), new BigDecimal(16500)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(14), new BigDecimal(17000)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(15), new BigDecimal(17500)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(16), new BigDecimal(18000)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(17), new BigDecimal(18500)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(18), new BigDecimal(19000)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(19), new BigDecimal(19500)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(20), new BigDecimal(20000)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(21), new BigDecimal(20500)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(22), new BigDecimal(21000)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(23), new BigDecimal(21500)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(24), new BigDecimal(22000)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(25), new BigDecimal(22500)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(26), new BigDecimal(23000)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(27), new BigDecimal(23500)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(28), new BigDecimal(24000)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(29), new BigDecimal(24500)));
        unitPriceRepository.save(new UnitPrice(product, new BigDecimal(30), new BigDecimal(25000)));
    }

    private void seedOrders() {
        if (orderRepository.count() > 0) return;

        Reservation reservation = reservationRepository.findByReservationNumber("1")
                .orElseThrow(() -> new IllegalStateException("Seed reservation '1' not found"));
        Product product = productRepository.findByName("Személyautó - normál méretű parkolóhely")
                .orElseThrow(() -> new IllegalStateException("Seed product not found"));
        UnitPrice unitPrice = unitPriceRepository.findByProductAndAmount(product, new BigDecimal(2))
                .orElseThrow(() -> new IllegalStateException("Seed unit price (amount=2) not found"));

        Order order = new Order();
        order.setReservation(reservation);
        order.setInvoiceEmailSent(false);
        order.setTotalPrice(new BigDecimal(7950));

        orderRepository.save(order);

        OrderLine orderLine = new OrderLine();
        orderLine.setOrder(order);
        orderLine.setUnitPrice(unitPrice);

        orderLineRepository.save(orderLine);
    }

    private void seedPaymentHistory() {
        if (paymentHistoryRepository.count() > 0) return;

        Reservation reservation = reservationRepository.findByReservationNumber("1")
                .orElseThrow(() -> new IllegalStateException("Seed reservation '1' not found"));
        Order order = orderRepository.findByReservation(reservation)
                .orElseThrow(() -> new IllegalStateException("Seed order for reservation '1' not found"));

        PaymentHistory paymentHistory = new PaymentHistory();
        paymentHistory.setOrder(order);
        paymentHistory.setPaymentDate(OffsetDateTime.of(2022, 8, 26, 0, 0, 0, 0, ZoneOffset.of("+02:00")));
        paymentHistory.setAmount(new BigDecimal(10000));
        paymentHistory.setMethod(PaymentMethodType.CARD);
        paymentHistory.setStage(TimeOfPaymentType.PREPAID);

        paymentHistoryRepository.save(paymentHistory);
    }

    private void seedCarParkUsage() {
        if (carParkUsageRepository.count() > 0) return;

        CarPark carPark = carParkRepository.findAll().getFirst();
        LocalDate prevMonth = LocalDate.now().minusMonths(1);
        LocalDate first = prevMonth.withDayOfMonth(1);
        LocalDate last  = prevMonth.withDayOfMonth(prevMonth.lengthOfMonth());

        int[] pattern = {3, 4, 3, 2, 3, 1, 1, 2, 3, 4, 3, 4, 3, 2};

        int i = 0;
        for (LocalDate d = first; !d.isAfter(last); d = d.plusDays(1)) {
            CarParkUsage usage = new CarParkUsage();
            usage.setCarPark(carPark);
            usage.setActualDate(d);
            usage.setNoOfCars(BigDecimal.valueOf(pattern[i % pattern.length]));
            carParkUsageRepository.save(usage);
            i++;
        }
    }
}
