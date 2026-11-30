package dev.adonogtx.tabiji.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StationTest {

    @Test
    @DisplayName("Create station with valid data")
    void create_ReturnsStation_WhenAllFieldsAreValid() {
        Station station = Station.builder()
                .code("TYO")
                .name("Tokyo")
                .build();

        assertThat(station)
                .isNotNull()
                .extracting(Station::getCode, Station::getName)
                .containsExactly("TYO", "Tokyo");
    }

    @Test
    @DisplayName("Create throws exception when code is null")
    void create_ThrowsException_WhenCodeIsNull() {
        assertThatThrownBy(() -> Station.builder()
                .code(null)
                .name("Shinjuku")
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'code' is required");
    }

    @Test
    @DisplayName("Create throws exception when code is empty")
    void create_ThrowsException_WhenCodeIsEmpty() {
        assertThatThrownBy(() -> Station.builder()
                .code("")
                .name("Shinjuku")
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'code' is required");
    }

    @Test
    @DisplayName("Create throws exception when code is blank")
    void create_ThrowsException_WhenCodeIsBlank() {
        assertThatThrownBy(() -> Station.builder()
                .code("   ")
                .name("Shinjuku")
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'code' is required");
    }

    @Test
    @DisplayName("Create throws exception when name is null")
    void create_ThrowsException_WhenNameIsNull() {
        assertThatThrownBy(() -> Station.builder()
                .code("SHI")
                .name(null)
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'name' is required");
    }

    @Test
    @DisplayName("Create throws exception when name is empty")
    void create_ThrowsException_WhenNameIsEmpty() {
        assertThatThrownBy(() -> Station.builder()
                .code("SHI")
                .name("")
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'name' is required");
    }

    @Test
    @DisplayName("Create throws exception when name is blank")
    void create_ThrowsException_WhenNameIsBlank() {
        assertThatThrownBy(() -> Station.builder()
                .code("SHI")
                .name("  ")
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'name' is required");
    }

    @Test
    @DisplayName("Create preserves name whitespace")
    void create_PreservesName_WhenNameHasLeadingOrTrailingWhitespace() {
        Station station = Station.builder()
                .code("TYO")
                .name(" Tokyo ")
                .build();

        assertThat(station.getName()).isEqualTo(" Tokyo ");
    }

    @Test
    @DisplayName("Create converts code to uppercase")
    void create_ConvertsCodeToUppercase_WhenCodeIsLowercase() {
        Station station = Station.builder()
                .code("tyo")
                .name("Tokyo")
                .build();

        assertThat(station.getCode()).isEqualTo("TYO");
    }

    @Test
    @DisplayName("Create strips code when it has leading or trailing whitespace")
    void create_StripsCode_WhenCodeHasLeadingOrTrailingWhitespace() {
        Station station = Station.builder()
                .code(" tyo ")
                .name("Tokyo")
                .build();

        assertThat(station.getCode()).isEqualTo("TYO");
    }

    @Test
    @DisplayName("Create strips code when it has leading or trailing ideographic spaces")
    void create_StripsCode_WhenCodeHasLeadingOrTrailingIdeographicSpaces() {
        Station station = Station.builder()
                .code("\u3000tyo\u3000")
                .name("Tokyo")
                .build();

        assertThat(station.getCode()).isEqualTo("TYO");
    }

    @Test
    @DisplayName("Create throws exception when code has internal whitespace")
    void create_ThrowsException_WhenCodeHasInternalSpace() {
        assertThatThrownBy(() -> Station.builder()
                .code("T YO")
                .name("Tokyo")
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'code' must not contain whitespace");
    }

    @Test
    @DisplayName("Create throws exception when code has internal ideographic whitespace")
    void create_ThrowsException_WhenCodeHasInternalIdeographicSpace() {
        assertThatThrownBy(() -> Station.builder()
                .code("T\u3000YO")
                .name("Tokyo")
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'code' must not contain whitespace");
    }

    @Test
    @DisplayName("Create throws exception when code contains only ideographic spaces")
    void create_ThrowsException_WhenCodeIsIdeographicSpaceOnly() {
        assertThatThrownBy(() -> Station.builder()
                .code("\u3000")
                .name("Tokyo")
                .build())
                .isInstanceOf(DomainException.class)
                .hasMessage("The field 'code' is required");
    }

    @Test
    @DisplayName("Stations with the same code are equal regardless of name")
    void equals_ReturnsTrue_WhenCodeIsTheSame() {
        Station tokyo = Station.builder()
                .code("TYO")
                .name("Tokyo")
                .build();

        Station tokyoJa = Station.builder()
                .code("TYO")
                .name("東京")
                .build();

        assertThat(tokyo)
                .isEqualTo(tokyoJa)
                .hasSameHashCodeAs(tokyoJa);
    }

    @Test
    @DisplayName("Stations with different codes are not equal")
    void equals_ReturnsFalse_WhenCodeIsDifferent() {
        Station fuchuTokyo = Station.builder()
                .code("FCT")
                .name("Fuchu")
                .build();

        Station fuchuHiroshima = Station.builder()
                .code("FCH")
                .name("Fuchu")
                .build();

        assertThat(fuchuTokyo).isNotEqualTo(fuchuHiroshima);
    }

    @Test
    @DisplayName("Stations with codes differing only in case and surrounding whitespace are equal")
    void equals_ReturnsTrue_WhenCodesDifferOnlyInCaseAndSurroundingWhitespace() {
        Station firstStation = Station.builder()
                .code("TYO")
                .name("Tokyo")
                .build();

        Station secondStation = Station.builder()
                .code(" tyo ")
                .name("Ueno")
                .build();

        assertThat(firstStation)
                .isEqualTo(secondStation)
                .hasSameHashCodeAs(secondStation);
    }
}
