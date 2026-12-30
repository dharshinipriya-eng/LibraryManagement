package com.example.librarymanagement.service;
import com.example.librarymanagement.entity.Book;
import com.example.librarymanagement.repository.BookRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
        import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookServiceImpl bookService;

    private Book book;

    @BeforeEach
    void setUp() {
        book = new Book();
        book.setId("101");
        book.setTitle("Clean Code");
        book.setAuthor("Robert C. Martin");
        book.setBorrowedBy(null);
    }

    // 1. Get all books
    @Test
    void testGetAllBooks() {

        List<Book> books = Arrays.asList(book);

        when(bookRepository.findAll()).thenReturn(books);

        List<Book> result = bookService.getAllBooks();

        assertEquals(1, result.size());
        assertEquals("Clean Code", result.get(0).getTitle());

        verify(bookRepository).findAll();
    }

    // 2. Get book by ID
    @Test
    void testGetBookByID() {

        when(bookRepository.findById("101"))
                .thenReturn(Optional.of(book));

        Book result = bookService.getBookByID("101");

        assertNotNull(result);
        assertEquals("Clean Code", result.getTitle());

        verify(bookRepository).findById("101");
    }

    // 3. Get book by invalid ID
    @Test
    void testGetBookByInvalidID() {

        when(bookRepository.findById("999"))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> bookService.getBookByID("999")
        );

        assertEquals("Id not exists", exception.getMessage());
    }

    // 4. Add book
    @Test
    void testAddBook() {

        Book newBook = new Book();
        newBook.setId("999");
        newBook.setTitle("Java Programming");
        newBook.setAuthor("James Gosling");
        newBook.setBorrowedBy("Asha");

        when(bookRepository.save(any(Book.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Book result = bookService.addBook(newBook);

        assertNotNull(result);
        assertNull(result.getId());
        assertNull(result.getBorrowedBy());
        assertEquals("Java Programming", result.getTitle());

        verify(bookRepository).save(newBook);
    }

    // 5. Update book
    @Test
    void testUpdateBook() {

        Book updatedBook = new Book();
        updatedBook.setTitle("Effective Java");
        updatedBook.setAuthor("Joshua Bloch");
        updatedBook.setBorrowedBy("Asha");

        when(bookRepository.findById("101"))
                .thenReturn(Optional.of(book));

        when(bookRepository.save(any(Book.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Book result = bookService.update("101", updatedBook);

        assertEquals("Effective Java", result.getTitle());
        assertEquals("Joshua Bloch", result.getAuthor());
        assertEquals("Asha", result.getBorrowedBy());

        verify(bookRepository).findById("101");
        verify(bookRepository).save(book);
    }

    // 6. Delete book
    @Test
    void testDeleteBook() {

        when(bookRepository.findById("101"))
                .thenReturn(Optional.of(book));

        String result = bookService.delete("101");

        assertEquals("Book deleted Successfully", result);

        verify(bookRepository).delete(book);
    }

    // 7. Cannot delete borrowed book
    @Test
    void testDeleteBorrowedBook() {

        book.setBorrowedBy("Asha");

        when(bookRepository.findById("101"))
                .thenReturn(Optional.of(book));

        assertThrows(
                ResponseStatusException.class,
                () -> bookService.delete("101")
        );

        verify(bookRepository, never()).delete(any(Book.class));
    }

    // 8. Search books
    @Test
    void testSearchBooks() {

        List<Book> books = Arrays.asList(book);

        when(bookRepository.findByTitleContainingIgnoreCase("Clean"))
                .thenReturn(books);

        List<Book> result = bookService.search("Clean");

        assertEquals(1, result.size());
        assertEquals("Clean Code", result.get(0).getTitle());

        verify(bookRepository)
                .findByTitleContainingIgnoreCase("Clean");
    }

    // 9. Borrow book
    @Test
    void testBorrowBook() {

        when(bookRepository.findById("101"))
                .thenReturn(Optional.of(book));

        when(bookRepository.save(any(Book.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Book result = bookService.borrow("101", "Asha");

        assertEquals("Asha", result.getBorrowedBy());

        verify(bookRepository).save(book);
    }

    // 10. Borrow already borrowed book
    @Test
    void testBorrowAlreadyBorrowedBook() {

        book.setBorrowedBy("Ravi");

        when(bookRepository.findById("101"))
                .thenReturn(Optional.of(book));

        assertThrows(
                ResponseStatusException.class,
                () -> bookService.borrow("101", "Asha")
        );

        verify(bookRepository, never()).save(any(Book.class));
    }

    // 11. Borrow with blank member name
    @Test
    void testBorrowWithBlankMember() {

        when(bookRepository.findById("101"))
                .thenReturn(Optional.of(book));

        assertThrows(
                ResponseStatusException.class,
                () -> bookService.borrow("101", " ")
        );

        verify(bookRepository, never()).save(any(Book.class));
    }

    // 12. Return borrowed book
    @Test
    void testGiveBackBook() {

        book.setBorrowedBy("Asha");

        when(bookRepository.findById("101"))
                .thenReturn(Optional.of(book));

        when(bookRepository.save(any(Book.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Book result = bookService.giveBack("101");

        assertNull(result.getBorrowedBy());

        verify(bookRepository).save(book);
    }

    // 13. Return a book that is not borrowed
    @Test
    void testGiveBackNotBorrowedBook() {

        book.setBorrowedBy(null);

        when(bookRepository.findById("101"))
                .thenReturn(Optional.of(book));

        assertThrows(
                ResponseStatusException.class,
                () -> bookService.giveBack("101")
        );

        verify(bookRepository, never()).save(any(Book.class));
    }
}
