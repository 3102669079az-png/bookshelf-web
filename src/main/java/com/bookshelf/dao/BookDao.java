package com.bookshelf.dao;

import com.bookshelf.model.Book;
import com.bookshelf.model.BookType;
import com.bookshelf.model.EBook;
import com.bookshelf.model.PaperBook;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class BookDao {

    private final JdbcTemplate jdbc;

    public BookDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Book> findAll() {
        String sql = "SELECT id, name, type, price, pages, file_size FROM book ORDER BY id";
        return jdbc.query(sql, (rs, rowNum) -> toBook(rs));
    }

    private Book toBook(ResultSet rs) throws SQLException {
        String type = rs.getString("type");
        Book book;
        if (BookType.EBOOK.equals(type)) {
            book = new EBook(rs.getString("name"),
                    rs.getBigDecimal("price"),
                    rs.getInt("pages"),
                    rs.getInt("file_size"));
        } else {
            book = new PaperBook(rs.getString("name"),
                    rs.getBigDecimal("price"),
                    rs.getInt("pages"));
        }
        book.setId(rs.getLong("id"));
        return book;
    }

    public Book findById(long id){
        String sql = "SELECT id, name, type, price, pages, file_size FROM book WHERE id = ?";
        List<Book> list = jdbc.query(sql,(rs, rowNum) -> toBook(rs), id);
        return list.isEmpty() ? null : list.get(0);

    }

    public List<Book> findByType(String type) {
        String sql = "SELECT id, name, type, price, pages, file_size FROM book WHERE type = ? ORDER BY id";
        return jdbc.query(sql, (rs, rowNum) -> toBook(rs), type);
    }
    public int insert(String name, String type, BigDecimal price,int pages,Integer fileSize){
        String sql = "INSERT INTO book (name, type, price, pages, file_size) VALUES (?, ?, ?, ?, ?)";
        return jdbc.update(sql,name,type,price,pages,fileSize);
    }

    public int update(long id, String name, String type, BigDecimal price, int pages, Integer fileSize){
        String sql = "UPDATE book SET name = ?, type = ?, price = ?, pages = ?, file_size = ? WHERE id = ?";
        return jdbc.update(sql, name, type, price, pages, fileSize, id);
    }

    public int deleteById(long id){
        return jdbc.update("DELETE FROM book WHERE id = ?", id);
    }

    // ===== 分页 + 筛选 =====

    private static final String COLS = "id, name, type, price, pages, file_size";

    /**
     * 按条件取一页。type 和 keyword 都可以为 null，用 WHERE 1 = 1 起头，
     * 后面每个条件都能直接 AND 上去，不用判断"我是不是第一个条件"。
     */
    public List<Book> search(String type, String keyword, int offset, int size) {
        StringBuilder sql = new StringBuilder("SELECT " + COLS + " FROM book WHERE 1 = 1");
        List<Object> args = new ArrayList<>();
        appendConditions(sql, args, type, keyword);
        sql.append(" ORDER BY id LIMIT ? OFFSET ?");
        args.add(size);
        args.add(offset);
        return jdbc.query(sql.toString(), (rs, rowNum) -> toBook(rs), args.toArray());
    }

    /** 和 search 用完全相同的条件，否则 total 和列表会对不上 */
    public long countSearch(String type, String keyword) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM book WHERE 1 = 1");
        List<Object> args = new ArrayList<>();
        appendConditions(sql, args, type, keyword);
        Long n = jdbc.queryForObject(sql.toString(), Long.class, args.toArray());
        return n == null ? 0 : n;
    }

    /** 只负责往 SQL 里拼条件，值一律走 ? 占位符 */
    private void appendConditions(StringBuilder sql, List<Object> args, String type, String keyword) {
        if (type != null && !type.isBlank()) {
            sql.append(" AND type = ?");
            args.add(type);
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND name LIKE ?");
            args.add("%" + keyword + "%");        // 通配符拼在参数里，不拼进 SQL
        }
    }
}
