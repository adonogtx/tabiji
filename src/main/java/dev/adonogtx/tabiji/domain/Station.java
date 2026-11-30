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
        if (code == null || code.isBlank()) {
            throw new DomainException("The field 'code' is required");
        }
        if (name == null || name.isBlank()) {
            throw new DomainException("The field 'name' is required");
        }

        String strippedCode = code.strip();

        if (strippedCode.codePoints().anyMatch(Character::isWhitespace)) {
            throw new DomainException("The field 'code' must not contain whitespace");
        }

        this.code = strippedCode.toUpperCase(Locale.ROOT);
        this.name = name;
    }
}
