package com.bookshelf.service;

import com.bookshelf.controller.BookRequest;
import com.bookshelf.dao.BookDao;
import com.bookshelf.exception.BookNotFoundException;
import com.bookshelf.model.Book;
import com.bookshelf.model.BookType;
import com.bookshelf.model.PageResult;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
public class BookService {

    private final BookDao bookDao;

    public BookService(BookDao bookDao) { this.bookDao = bookDao; }

    /** 改一本书。返回改完之后数据库里的真实状态 */
    public Book update(long id, BookRequest req) {
        // ① 存在性
        if (bookDao.findById(id) == null) {
            throw new BookNotFoundException(id);
        }
        // ② 纸质书没有 fileSize，传 null 把旧的清掉
        Integer fileSize = BookType.EBOOK.equals(req.getType()) ? req.getFileSize() : null;
        // ③ 改
        int rows = bookDao.update(id, req.getName(), req.getType(),
                req.getPrice(), req.getPages(), fileSize);
        if (rows == 0) {
            throw new IllegalStateException("更新 id=" + id + " 时影响 0 行，SQL 可能出错");
        }
        // ④ 回查（注意：现在它返回 Book，Controller 再包 HTTP）
        return bookDao.findById(id);
    }


        public PageResult<Book> page(String type, String keyword, int page, int size) {
        if (page < 1)  page = 1;
        if (size < 1)  size = 10;
        if (size > 100) size = 100;

        int offset = (page - 1) * size;
        long total = bookDao.countSearch(type, keyword);
        List<Book> list = bookDao.search(type, keyword, offset, size);

        return new PageResult<>(list, total, page, size);
    }

    // 返回 Book，找不到抛 404
    public Book get(long id) {
        Book book = bookDao.findById(id);
        if (book == null) throw new BookNotFoundException(id);
        return book;
    }

    // 返回 void，插入失败抛 500
    public void create(BookRequest req) {
        int rows = bookDao.insert(req.getName(), req.getType(),
                req.getPrice(), req.getPages(), req.getFileSize());
        if (rows == 0) throw new IllegalStateException("insert 影响 0 行，SQL 可能出错");
    }

    // 返回 void，删不掉（不存在）抛 404
    public void delete(long id) {
        int rows = bookDao.deleteById(id);
        if (rows == 0) throw new BookNotFoundException(id);
    }

    // page 和 update 保持返回 PageResult<Book> / Book
}

