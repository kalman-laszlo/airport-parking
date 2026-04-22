package airportparking.app.database.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "reservation")
public class Reservation extends AbstractEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "car_park_id", nullable = false)
    private CarPark carPark;

    @Column(name = "booked_from", nullable = false)
    private OffsetDateTime bookedFrom;

    @Column(name = "booked_to")
    private OffsetDateTime bookedTo;

    @Column(name = "reservation_number", nullable = false, length = 50)
    private String reservationNumber;

    @Column(name = "vehicle_registration_plate", nullable = false, length = 50)
    private String vehicleRegistrationPlate;

    @Column(name = "vehicle_manufacturer", length = 50)
    private String vehicleManufacturer;

    @Column(name = "vehicle_model", length = 50)
    private String vehicleModel;

    @Column(name = "flight_iata_icao", length = 50)
    private String flightIataIcao;

    @Column(name = "flight_details", length = 500)
    private String flightDetails;

    @Column(name = "no_of_persons", precision = 2)
    private BigDecimal noOfPersons;

    @Column(name = "key_hanger_number", length = 50)
    private String keyHangerNumber;

    @Column(name = "remark", length = 500)
    private String remark;

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public CarPark getCarPark() { return carPark; }
    public void setCarPark(CarPark carPark) { this.carPark = carPark; }

    public OffsetDateTime getBookedFrom() { return bookedFrom; }
    public void setBookedFrom(OffsetDateTime bookedFrom) { this.bookedFrom = bookedFrom; }

    public OffsetDateTime getBookedTo() { return bookedTo; }
    public void setBookedTo(OffsetDateTime bookedTo) { this.bookedTo = bookedTo; }

    public String getReservationNumber() { return reservationNumber; }
    public void setReservationNumber(String reservationNumber) { this.reservationNumber = reservationNumber; }

    public String getVehicleRegistrationPlate() { return vehicleRegistrationPlate; }
    public void setVehicleRegistrationPlate(String vehicleRegistrationPlate) { this.vehicleRegistrationPlate = vehicleRegistrationPlate; }

    public String getVehicleManufacturer() { return vehicleManufacturer; }
    public void setVehicleManufacturer(String vehicleManufacturer) { this.vehicleManufacturer = vehicleManufacturer; }

    public String getVehicleModel() { return vehicleModel; }
    public void setVehicleModel(String vehicleModel) { this.vehicleModel = vehicleModel; }

    public String getFlightIataIcao() { return flightIataIcao; }
    public void setFlightIataIcao(String flightIataIcao) { this.flightIataIcao = flightIataIcao; }

    public String getFlightDetails() { return flightDetails; }
    public void setFlightDetails(String flightDetails) { this.flightDetails = flightDetails; }

    public BigDecimal getNoOfPersons() { return noOfPersons; }
    public void setNoOfPersons(BigDecimal noOfPersons) { this.noOfPersons = noOfPersons; }

    public String getKeyHangerNumber() { return keyHangerNumber; }
    public void setKeyHangerNumber(String keyHangerNumber) { this.keyHangerNumber = keyHangerNumber; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
