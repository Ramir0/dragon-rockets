package dev.amir.dragon.service;

import dev.amir.dragon.model.Rocket;
import dev.amir.dragon.model.RocketStatus;
import dev.amir.dragon.repository.RocketRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Service class to perform rocket operations.
 */
public class RocketService {
    private final RocketRepository rocketRepository;
    private final Map<String, String> rocketCache = new HashMap<>();

    public RocketService(RocketRepository rocketRepository) {
        this.rocketRepository = rocketRepository;
    }

    public Rocket create(String name) {
        Rocket newRocket = new Rocket();
        newRocket.setName(name);
        newRocket.setStatus(RocketStatus.ON_GROUND);
        return rocketRepository.save(newRocket);
    }

    public boolean changeStatus(String rocketId, RocketStatus newStatus) {
        Rocket existingRocket = rocketRepository.findById(rocketId)
                .orElseThrow(() -> new IllegalStateException(String.format("Rocket with ID: %s was not found", rocketId)));
        existingRocket.setStatus(newStatus);
        Rocket modifiedRocket = rocketRepository.save(existingRocket);
        return modifiedRocket != null;
    }

    public List<String> getCachedRockets() {
        return new ArrayList<>(rocketCache.values());
    }

    public void clearCache() {
        rocketCache.clear();
    }
}
