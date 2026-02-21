package com.library.repository;

import com.library.model.Branch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BranchRepository {

    private final Map<String, Branch> branches = new HashMap<>();

    public void save(Branch branch) {
        branches.put(branch.getId(), branch);
    }

    public Optional<Branch> findById(String id) {
        return Optional.ofNullable(branches.get(id));
    }

    public List<Branch> findAll() {
        return new ArrayList<>(branches.values());
    }
}
