package cn.edu.xmu.oomall.aftersale.controller.dto;

import lombok.Data;

@Data
public class ReceiveDto {
    /**
     * 是否验收通过，true=符合退货要求，false=不符合。
     */
    private Boolean qualified;

    /**
     * 商家记录的货物状态描述。
     */
    private String goodsStatus;

    /**
     * 商家给出的检查结论或拒绝原因。
     */
    private String conclusion;
}
