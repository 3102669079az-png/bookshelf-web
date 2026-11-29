package com.bookshelf.model;

/**
 * 图书类型常量。
 * 数据库里存的是这两个字符串，Java 里也只认这两个。
 * 任何地方要用，都引用这里，不要手打 "EBOOK"。
 */
public final class BookType {

    public static final String PAPER = "PAPER";
    public static final String EBOOK = "EBOOK";

    private BookType() {
    }
}