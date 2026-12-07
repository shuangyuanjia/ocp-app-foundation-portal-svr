package com.sgcc.nxrt.pms.ocp.foundation.portal.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sgcc.nxrt.pms.ocp.foundation.portal.entity.PortalItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 门户示例 Mapper：简单 CRUD 走 BaseMapper，带业务语义的分页查询写 XML。
 *
 * <p>XML 位于 {@code resources/mapper/portal/PortalItemMapper.xml}，分页由 MyBatis-Plus 插件完成。</p>
 */
@Mapper
public interface PortalItemMapper extends BaseMapper<PortalItem> {

    /**
     * 按名称、状态分页查询（XML 实现）。
     */
    Page<PortalItem> selectPageByCondition(Page<PortalItem> page,
                                           @Param("name") String name,
                                           @Param("status") String status);
}
