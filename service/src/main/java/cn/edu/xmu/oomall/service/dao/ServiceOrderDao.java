package cn.edu.xmu.oomall.service.dao;

import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import cn.edu.xmu.oomall.service.mapper.ServiceOrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class ServiceOrderDao {

    @Autowired
    private ServiceOrderMapper serviceOrderMapper;
    public int save(ServiceOrder order) {
        return serviceOrderMapper.save(order);
    }

    public ServiceOrder create(Long shopId, Long serviceId) {
        ServiceOrder order = new ServiceOrder();
        order.setStatus(ServiceOrder.STATUS_VALID);
        order.setService_comefrom(ServiceOrder.COMEFROM_AFTER_SALE);
        
        // 设置必填字段
        // 生成服务单号（格式：SO + 时间戳 + 随机数）
        String serviceSn = "SO" + System.currentTimeMillis() + (int)(Math.random() * 1000);
        order.setServiceSN(serviceSn);
        
        // 设置服务类型（默认：上门服务）
        order.setType(ServiceOrder.TYPE_VISIT);
        
        // 设置店铺 ID 和服务 ID（售后单 ID）
        order.setShopId(shopId);
        order.setServiceId(serviceId);
        
        // 保存到数据库
        save(order);
        
        return order;
    }
}
