package com.bookshelf.exception;

public class BookNotFoundException extends RuntimeException{
    public BookNotFoundException(long id) {
        super("没有 id=" + id + " 的图书");
    }
}
