package dev.adonogtx.tabiji.domain;

import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.Locale;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
public class Station {

    @EqualsAndHashCode.Include
    private final String code;

    private final String name;

    @Builder
    public Station(String code, String name) {
        this.code = normalizeCode(code);

        if (name == null || name.isBlank()) {
            throw new DomainException("The field 'name' is required");
        }

        this.name = name;
    }

    public static String normalizeCode(String code) {
        if (code == null || code.isBlank()) {
            throw new DomainException("The field 'code' is required");
        }

        String strippedCode = code.strip();

        if (strippedCode.codePoints().anyMatch(Character::isWhitespace)) {
            throw new DomainException("The field 'code' must not contain whitespace");
        }

        return strippedCode.toUpperCase(Locale.ROOT);
    }
}
