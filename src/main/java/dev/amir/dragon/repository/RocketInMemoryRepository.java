package dev.amir.dragon.repository;

import dev.amir.dragon.model.Rocket;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class RocketInMemoryRepository implements RocketRepository {
    private final Map<String, Rocket> rocketById = new HashMap<>();

    @Override
    public Rocket save(Rocket rocket) {
        if (rocket.getId() == null) {
            return insert(rocket);
        }
        if (!rocketById.containsKey(rocket.getId())) {
            throw new IllegalArgumentException(String.format("Rocket with ID: %s does not exist", rocket.getId()));
        }
        return update(rocket);
    }

    @Override
    public Optional<Rocket> findById(String id) {
        Rocket rocket = rocketById.get(id);
        return rocket != null ? Optional.of(Rocket.copyOf(rocket)) : Optional.empty();
    }

    private Rocket insert(Rocket rocket) {
        String id = UUID.randomUUID().toString();
        Rocket savedRocket = Rocket.builder()
                .id(id)
                .name(rocket.getName())
                .status(rocket.getStatus())
                .build();
        rocketById.put(id, savedRocket);
        return savedRocket;
    }

    private Rocket update(Rocket rocket) {
        Rocket savedRocket = Rocket.copyOf(rocket);
        rocketById.put(savedRocket.getId(), savedRocket);
        return savedRocket;
    }
}
