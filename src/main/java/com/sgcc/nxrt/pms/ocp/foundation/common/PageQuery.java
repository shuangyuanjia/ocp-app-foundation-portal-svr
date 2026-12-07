package com.sgcc.nxrt.pms.ocp.foundation.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 分页请求基类：页码从 1 开始，单页上限 200，防止恶意大分页拖垮数据库。
 */
@Data
public class PageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final int DEFAULT_PAGE_NUM = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 200;

    private Integer pageNum = DEFAULT_PAGE_NUM;

    private Integer pageSize = DEFAULT_PAGE_SIZE;

    public Integer getPageNum() {
        return pageNum == null || pageNum < 1 ? DEFAULT_PAGE_NUM : pageNum;
    }

    public Integer getPageSize() {
        if (pageSize == null || pageSize < 1) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(pageSize, MAX_PAGE_SIZE);
    }

    /** MyBatis-Plus 需要的偏移量。 */
    public long offset() {
        return (long) (getPageNum() - 1) * getPageSize();
    }
}
