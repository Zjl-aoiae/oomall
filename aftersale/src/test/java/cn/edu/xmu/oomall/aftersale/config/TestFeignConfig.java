package cn.edu.xmu.oomall.aftersale.config;

import cn.edu.xmu.oomall.aftersale.infrastructure.openfeign.OrderClient;
import cn.edu.xmu.oomall.aftersale.infrastructure.openfeign.ServiceClient;
import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Test-only configuration to provide Mockito mocks for OpenFeign clients.
 */
@Configuration
@Profile("test")
public class TestFeignConfig {

    @Bean
    public OrderClient orderClient() {
        OrderClient mock = Mockito.mock(OrderClient.class);
        // 默认返回一个存在的订单明细，避免测试中 NPE
        cn.edu.xmu.oomall.aftersale.infrastructure.openfeign.po.OrderItemPo sample =
            new cn.edu.xmu.oomall.aftersale.infrastructure.openfeign.po.OrderItemPo(
                1L, 1L, 1L, 2, 100L, 0L, 0L, "item", null, null, (byte)0, 1L, 2L
            );
        cn.edu.xmu.javaee.core.model.InternalReturnObject<cn.edu.xmu.oomall.aftersale.infrastructure.openfeign.po.OrderItemPo> itemRo =
            new cn.edu.xmu.javaee.core.model.InternalReturnObject<>(sample);
        Mockito.when(mock.getOrderItemById(Mockito.anyLong())).thenReturn(itemRo);

        java.util.List<cn.edu.xmu.oomall.aftersale.infrastructure.openfeign.po.OrderItemPo> list = java.util.List.of(sample);
        cn.edu.xmu.javaee.core.model.InternalReturnObject<java.util.List<cn.edu.xmu.oomall.aftersale.infrastructure.openfeign.po.OrderItemPo>> listRo =
            new cn.edu.xmu.javaee.core.model.InternalReturnObject<>(list);
        Mockito.when(mock.getReturnableOrderItems(Mockito.anyLong(), Mockito.anyInt(), Mockito.anyInt())).thenReturn(listRo);
        return mock;
    }

    @Bean
    public ServiceClient serviceClient() {
        ServiceClient mock = Mockito.mock(ServiceClient.class);
        // Mock 返回失败，这样 getAfterService 会 fallback 到返回 serviceId
        // 这样可以保持测试的向后兼容性（测试期望返回 serviceId）
        cn.edu.xmu.javaee.core.model.InternalReturnObject<cn.edu.xmu.oomall.aftersale.infrastructure.openfeign.vo.SimpleServiceOrderVo> ro =
            new cn.edu.xmu.javaee.core.model.InternalReturnObject<>(
                cn.edu.xmu.javaee.core.model.ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo(), 
                "服务单不存在");
        Mockito.when(mock.getServiceOrderById(Mockito.anyLong(), Mockito.anyLong())).thenReturn(ro);
        return mock;
    }
}
