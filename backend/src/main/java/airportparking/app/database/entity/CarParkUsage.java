package airportparking.app.database.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "car_park_usage")
public class CarParkUsage extends AbstractEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "car_park_id", nullable = false)
    private CarPark carPark;

    @Column(name = "actual_date", nullable = false)
    private LocalDate actualDate;

    @Column(name = "no_of_cars", nullable = false, precision = 10)
    private BigDecimal noOfCars;

    public CarPark getCarPark() { return carPark; }
    public void setCarPark(CarPark carPark) { this.carPark = carPark; }

    public LocalDate getActualDate() { return actualDate; }
    public void setActualDate(LocalDate actualDate) { this.actualDate = actualDate; }

    public BigDecimal getNoOfCars() { return noOfCars; }
    public void setNoOfCars(BigDecimal noOfCars) { this.noOfCars = noOfCars; }
}
