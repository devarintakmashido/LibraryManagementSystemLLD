package com.library.repository;

import com.library.model.Patron;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PatronRepository {

    private final Map<String, Patron> patrons = new HashMap<>();

    public void save(Patron patron) {
        patrons.put(patron.getId(), patron);
    }

    public Optional<Patron> findById(String id) {
        return Optional.ofNullable(patrons.get(id));
    }

    public List<Patron> findAll() {
        return new ArrayList<>(patrons.values());
    }
}
