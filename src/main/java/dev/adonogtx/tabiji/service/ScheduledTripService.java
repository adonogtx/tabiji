package dev.adonogtx.tabiji.service;

import dev.adonogtx.tabiji.domain.DomainException;
import dev.adonogtx.tabiji.domain.ScheduledTrip;
import dev.adonogtx.tabiji.exception.ResourceNotFoundException;
import dev.adonogtx.tabiji.repository.InMemoryScheduledTripRepository;
import dev.adonogtx.tabiji.repository.InMemoryStationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScheduledTripService {

    private final InMemoryScheduledTripRepository scheduledTripRepository;
    private final InMemoryStationRepository stationRepository;

    public List<ScheduledTrip> search(String originCode, String destinationCode, LocalDate date) {
        if (date == null) {
            throw new DomainException("The field 'date' is required");
        }

        var originStation = stationRepository.findByCode(originCode)
                .orElseThrow(() -> new ResourceNotFoundException("The 'origin' station: " + originCode + " was not found"));
        var destinationStation = stationRepository.findByCode(destinationCode)
                .orElseThrow(() -> new ResourceNotFoundException("The 'destination' station: " + destinationCode + " was not found"));

        return scheduledTripRepository.findByOriginAndDestinationAndDepartureDate(originStation, destinationStation, date);
    }
}
