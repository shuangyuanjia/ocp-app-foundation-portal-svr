package com.sgcc.nxrt.pms.ocp.foundation.common;

import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 分页响应：{@code total/records/pageNum/pageSize/pages}。
 */
@Data
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private long total;
    private List<T> records;
    private long pageNum;
    private long pageSize;
    private long pages;

    public static <T> PageResult<T> of(long total, List<T> records, long pageNum, long pageSize) {
        PageResult<T> result = new PageResult<>();
        result.setTotal(total);
        result.setRecords(records == null ? Collections.emptyList() : records);
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        result.setPages(pageSize <= 0 ? 0 : (total + pageSize - 1) / pageSize);
        return result;
    }

    public static <T> PageResult<T> empty(PageQuery query) {
        return of(0L, Collections.emptyList(), query.getPageNum(), query.getPageSize());
    }
}
