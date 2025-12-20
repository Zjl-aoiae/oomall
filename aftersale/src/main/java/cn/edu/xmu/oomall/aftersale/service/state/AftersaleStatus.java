package cn.edu.xmu.oomall.aftersale.service.state;

/**
 * 售后状态常量：与状态图保持一致，避免魔法数字散落各处。
 */
public final class AftersaleStatus {
    private AftersaleStatus() {
    }

    // 0-3 为中间态，可视业务选择允许流转
    public static final int NEW = 0;             // 待审核
    public static final int REFUND_PENDING = 1;  // 待退款
    public static final int RETURN_PENDING = 2;  // 待退货
    public static final int SERVICE_PENDING = 3; // 待服务
    public static final int REJECTED = 4;        // 已拒绝
    public static final int FINISHED = 5;        // 已完成
    public static final int CANCELED = 6;        // 已取消

    // 是否可取消：待审核/待退款/待退货/待服务
    public static boolean isCancelable(Integer status) {
        if (status == null) {
            return false;
        }
        return status == NEW || status == REFUND_PENDING || status == RETURN_PENDING || status == SERVICE_PENDING;
    }
}
