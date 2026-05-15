package dev.amir.dragon.service;

import dev.amir.dragon.exception.ResourceNotFoundException;
import dev.amir.dragon.model.Rocket;
import dev.amir.dragon.model.RocketStatus;
import dev.amir.dragon.repository.RocketRepository;

public class RocketService {
    private final RocketRepository rocketRepository;

    public RocketService(RocketRepository rocketRepository) {
        this.rocketRepository = rocketRepository;
    }

    public Rocket create(String name) {
        Rocket newRocket = Rocket.builder()
                .name(name)
                .status(RocketStatus.ON_GROUND)
                .build();
        return rocketRepository.save(newRocket);
    }

    public Rocket changeStatus(String rocketId, RocketStatus newStatus) {
        Rocket existingRocket = rocketRepository.findById(rocketId)
                .orElseThrow(() -> new ResourceNotFoundException("Rocket", rocketId));
        return rocketRepository.save(existingRocket.toBuilder().status(newStatus).build());
    }
}
