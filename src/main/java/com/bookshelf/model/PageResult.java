package com.bookshelf.model;

import java.util.List;

/**
 * 分页结果信封。
 * JSON 会变成：{ "list": [...], "total": 109, "page": 1, "size": 10, "totalPages": 11 }
 */
public class PageResult<T> {

    private final List<T> list;
    private final long total;
    private final int page;
    private final int size;

    public PageResult(List<T> list, long total, int page, int size) {
        this.list = list;
        this.total = total;
        this.page = page;
        this.size = size;
    }

    public List<T> getList() {
        return list;
    }

    public long getTotal() {
        return total;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    /** 自己算出来的，不存字段 —— (总数 + 每页 - 1) / 每页 就是向上取整 */
    public int getTotalPages() {
        if (size <= 0) {
            return 0;
        }
        return (int) ((total + size - 1) / size);
    }
}
