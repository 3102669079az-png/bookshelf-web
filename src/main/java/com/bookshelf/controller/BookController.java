package com.bookshelf.controller;

import com.bookshelf.model.Book;
import com.bookshelf.model.PageResult;
import com.bookshelf.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/books")
    public PageResult<Book> books(@RequestParam(required = false) String type,
                                  @RequestParam(required = false) String keyword,
                                  @RequestParam(defaultValue = "1")  int page,
                                  @RequestParam(defaultValue = "10") int size) {
        return bookService.page(type, keyword, page, size);
    }


    @GetMapping("/books/{id}")
    public ResponseEntity<Book> bookById(@PathVariable long id) {
        return ResponseEntity.ok(bookService.get(id));
    }
    @PostMapping("/books")
    public ResponseEntity<Void> addBook(@Valid @RequestBody BookRequest req) {
        bookService.create(req);
        return ResponseEntity.status(201).build();
        }

    @PutMapping ("/books/{id}")
    public ResponseEntity<Book> updatebook(@PathVariable long id,@Valid @RequestBody BookRequest req){
        return ResponseEntity.ok(bookService.update(id, req));
    }

    @DeleteMapping("/books/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable long id) {
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }
}