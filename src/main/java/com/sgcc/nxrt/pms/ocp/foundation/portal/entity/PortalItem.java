package com.sgcc.nxrt.pms.ocp.foundation.portal.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 门户示例实体：演示表结构、审计字段与逻辑删除约定，可直接删除后按同样风格新建业务实体。
 */
@Data
@TableName("portal_item")
public class PortalItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键由应用生成（IdType.INPUT），与现有服务保持一致。 */
    @TableId(type = IdType.INPUT)
    private String id;

    private String name;

    /** 1 启用 / 0 停用。 */
    private String status;

    private String creatorId;
    private String creatorName;
    private String modifierId;
    private String modifierName;

    private LocalDateTime createTime;
    private LocalDateTime modifyTime;

    /** 逻辑删除：0 正常 / 1 删除。 */
    @TableLogic
    private String deletedFlag;
}
