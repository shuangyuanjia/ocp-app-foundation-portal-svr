package com.sgcc.nxrt.pms.ocp.foundation.portal.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 门户示例保存参数：入参统一用 DTO + Bean Validation，不直接接收实体。
 */
@Data
public class PortalItemSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 为空表示新增，非空表示修改。 */
    private String id;

    @NotBlank(message = "名称不能为空")
    @Size(max = 100, message = "名称不能超过100个字符")
    private String name;

    @Pattern(regexp = "^[01]$", message = "状态只能为1（启用）或0（停用）")
    private String status = "1";
}
