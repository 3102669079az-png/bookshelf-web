package com.bookshelf.controller;

import com.bookshelf.dao.BookDao;
import com.bookshelf.model.Book;
import com.bookshelf.model.BookType;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class BookController {

    private final BookDao bookDao;

    public BookController(BookDao bookDao) {
        this.bookDao = bookDao;
    }

    @GetMapping("/books")
    public List<Book> books(@RequestParam(required = false) String type) {
        if (type == null || type.isBlank()){
            return bookDao.findAll();
        }
        return bookDao.findByType(type);
    }


    @GetMapping("/books/{id}")
    public ResponseEntity<Book> bookById(@PathVariable long id) {
        Book book = bookDao.findById(id);
        if (book == null){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(book);
    }

    @PostMapping("/books")
    public ResponseEntity<Void> addBook(@Valid @RequestBody BookRequest req){
        int rows = bookDao.insert(
                req.getName(),
                req.getType(),
                req.getPrice(),
                req.getPages(),
                req.getFileSize()
        );
        if (rows == 0){
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.status(201).build();
    }

    @PutMapping ("/books/{id}")
    public ResponseEntity<Book> updatebook(@PathVariable long id,@Valid @RequestBody BookRequest req){
        //① 先判断这本书在不在
        if (bookDao.findById(id) == null){
            return ResponseEntity.notFound().build();
        }
        // ② 纸质书没有 fileSize，传 null 把数据库里旧的清掉
        Integer fileSize = BookType.EBOOK.equals(req.getType()) ? req.getFileSize() : null;
        // ③ 改
        int rows = bookDao.update(id, req.getName(), req.getType(), req.getPrice(),req.getPages(), fileSize);
        if (rows == 0){
            throw new IllegalStateException("更新 id=" + id + " 时影响 0 行,SQL 可能出错");
        }
        //System.out.println("update 影响行数 = " + rows);
        // ④ 回查，返回数据库里的真实状态
        return ResponseEntity.ok(bookDao.findById(id));
    }

    @DeleteMapping("/books/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable long id){
        int rows = bookDao.deleteById(id);
        if (rows == 0){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}