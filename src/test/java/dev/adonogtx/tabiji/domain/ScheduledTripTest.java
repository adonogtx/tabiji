package dev.adonogtx.tabiji.domain;

import dev.adonogtx.tabiji.commons.ScheduledTripUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ScheduledTripTest {

    private final ScheduledTripUtils scheduledTripUtils = new ScheduledTripUtils();

    @Test
    @DisplayName("Create scheduled trip with valid data")
    void create_ReturnsScheduledTrip_WhenAllFieldsAreValid() {
        var origin = new Station("TYO", "Tokyo");
        var destination = new Station("OSA", "Osaka");
        var departure = LocalDateTime.of(2026, 11, 16, 9, 0);
        var arrival = LocalDateTime.of(2026, 11, 16, 10, 0);

        var trip = ScheduledTrip.builder()
                .id(1L)
                .origin(origin)
                .destination(destination)
                .departure(departure)
                .arrival(arrival)
                .build();

        assertThat(trip)
                .extracting(
                        ScheduledTrip::getId,
                        ScheduledTrip::getOrigin,
                        ScheduledTrip::getDestination,
                        ScheduledTrip::getDeparture,
                        ScheduledTrip::getArrival
                )
                .containsExactly(1L, origin, destination, departure, arrival);
    }

    @Test
    @DisplayName("Create scheduled trip when arrival is on the next day")
    void create_ReturnsScheduledTrip_WhenArrivalIsOnTheNextDay() {
        var departure = LocalDateTime.of(2026, 11, 16, 23, 30);
        var arrival = LocalDateTime.of(2026, 11, 17, 1, 10);

        var trip = scheduledTripUtils.newScheduledTripBuilder()
                .departure(departure)
                .arrival(arrival)
                .build();

        assertThat(trip.getDeparture()).isEqualTo(departure);
        assertThat(trip.getArrival()).isEqualTo(arrival);
    }

    @Test
    @DisplayName("Throw exception when origin and destination have the same code")
    void create_ThrowsDomainException_WhenOriginEqualsDestination() {
        assertThatThrownBy(() -> scheduledTripUtils.newScheduledTripBuilder()
                .origin(new Station("TYO", "Tokyo"))
                .destination(new Station("TYO", "東京"))
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The fields 'origin' and 'destination' must be different");
    }

    @Test
    @DisplayName("Throw exception when arrival is before departure")
    void create_ThrowsDomainException_WhenArrivalIsBeforeDeparture() {
        var departure = LocalDateTime.of(2026, 11, 16, 9, 0);

        assertThatThrownBy(() -> scheduledTripUtils.newScheduledTripBuilder()
                .departure(departure)
                .arrival(departure.minusHours(1))
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'departure' must be strictly before 'arrival'");
    }

    @Test
    @DisplayName("Throw exception when arrival equals departure")
    void create_ThrowsDomainException_WhenArrivalEqualsDeparture() {
        var departure = LocalDateTime.of(2026, 11, 16, 9, 0);

        assertThatThrownBy(() -> scheduledTripUtils.newScheduledTripBuilder()
                .departure(departure)
                .arrival(departure)
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'departure' must be strictly before 'arrival'");
    }

    @Test
    @DisplayName("Throw exception when id is null")
    void create_ThrowsDomainException_WhenIdIsNull() {
        assertThatThrownBy(() -> scheduledTripUtils.newScheduledTripBuilder()
                .id(null)
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'id' is required");
    }

    @Test
    @DisplayName("Throw exception when origin is null")
    void create_ThrowsDomainException_WhenOriginIsNull() {
        assertThatThrownBy(() -> scheduledTripUtils.newScheduledTripBuilder()
                .origin(null)
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'origin' is required");
    }

    @Test
    @DisplayName("Throw exception when destination is null")
    void create_ThrowsDomainException_WhenDestinationIsNull() {
        assertThatThrownBy(() -> scheduledTripUtils.newScheduledTripBuilder()
                .destination(null)
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'destination' is required");
    }

    @Test
    @DisplayName("Throw exception when departure is null")
    void create_ThrowsDomainException_WhenDepartureIsNull() {
        assertThatThrownBy(() -> scheduledTripUtils.newScheduledTripBuilder()
                .departure(null)
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'departure' is required");
    }

    @Test
    @DisplayName("Throw exception when arrival is null")
    void create_ThrowsDomainException_WhenArrivalIsNull() {
        assertThatThrownBy(() -> scheduledTripUtils.newScheduledTripBuilder()
                .arrival(null)
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'arrival' is required");
    }

    @Test
    @DisplayName("Add seat to trip")
    void addSeat_AddsSeat_WhenSeatIsValid() {

        var trip = scheduledTripUtils.newScheduledTrip();
        var seat = Seat.builder().carNumber(3).seatCode("12A").build();

        trip.addSeat(seat);

        assertThat(trip.getSeats()).containsExactlyInAnyOrder(seat);
    }

    @Test
    @DisplayName("Throw exception when seat is null")
    void addSeat_ThrowsDomainException_WhenSeatIsNull() {

        var trip = scheduledTripUtils.newScheduledTrip();

        assertThatThrownBy(() -> trip.addSeat(null))
                .isInstanceOf(DomainException.class)
                .hasMessage("The seat is required");
    }

    @Test
    @DisplayName("Throw exception when seat already exists in this trip")
    void addSeat_ThrowsDomainException_WhenSeatAlreadyExists() {

        var trip = scheduledTripUtils.newScheduledTrip();
        var seat = Seat.builder().carNumber(3).seatCode("12A").build();
        var sameSeat = Seat.builder().carNumber(3).seatCode("12A").build();

        trip.addSeat(seat);

        assertThatThrownBy(() -> trip.addSeat(sameSeat))
                .isInstanceOf(DomainException.class)
                .hasMessage("The seat already exists in this trip");
    }

    @Test
    @DisplayName("Add seats with same code in different cars")
    void addSeat_AddsBothSeats_WhenSameCodeIsInDifferentCars() {

        var trip = scheduledTripUtils.newScheduledTrip();
        var seatInCar3 = Seat.builder().carNumber(3).seatCode("12A").build();
        var seatInCar4 = Seat.builder().carNumber(4).seatCode("12A").build();

        trip.addSeat(seatInCar3);
        trip.addSeat(seatInCar4);

        assertThat(trip.getSeats()).containsExactlyInAnyOrder(seatInCar3, seatInCar4);
    }

    @Test
    @DisplayName("Return false when seat was not added to trip")
    void hasSeat_ReturnsFalse_WhenSeatWasNotAdded() {

        var trip = scheduledTripUtils.newScheduledTrip();
        var seat = Seat.builder().carNumber(3).seatCode("12A").build();

        assertThat(trip.hasSeat(seat)).isFalse();
    }

    @Test
    @DisplayName("Return true when seat was added to trip")
    void hasSeat_ReturnsTrue_WhenSeatWasAdded() {
        var trip = scheduledTripUtils.newScheduledTrip();
        var seat = Seat.builder().carNumber(3).seatCode("12A").build();
        var sameSeat = Seat.builder().carNumber(3).seatCode("12A").build();

        trip.addSeat(seat);

        assertThat(trip.hasSeat(sameSeat)).isTrue();
    }

    @Test
    @DisplayName("Throw exception when trying to modify seats from outside")
    void getSeats_ThrowsUnsupportedOperationException_WhenModifiedExternally() {

        var trip = scheduledTripUtils.newScheduledTrip();
        var seat = Seat.builder().carNumber(3).seatCode("12A").build();

        assertThatThrownBy(() -> trip.getSeats().add(seat))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("Throw exception when normalized seat already exists in this trip")
    void addSeat_ThrowsDomainException_WhenNormalizedSeatAlreadyExists() {
        var trip = scheduledTripUtils.newScheduledTrip();

        var seat = Seat.builder()
                .carNumber(3)
                .seatCode(" 12a ")
                .build();

        var sameSeat = Seat.builder()
                .carNumber(3)
                .seatCode("12A")
                .build();

        trip.addSeat(seat);

        assertThatThrownBy(() -> trip.addSeat(sameSeat))
                .isInstanceOf(DomainException.class)
                .hasMessage("The seat already exists in this trip");
    }

    @Test
    @DisplayName("Find seat returns the seat when it exists in the trip")
    void findSeat_ReturnsSeat_WhenSeatExistsInTrip() {
        var trip = scheduledTripUtils.newScheduledTrip();
        var seat = Seat.builder().carNumber(1).seatCode("8A").build();
        trip.addSeat(seat);

        var result = trip.findSeat(1, "8A");

        assertThat(result).contains(seat);
    }

    @Test
    @DisplayName("Find seat returns empty when the seat code does not exist in the car")
    void findSeat_ReturnsEmpty_WhenSeatCodeDoesNotExistInCar() {
        var trip = scheduledTripUtils.newScheduledTrip();
        var seat = Seat.builder().carNumber(1).seatCode("8A").build();
        trip.addSeat(seat);

        var result = trip.findSeat(1, "10A");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Find seat returns empty when the seat code exists only in another car")
    void findSeat_ReturnsEmpty_WhenSeatCodeExistsOnlyInAnotherCar() {
        var trip = scheduledTripUtils.newScheduledTrip();
        var seat = Seat.builder().carNumber(1).seatCode("8A").build();
        trip.addSeat(seat);

        var result = trip.findSeat(2, "8A");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Find seat returns the seat when the seat code is not normalized")
    void findSeat_ReturnsSeat_WhenSeatCodeIsNotNormalized() {
        var trip = scheduledTripUtils.newScheduledTrip();
        var seat = Seat.builder().carNumber(1).seatCode("8A").build();
        trip.addSeat(seat);

        var result = trip.findSeat(1, "8a");

        assertThat(result).contains(seat);
    }

    @Test
    @DisplayName("Find seat throws DomainException when the seat code is blank")
    void findSeat_ThrowsDomainException_WhenSeatCodeIsBlank() {
        var trip = scheduledTripUtils.newScheduledTrip();
        var seat = Seat.builder().carNumber(1).seatCode("8A").build();
        trip.addSeat(seat);

        assertThatThrownBy(() -> trip.findSeat(1, ""))
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'seatCode' is required");
    }
}
