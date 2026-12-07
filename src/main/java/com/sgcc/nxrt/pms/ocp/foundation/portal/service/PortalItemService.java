package com.sgcc.nxrt.pms.ocp.foundation.portal.service;

import com.sgcc.nxrt.pms.ocp.foundation.common.PageResult;
import com.sgcc.nxrt.pms.ocp.foundation.portal.dto.PortalItemSaveDTO;
import com.sgcc.nxrt.pms.ocp.foundation.portal.dto.PortalQuery;
import com.sgcc.nxrt.pms.ocp.foundation.portal.entity.PortalItem;

/**
 * 门户示例业务接口。
 */
public interface PortalItemService {

    PageResult<PortalItem> page(PortalQuery query);

    PortalItem detail(String id);

    /** 新增或修改，返回主键。 */
    String save(PortalItemSaveDTO dto);

    void delete(String id);
}
