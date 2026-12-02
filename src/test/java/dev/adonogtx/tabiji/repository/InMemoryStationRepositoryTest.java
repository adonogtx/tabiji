package dev.adonogtx.tabiji.repository;

import dev.adonogtx.tabiji.domain.Station;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InMemoryStationRepositoryTest {

    @Test
    @DisplayName("Find by code returns the station when the code exists")
    void findByCode_ReturnsStation_WhenCodeExists() {
        var tokyo = new Station("TYO", "Tokyo");
        var repository = new InMemoryStationRepository(List.of(
                tokyo,
                new Station("NAG", "Nagoya")
        ));

        var result = repository.findByCode("TYO");

        assertThat(result).hasValue(tokyo);
    }

    @Test
    @DisplayName("Find by code returns empty when the code does not exist")
    void findByCode_ReturnsEmpty_WhenCodeDoesNotExist() {
        var repository = new InMemoryStationRepository(List.of(
                new Station("NAG", "Nagoya")
        ));

        var result = repository.findByCode("GYO");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Find by code returns the station when the code is not normalized")
    void findByCode_ReturnsStation_WhenCodeIsNotNormalized() {
        var tokyo = new Station("TYO", "Tokyo");
        var repository = new InMemoryStationRepository(List.of(
                tokyo,
                new Station("NAG", "Nagoya")
        ));

        var result = repository.findByCode(" tyo ");

        assertThat(result).hasValue(tokyo);
    }

    @Test
    @DisplayName("Constructor throws IllegalArgumentException when codes are duplicated")
    void constructor_ThrowsIllegalArgumentException_WhenCodesAreDuplicated() {
        var tokyo = new Station("TYO", "Tokyo");
        var tokyoJa = new Station("tyo", "東京");

        assertThatThrownBy(() -> new InMemoryStationRepository(List.of(
                tokyo,
                tokyoJa)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Duplicate station code: TYO");
    }
}
