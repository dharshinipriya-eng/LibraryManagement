
package com.example.librarymanagement.controller;

import com.example.librarymanagement.configuration.JwtService;
import com.example.librarymanagement.entity.Book;
import com.example.librarymanagement.service.BookService;
import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;

import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import org.springframework.context.annotation.Import;
import com.example.librarymanagement.configuration.SecurityConfiguration;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@WebMvcTest(BookController.class)
@Import(SecurityConfiguration.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private JwtService jwtService;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private BookService bookService;

    private Book createBook() {

        Book book = new Book();

        book.setId("101");
        book.setTitle("Clean Code");
        book.setAuthor("Robert C. Martin");
        book.setBorrowedBy(null);

        return book;
    }

    // 1. Get all books
    @Test
    void testGetAllBooks() throws Exception {

        when(bookService.getAllBooks())
                .thenReturn(List.of(createBook()));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Clean Code"))
                .andExpect(jsonPath("$[0].author").value("Robert C. Martin"));

        verify(bookService).getAllBooks();
    }

    // 2. Get book by ID
    @Test
    void testGetBookById() throws Exception {

        when(bookService.getBookByID("101"))
                .thenReturn(createBook());

        mockMvc.perform(get("/api/books/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Clean Code"));

        verify(bookService).getBookByID("101");
    }

    // 3. Add book
    @Test
    void testAddBook() throws Exception {

        Book book = createBook();

        when(bookService.addBook(any(Book.class)))
                .thenReturn(book);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(book)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Clean Code"));

        verify(bookService).addBook(any(Book.class));
    }

    // 4. Update book
    @Test
    void testUpdateBook() throws Exception {

        Book book = createBook();

        when(bookService.update(eq("101"), any(Book.class)))
                .thenReturn(book);

        mockMvc.perform(put("/api/books/101")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(book)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Clean Code"));

        verify(bookService).update(eq("101"), any(Book.class));
    }

    // 5. Delete book
    @Test
    void testDeleteBook() throws Exception {

        when(bookService.delete("101"))
                .thenReturn("Book deleted Successfully");

        mockMvc.perform(delete("/api/books/101"))
                .andExpect(status().isOk())
                .andExpect(content().string("Book deleted Successfully"));

        verify(bookService).delete("101");
    }

    // 6. Search books
    @Test
    void testSearchBooks() throws Exception {

        when(bookService.search("Clean"))
                .thenReturn(List.of(createBook()));

        mockMvc.perform(get("/api/books/search")
                        .param("title", "Clean"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Clean Code"));

        verify(bookService).search("Clean");
    }

    // 7. Borrow book
    @Test
    void testBorrowBook() throws Exception {

        Book book = createBook();
        book.setBorrowedBy("Asha");

        when(bookService.borrow("101", "Asha"))
                .thenReturn(book);

        mockMvc.perform(post("/api/books/101/borrow")
                        .param("member", "Asha"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.borrowedBy").value("Asha"));

        verify(bookService).borrow("101", "Asha");
    }

    // 8. Return book
    @Test
    void testReturnBook() throws Exception {

        Book book = createBook();

        when(bookService.giveBack("101"))
                .thenReturn(book);

        mockMvc.perform(post("/api/books/101/return"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Clean Code"));

        verify(bookService).giveBack("101");
    }
}
