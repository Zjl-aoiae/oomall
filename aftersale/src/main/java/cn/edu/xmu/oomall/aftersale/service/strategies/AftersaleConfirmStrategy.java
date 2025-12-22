package cn.edu.xmu.oomall.aftersale.service.strategies;

import cn.edu.xmu.oomall.aftersale.controller.dto.ConfirmDto;
import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import cn.edu.xmu.oomall.aftersale.controller.dto.Confirm;

public interface AftersaleConfirmStrategy {
    /**
     * 判断是否支持该确认类型
     */
    boolean supports(Confirm confirm);

    /**
     * 执行确认逻辑
     */
    void execute(AftersaleOrder aftersaleOrder, ConfirmDto dto);
}