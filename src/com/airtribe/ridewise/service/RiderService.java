package com.airtribe.ridewise.service;

import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.util.IdGenerator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class RiderService {

    private final Map<String, Rider> riders = new HashMap<>();

    public Rider registerRider(String name, double x, double y) {
        String id = IdGenerator.generateId();
        Rider rider = new Rider(id, name, new Location(x, y));
        riders.put(id, rider);
        return rider;
    }

    public Optional<Rider> getRiderById(String id) {
        return Optional.ofNullable(riders.get(id));
    }

    public List<Rider> getAllRiders() {
        return new ArrayList<>(riders.values());
    }
}
