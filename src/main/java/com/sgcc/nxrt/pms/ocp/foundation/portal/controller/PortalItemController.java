package com.sgcc.nxrt.pms.ocp.foundation.portal.controller;

import com.sgcc.nxrt.pms.ocp.foundation.common.PageResult;
import com.sgcc.nxrt.pms.ocp.foundation.common.Result;
import com.sgcc.nxrt.pms.ocp.foundation.portal.dto.PortalItemSaveDTO;
import com.sgcc.nxrt.pms.ocp.foundation.portal.dto.PortalQuery;
import com.sgcc.nxrt.pms.ocp.foundation.portal.entity.PortalItem;
import com.sgcc.nxrt.pms.ocp.foundation.portal.service.PortalItemService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 门户示例接口：演示 Controller → Service → Mapper 分层与统一响应。
 *
 * <p>约定：查询与写操作统一用 POST + JSON body；本服务不获取登录人信息。</p>
 */
@Slf4j
@RestController
@RequestMapping("/api/portal")
public class PortalItemController {

    private final PortalItemService portalItemService;

    public PortalItemController(PortalItemService portalItemService) {
        this.portalItemService = portalItemService;
    }

    @PostMapping("/page")
    public Result<PageResult<PortalItem>> page(@RequestBody(required = false) PortalQuery query) {
        return Result.success(portalItemService.page(query));
    }

    @PostMapping("/{id}")
    public Result<PortalItem> detail(@PathVariable String id) {
        return Result.success(portalItemService.detail(id));
    }

    @PostMapping
    public Result<String> save(@Valid @RequestBody PortalItemSaveDTO dto) {
        return Result.success(portalItemService.save(dto));
    }

    @PostMapping("/{id}/delete")
    public Result<Void> delete(@PathVariable String id) {
        portalItemService.delete(id);
        return Result.success();
    }
}
