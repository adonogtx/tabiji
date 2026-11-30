package dev.adonogtx.tabiji.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SeatTest {

    @Test
    @DisplayName("Create seat with valid data")
    void create_ReturnsSeat_WhenAllFieldsAreValid() {
        Seat seat = Seat.builder()
                .carNumber(3)
                .seatCode("12A")
                .build();

        assertThat(seat)
                .isNotNull()
                .extracting(Seat::getCarNumber, Seat::getSeatCode)
                .containsExactly(3, "12A");
    }

    @Test
    @DisplayName("Create throws exception when carNumber is zero")
    void create_ThrowsException_WhenCarNumberIsZero() {
        assertThatThrownBy(() -> Seat.builder()
                .carNumber(0)
                .seatCode("12A")
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'carNumber' must be greater than zero");
    }

    @Test
    @DisplayName("Create throws exception when carNumber is negative")
    void create_ThrowsException_WhenCarNumberIsNegative() {
        assertThatThrownBy(() -> Seat.builder()
                .carNumber(-1)
                .seatCode("12A")
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'carNumber' must be greater than zero");
    }

    @Test
    @DisplayName("Create throws exception when seatCode is null")
    void create_ThrowsException_WhenSeatCodeIsNull() {
        assertThatThrownBy(() -> Seat.builder()
                .carNumber(3)
                .seatCode(null)
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'seatCode' is required");
    }

    @Test
    @DisplayName("Create throws exception when seatCode is empty")
    void create_ThrowsException_WhenSeatCodeIsEmpty() {
        assertThatThrownBy(() -> Seat.builder()
                .carNumber(3)
                .seatCode("")
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'seatCode' is required");
    }

    @Test
    @DisplayName("Create throws exception when seatCode is blank")
    void create_ThrowsException_WhenSeatCodeIsBlank() {
        assertThatThrownBy(() -> Seat.builder()
                .carNumber(3)
                .seatCode("   ")
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'seatCode' is required");
    }

    @Test
    @DisplayName("Create throws exception when seatCode contains only ideographic spaces")
    void create_ThrowsException_WhenSeatCodeIsIdeographicSpaceOnly() {
        assertThatThrownBy(() -> Seat.builder()
                .carNumber(3)
                .seatCode("\u3000")
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'seatCode' is required");
    }

    @Test
    @DisplayName("Create converts seatCode to uppercase")
    void create_ConvertsSeatCodeToUppercase_WhenSeatCodeIsLowercase() {
        Seat seat = Seat.builder()
                .carNumber(3)
                .seatCode("12a")
                .build();

        assertThat(seat.getSeatCode()).isEqualTo("12A");
    }

    @Test
    @DisplayName("Create strips seatCode when it has leading or trailing whitespace")
    void create_StripsSeatCode_WhenSeatCodeHasLeadingOrTrailingWhitespace() {
        Seat seat = Seat.builder()
                .carNumber(3)
                .seatCode(" 12A ")
                .build();

        assertThat(seat.getSeatCode()).isEqualTo("12A");
    }

    @Test
    @DisplayName("Create strips seatCode when it has leading or trailing ideographic spaces")
    void create_StripsSeatCode_WhenSeatCodeHasLeadingOrTrailingIdeographicSpaces() {
        Seat seat = Seat.builder()
                .carNumber(3)
                .seatCode("\u300012A\u3000")
                .build();

        assertThat(seat.getSeatCode()).isEqualTo("12A");
    }

    @Test
    @DisplayName("Create throws exception when seatCode has internal whitespace")
    void create_ThrowsException_WhenSeatCodeHasInternalSpace() {
        assertThatThrownBy(() -> Seat.builder()
                .carNumber(3)
                .seatCode("12 a")
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'seatCode' must not contain whitespace");
    }

    @Test
    @DisplayName("Create throws exception when seatCode has internal ideographic whitespace")
    void create_ThrowsException_WhenSeatCodeHasInternalIdeographicSpace() {
        assertThatThrownBy(() -> Seat.builder()
                .carNumber(3)
                .seatCode("12\u3000a")
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'seatCode' must not contain whitespace");
    }

    @Test
    @DisplayName("Seats with the same car number and seat code are equal")
    void equals_ReturnsTrue_WhenCarNumberAndSeatCodeAreEqual() {
        Seat seat = Seat.builder()
                .carNumber(3)
                .seatCode("12A")
                .build();

        Seat sameSeat = Seat.builder()
                .carNumber(3)
                .seatCode("12A")
                .build();

        assertThat(seat)
                .isEqualTo(sameSeat)
                .hasSameHashCodeAs(sameSeat);
    }

    @Test
    @DisplayName("Seats with different seat codes are not equal")
    void equals_ReturnsFalse_WhenOnlyCarNumberIsEqual() {
        Seat seat = Seat.builder()
                .carNumber(3)
                .seatCode("12A")
                .build();

        Seat otherSeat = Seat.builder()
                .carNumber(3)
                .seatCode("13A")
                .build();

        assertThat(seat).isNotEqualTo(otherSeat);
    }

    @Test
    @DisplayName("Seats with different car numbers are not equal")
    void equals_ReturnsFalse_WhenOnlySeatCodeIsEqual() {
        Seat seat = Seat.builder()
                .carNumber(2)
                .seatCode("12A")
                .build();

        Seat otherSeat = Seat.builder()
                .carNumber(3)
                .seatCode("12A")
                .build();

        assertThat(seat).isNotEqualTo(otherSeat);
    }

    @Test
    @DisplayName("Seats with codes differing only in case and surrounding whitespace are equal")
    void equals_ReturnsTrue_WhenSeatCodesDifferOnlyInCaseAndSurroundingWhitespace() {
        Seat seat = Seat.builder()
                .carNumber(3)
                .seatCode("12A")
                .build();

        Seat sameSeat = Seat.builder()
                .carNumber(3)
                .seatCode(" 12a ")
                .build();

        assertThat(seat)
                .isEqualTo(sameSeat)
                .hasSameHashCodeAs(sameSeat);
    }
}
