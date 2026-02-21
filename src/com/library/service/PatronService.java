package com.library.service;

import com.library.exception.PatronNotFoundException;
import com.library.model.Patron;
import com.library.model.Transaction;
import com.library.repository.PatronRepository;

import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

public class PatronService {

    private static final Logger logger = Logger.getLogger(PatronService.class.getName());

    private final PatronRepository repository;

    public PatronService(PatronRepository repository) {
        this.repository = repository;
    }

    public Patron addPatron(String name, String email) {
        Patron patron = new Patron(UUID.randomUUID().toString(), name, email);
        repository.save(patron);
        logger.info("Patron added: " + patron.getId());
        return patron;
    }

    public void updatePatron(String patronId, String name, String email) {
        Patron patron = getPatron(patronId);
        patron.updateProfile(name, email);
        repository.save(patron);
        logger.info("Patron updated: " + patronId);
    }

    public void addPreferredAuthor(String patronId, String author) {
        Patron patron = getPatron(patronId);
        patron.addPreferredAuthor(author);
        repository.save(patron);
        logger.info("Preferred author added for patron: " + patronId);
    }

    public Patron getPatron(String id) {
        return repository.findById(id).orElseThrow(() -> new PatronNotFoundException("Patron not found: " + id));
    }

    public List<Patron> getAllPatrons() {
        return repository.findAll();
    }

    public List<Transaction> getBorrowingHistory(String patronId) {
        return getPatron(patronId).getBorrowingHistory();
    }
}
