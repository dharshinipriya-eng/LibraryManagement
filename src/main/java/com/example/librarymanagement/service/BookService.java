package com.example.librarymanagement.service;

import com.example.librarymanagement.entity.Book;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface BookService {
    List<Book> search(String title);
    Book addBook(Book book);
    Book borrow(String id,String member);
    Book giveBack(String id);
}
