package com.example.librarymanagement.service;

import com.example.librarymanagement.entity.Book;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface BookService {
    List<Book> getAllBooks();
    Book getBookByID(String id);
    Book update(String id,Book book);
    String delete(String id);
    List<Book> search(String title);
    Book addBook(Book book);
    Book borrow(String id,String member);
    Book giveBack(String id);

}
