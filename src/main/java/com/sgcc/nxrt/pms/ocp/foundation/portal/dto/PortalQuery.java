package com.sgcc.nxrt.pms.ocp.foundation.portal.dto;

import com.sgcc.nxrt.pms.ocp.foundation.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 门户示例分页查询条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PortalQuery extends PageQuery {

    /** 名称，模糊匹配。 */
    private String name;

    /** 状态：1 启用 / 0 停用，空表示全部。 */
    private String status;
}
