package dev.adonogtx.tabiji.domain;

import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.Locale;

@Getter
@EqualsAndHashCode
@ToString
public class Seat {
    private final int carNumber;
    private final String seatCode;

    @Builder
    public Seat(int carNumber, String seatCode) {
        if (carNumber <= 0) {
            throw new DomainException("The field 'carNumber' must be greater than zero");
        }
        this.carNumber = carNumber;
        this.seatCode = normalizeCode(seatCode);
    }

    public static String normalizeCode(String seatCode) {
        if (seatCode == null || seatCode.isBlank()) {
            throw new DomainException("The field 'seatCode' is required");
        }

        String strippedSeatCode = seatCode.strip();

        if (strippedSeatCode.codePoints().anyMatch(Character::isWhitespace)) {
            throw new DomainException("The field 'seatCode' must not contain whitespace");
        }

        return strippedSeatCode.toUpperCase(Locale.ROOT);
    }
}
