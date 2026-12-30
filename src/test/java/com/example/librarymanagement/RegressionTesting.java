package com.example.librarymanagement;
import com.example.librarymanagement.entity.Book;
import com.example.librarymanagement.repository.BookRepository;
import com.example.librarymanagement.service.BookService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
        import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest(properties = {
        "JWT_SECRET=ThisIsMyVeryStrongSecretKeyForJWTTesting123456789",
        "spring.mongodb.uri=mongodb://localhost:27017/library_test"
})
class LibraryManagementRegressionTest {

    @Autowired
    private BookService bookService;

    @MockitoBean
    private BookRepository bookRepository;

    private Book book;

    @BeforeEach
    void setUp() {

        book = new Book();

        book.setId("101");
        book.setTitle("Clean Code");
        book.setAuthor("Robert C. Martin");
        book.setBorrowedBy(null);
    }

    // Test 1: Add book
    @Test
    void testAddBook() {

        when(bookRepository.save(any(Book.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Book result = bookService.addBook(book);

        assertNotNull(result);
        assertEquals("Clean Code", result.getTitle());

        verify(bookRepository).save(any(Book.class));
    }

    // Test 2: Get all books
    @Test
    void testGetAllBooks() {

        when(bookRepository.findAll())
                .thenReturn(List.of(book));

        List<Book> result = bookService.getAllBooks();

        assertEquals(1, result.size());
        assertEquals("Clean Code", result.get(0).getTitle());
    }

    // Test 3: Search books
    @Test
    void testSearchBook() {

        when(bookRepository.findByTitleContainingIgnoreCase("Clean"))
                .thenReturn(List.of(book));

        List<Book> result = bookService.search("Clean");

        assertFalse(result.isEmpty());
        assertEquals("Clean Code", result.get(0).getTitle());
    }

    // Test 4: Borrow book
    @Test
    void testBorrowBook() {

        when(bookRepository.findById("101"))
                .thenReturn(Optional.of(book));

        when(bookRepository.save(any(Book.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Book result = bookService.borrow("101", "Asha");

        assertEquals("Asha", result.getBorrowedBy());
    }

    // Test 5: Return book
    @Test
    void testReturnBook() {

        book.setBorrowedBy("Asha");

        when(bookRepository.findById("101"))
                .thenReturn(Optional.of(book));

        when(bookRepository.save(any(Book.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Book result = bookService.giveBack("101");

        assertNull(result.getBorrowedBy());
    }
}
