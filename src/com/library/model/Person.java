package com.library.model;

import java.util.Objects;

public abstract class Person {

    private final String id;
    private String name;
    private String email;

    protected Person(String id, String name, String email) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.email = Objects.requireNonNull(email, "email must not be null");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    protected void setName(String name) {
        this.name = Objects.requireNonNull(name, "name must not be null");
    }

    protected void setEmail(String email) {
        this.email = Objects.requireNonNull(email, "email must not be null");
    }
}
