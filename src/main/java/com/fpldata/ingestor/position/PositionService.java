package com.fpldata.ingestor.position;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PositionService {

    private final PositionRepository positionRepository;

    public PositionService(PositionRepository positionRepository) {
        this.positionRepository = positionRepository;
    }

    public int getPositionId(String positionShortName) {
        Position position = positionRepository
                .findBySingularNameShortIgnoreCase(positionShortName)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Unknown position '" + positionShortName + "'. Expected GKP, DEF, MID or FWD"));

        return position.getId();
    }

    public String getPositionNameById(int positionId) {
        return positionRepository.findById(positionId)
                .map(Position::getSingularNameShort)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Unknown position id " + positionId));
    }
}
