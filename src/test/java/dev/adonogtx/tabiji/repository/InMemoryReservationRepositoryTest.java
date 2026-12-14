
package dev.adonogtx.tabiji.repository;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class InMemoryReservationRepositoryTest {

    InMemoryReservationRepository repository = new InMemoryReservationRepository();

    @Test
    @DisplayName("NextId returns different ids when called twice")
    void nextId_ReturnsDifferentIds_WhenCalledTwice() {
        Long firstId = repository.nextId();
        Long secondId = repository.nextId();

        Assertions.assertThat(firstId).isEqualTo(1L);
        Assertions.assertThat(secondId).isEqualTo(2L);
    }
}
