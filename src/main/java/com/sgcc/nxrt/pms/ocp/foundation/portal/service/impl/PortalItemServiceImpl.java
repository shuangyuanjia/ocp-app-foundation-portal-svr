package com.sgcc.nxrt.pms.ocp.foundation.portal.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sgcc.nxrt.pms.ocp.foundation.common.PageResult;
import com.sgcc.nxrt.pms.ocp.foundation.portal.dto.PortalItemSaveDTO;
import com.sgcc.nxrt.pms.ocp.foundation.portal.dto.PortalQuery;
import com.sgcc.nxrt.pms.ocp.foundation.portal.entity.PortalItem;
import com.sgcc.nxrt.pms.ocp.foundation.portal.mapper.PortalItemMapper;
import com.sgcc.nxrt.pms.ocp.foundation.portal.service.PortalItemService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

/**
 * 门户示例业务实现：演示分页下推、审计字段、逻辑删除与事务边界。
 *
 * <p>本服务不获取登录人信息，审计字段统一记为 system；后续如有统一身份，只需在服务层替换来源。</p>
 */
@Slf4j
@Service
public class PortalItemServiceImpl implements PortalItemService {

    private static final String SYSTEM_USER_ID = "system";
    private static final String SYSTEM_USER_NAME = "系统";

    private final PortalItemMapper portalItemMapper;

    public PortalItemServiceImpl(PortalItemMapper portalItemMapper) {
        this.portalItemMapper = portalItemMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<PortalItem> page(PortalQuery query) {
        PortalQuery condition = query == null ? new PortalQuery() : query;
        Page<PortalItem> page = new Page<>(condition.getPageNum(), condition.getPageSize());
        Page<PortalItem> result = portalItemMapper.selectPageByCondition(page, condition.getName(), condition.getStatus());
        return PageResult.of(result.getTotal(), result.getRecords(), condition.getPageNum(), condition.getPageSize());
    }

    @Override
    @Transactional(readOnly = true)
    public PortalItem detail(String id) {
        if (!StringUtils.hasText(id)) {
            throw new IllegalArgumentException("id不能为空");
        }
        PortalItem item = portalItemMapper.selectById(id);
        if (item == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "记录不存在或已删除");
        }
        return item;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String save(PortalItemSaveDTO dto) {
        LocalDateTime now = LocalDateTime.now();
        String status = StringUtils.hasText(dto.getStatus()) ? dto.getStatus() : "1";

        if (!StringUtils.hasText(dto.getId())) {
            PortalItem item = new PortalItem();
            item.setId(IdUtil.fastSimpleUUID());
            item.setName(dto.getName().trim());
            item.setStatus(status);
            item.setCreatorId(SYSTEM_USER_ID);
            item.setCreatorName(SYSTEM_USER_NAME);
            item.setModifierId(SYSTEM_USER_ID);
            item.setModifierName(SYSTEM_USER_NAME);
            item.setCreateTime(now);
            item.setModifyTime(now);
            item.setDeletedFlag("0");
            portalItemMapper.insert(item);
            log.info("新建门户记录: id={}", item.getId());
            return item.getId();
        }

        PortalItem exists = detail(dto.getId());
        exists.setName(dto.getName().trim());
        exists.setStatus(status);
        exists.setModifierId(SYSTEM_USER_ID);
        exists.setModifierName(SYSTEM_USER_NAME);
        exists.setModifyTime(now);
        portalItemMapper.updateById(exists);
        log.info("修改门户记录: id={}", exists.getId());
        return exists.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(String id) {
        PortalItem exists = detail(id);
        exists.setModifierId(SYSTEM_USER_ID);
        exists.setModifierName(SYSTEM_USER_NAME);
        exists.setModifyTime(LocalDateTime.now());
        portalItemMapper.updateById(exists);
        portalItemMapper.deleteById(id);
        log.info("删除门户记录: id={}", id);
    }
}
