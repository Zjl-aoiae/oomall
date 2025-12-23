package cn.edu.xmu.oomall.service.dao;

import cn.edu.xmu.oomall.service.controller.dto.ServiceOrderDto;
import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import cn.edu.xmu.oomall.service.mapper.ServiceOrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class ServiceOrderDao {

    @Autowired
    private ServiceOrderMapper serviceOrderMapper;

    /**
     * 保存服务单（支持插入和更新）
     * 如果id为null则插入，否则更新
     * @param order 服务单对象
     * @return 受影响的行数
     */
    public int save(ServiceOrder order) {
        if (order.getId() == null) {
            // id为null，执行插入
            return serviceOrderMapper.insert(order);
        } else {
            // id不为null，执行更新
            return serviceOrderMapper.update(order);
        }
    }

    /**
     * 根据ID查询服务单（对应时序图第2步：findById）
     * @param id 服务单ID
     * @return 服务单对象
     */
    public ServiceOrder findById(Long id) {
        return serviceOrderMapper.findById(id);
    }

    /**
     * 创建服务单
     * @param shopId 店铺ID
     * @param serviceId 服务ID（售后单ID）
     * @return 创建的服务单对象
     */
    public ServiceOrder create(Long shopId, Long serviceId, ServiceOrderDto serviceOrderDto) {
        ServiceOrder order = new ServiceOrder();
        order.setStatus(ServiceOrder.STATUS_NO_PROVIDER);  // 初始状态：尚未有服务商接单
        order.setService_comefrom(ServiceOrder.COMEFROM_AFTER_SALE);
        
<<<<<<< Updated upstream
        // 设置必填字段
        
=======
        // 从ServiceOrderDto中设置服务类型
        if (serviceOrderDto != null && serviceOrderDto.getType() != null) {
            order.setType(serviceOrderDto.getType().byteValue());
        } else {
            // 默认：上门服务
            order.setType(ServiceOrder.TYPE_VISIT);
        }
>>>>>>> Stashed changes
        
        // 从ServiceOrderDto中设置收货人信息
        if (serviceOrderDto != null && serviceOrderDto.getConsignee() != null) {
            ServiceOrderDto.ConsigneeDTO consignee = serviceOrderDto.getConsignee();
            order.setConsignee(consignee.getName());
            order.setMobile(consignee.getMobile());
            order.setAddress(consignee.getAddress());
            if (consignee.getRegionId() != null) {
                order.setRegionId(consignee.getRegionId());
            }
        }
        
        // 设置店铺 ID 和服务 ID（售后单 ID）
        order.setShopId(shopId);
        order.setServiceId(serviceId);

        // 保存到数据库
        save(order);
        
        return order;
    }
}
