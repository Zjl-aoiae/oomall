package cn.edu.xmu.oomall.aftersale.service.strategies;

import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import cn.edu.xmu.oomall.aftersale.service.CancelOperator;

/**
 * 新增：售后取消状态策略接口，按售后单当前状态分发处理逻辑。
 */
public interface AftersaleCancelStrategy {

    /**
     * 新增：判断当前策略是否支持该售后单的状态。
     */
    boolean supports(Integer status);

    /**
     * 新增：执行取消逻辑。
     */
    void execute(AftersaleOrder aftersaleOrder, String reason, CancelOperator operator);
}
