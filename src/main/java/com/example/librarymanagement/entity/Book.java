package com.example.librarymanagement.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection="books")
public class Book {
    @Id
    private String id;
    @NotBlank
    private String title;
    @NotBlank
    private String author;
    private String borrowedBy;

}
