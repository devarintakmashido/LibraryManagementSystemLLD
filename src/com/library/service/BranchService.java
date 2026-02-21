package com.library.service;

import com.library.exception.BookNotAvailableException;
import com.library.exception.BookNotFoundException;
import com.library.exception.BranchNotFoundException;
import com.library.model.Book;
import com.library.model.Branch;
import com.library.model.enums.BookStatus;
import com.library.repository.BookRepository;
import com.library.repository.BranchRepository;

import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

public class BranchService {

    private static final Logger logger = Logger.getLogger(BranchService.class.getName());

    private final BranchRepository branchRepository;
    private final BookRepository bookRepository;

    public BranchService(BranchRepository branchRepository, BookRepository bookRepository) {
        this.branchRepository = branchRepository;
        this.bookRepository = bookRepository;
    }

    public Branch addBranch(String name, String address) {
        Branch branch = new Branch(UUID.randomUUID().toString(), name, address);
        branchRepository.save(branch);
        logger.info("Branch added: " + branch.getId());
        return branch;
    }

    public void updateBranch(String branchId, String name, String address) {
        Branch branch = getBranch(branchId);
        branch.updateDetails(name, address);
        branchRepository.save(branch);
        logger.info("Branch updated: " + branchId);
    }

    public void addBookToBranch(String branchId, String bookId) {
        Branch targetBranch = getBranch(branchId);
        Book book = getBook(bookId);

        if (book.getBranchId() != null) {
            Branch existingBranch = getBranch(book.getBranchId());
            existingBranch.removeBook(bookId);
            branchRepository.save(existingBranch);
        }

        targetBranch.addBook(bookId);
        book.setBranchId(branchId);

        branchRepository.save(targetBranch);
        bookRepository.save(book);

        logger.info("Book assigned to branch: book=" + bookId + ", branch=" + branchId);
    }

    public void transferBook(String bookId, String fromBranchId, String toBranchId) {
        Branch fromBranch = getBranch(fromBranchId);
        Branch toBranch = getBranch(toBranchId);
        Book book = getBook(bookId);

        if (book.getStatus() != BookStatus.AVAILABLE) {
            throw new BookNotAvailableException("Only available books can be transferred");
        }

        if (!fromBranch.hasBook(bookId)) {
            throw new IllegalStateException("Source branch does not contain book");
        }

        fromBranch.removeBook(bookId);
        toBranch.addBook(bookId);
        book.setBranchId(toBranchId);

        branchRepository.save(fromBranch);
        branchRepository.save(toBranch);
        bookRepository.save(book);

        logger.info("Book transferred: book=" + bookId + ", from=" + fromBranchId + ", to=" + toBranchId);
    }

    public Branch getBranch(String branchId) {
        return branchRepository.findById(branchId)
                .orElseThrow(() -> new BranchNotFoundException("Branch not found: " + branchId));
    }

    public List<Branch> getAllBranches() {
        return branchRepository.findAll();
    }

    public List<Book> getBooksInBranch(String branchId) {
        Branch branch = getBranch(branchId);
        return branch.getBookIds().stream().map(this::getBook).toList();
    }

    private Book getBook(String bookId) {
        return bookRepository.findById(bookId).orElseThrow(() -> new BookNotFoundException("Book not found: " + bookId));
    }
}
