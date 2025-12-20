package cn.edu.xmu.oomall.aftersale.service.state;

import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;

/**
 * 状态模式：不同售后状态的取消逻辑封装为独立状态类。
 */
public interface AftersaleState {

    /**
     * 执行取消逻辑，按状态写入不同字段并转换为已取消。
     * @param order 当前售后单
     * @param reason 取消原因
     */
    void cancel(AftersaleOrder order, String reason);

    /**
     * 当前状态是否可处理取消。
     */
    boolean supports(Integer status);
}
