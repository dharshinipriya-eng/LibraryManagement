package com.example.librarymanagement.service;

import com.example.librarymanagement.entity.Book;
import com.example.librarymanagement.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class BookServiceImpl implements BookService{
    @Autowired
    BookRepository bookRepository;
    @Override
    public List<Book> search(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title);
    }

    @Override
    public Book addBook(Book book) {
        book.setId(null);
        book.setBorrowedBy(null);

        return bookRepository.save(book);
    }

    @Override
    public Book borrow(String id, String member) {

            // Find book by ID
            Book book = bookRepository.findById(id)
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Book not found"
                            )
                    );

            // Validate member name
            if (member == null || member.isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Member name cannot be blank"
                );
            }

            // Check book availability
            if (book.getBorrowedBy() != null) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Book is already borrowed"
                );
            }

            // Assign member
            book.setBorrowedBy(member);

            return bookRepository.save(book);
        }

    @Override
    public Book giveBack(String id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Book not found"
                        )
                );

        // Check whether book is borrowed
        if (book.getBorrowedBy() == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Book is not borrowed"
            );
        }

        // Make book available
        book.setBorrowedBy(null);

        return bookRepository.save(book);
    }
    }
