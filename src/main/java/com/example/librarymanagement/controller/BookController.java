
package com.example.librarymanagement.controller;

import com.example.librarymanagement.entity.Book;
import com.example.librarymanagement.service.BookService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/books")
@RestController
public class BookController {

    @Autowired
    BookService bookService;

    // Get all books
    @GetMapping
    public List<Book> getAllBooks() {
        return bookService.getAllBooks();
    }

    // Get book by ID
    @GetMapping("/{id}")
    public Book getBookByID(@PathVariable String id) {
        return bookService.getBookByID(id);
    }

    // Update book
    @PutMapping("/{id}")
    public Book update(@PathVariable String id, @RequestBody Book book) {
        return bookService.update(id, book);
    }

    // Delete book
    @DeleteMapping("/{id}")
    public String delete(@PathVariable String id) {
        return bookService.delete(id);
    }

    // Search books by title
    @GetMapping("/search")
    public List<Book> search(
            @RequestParam(defaultValue = "") String title) {
        return bookService.search(title);
    }

    // Add book
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book add(@Valid @RequestBody Book book) {
        return bookService.addBook(book);
    }

    // Borrow book
    @PostMapping("/{id}/borrow")
    public Book borrow(
            @PathVariable String id,
            @RequestParam String member) {
        return bookService.borrow(id, member);
    }

    // Return book
    @PostMapping("/{id}/return")
    public Book giveBack(@PathVariable String id) {
        return bookService.giveBack(id);
    }
}
