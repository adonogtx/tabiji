package dev.adonogtx.tabiji.repository;

import dev.adonogtx.tabiji.domain.Station;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryStationRepository {
    private final Map<String, Station> stations = new HashMap<>();

    public InMemoryStationRepository(Collection<Station> initialStations) {

        for (Station station : initialStations) {
            Station previous = stations.put(station.getCode(), station);
            if (previous != null) {
                throw new IllegalArgumentException("Duplicate station code: " + station.getCode());
            }
        }

    }

    public Optional<Station> findByCode(String code) {
        var normalizedCode = Station.normalizeCode(code);
        var result = stations.get(normalizedCode);
        return Optional.ofNullable(result);
    }
}
