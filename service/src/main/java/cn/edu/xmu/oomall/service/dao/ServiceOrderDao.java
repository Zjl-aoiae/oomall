package cn.edu.xmu.oomall.service.dao;

import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import cn.edu.xmu.oomall.service.mapper.ServiceOrderPoMapper;
import cn.edu.xmu.oomall.service.mapper.po.ServiceOrderPo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/**
 * 服务单 DAO（对应时序图中的 ServicesOrderDao）
 */
@Repository
@Slf4j
public class ServiceOrderDao {

    @Autowired
    private ServiceOrderPoMapper serviceOrderMapper;

    private ServiceOrder po2bo(ServiceOrderPo po) {
        if (po == null) {
            return null;
        }
        ServiceOrder bo = new ServiceOrder();
        BeanUtils.copyProperties(po, bo);
        // 处理字段名不一致的映射（如 Po 的 serialNo → BO 的 serial_no）
        bo.setSerial_no(po.getSerialNo());
        bo.setMaintainer_name(po.getMaintainerName());
        bo.setMaintainer_phone(po.getMaintainerPhone());
        bo.setService_comefrom(po.getServiceComefrom());
        return bo;
    }

    private ServiceOrderPo bo2po(ServiceOrder bo) {
        if (bo == null) {
            return null;
        }
        ServiceOrderPo po = new ServiceOrderPo();
        BeanUtils.copyProperties(bo, po);
        // 处理字段名不一致的映射
        po.setSerialNo(bo.getSerial_no());
        po.setMaintainerName(bo.getMaintainer_name());
        po.setMaintainerPhone(bo.getMaintainer_phone());
        po.setServiceComefrom(bo.getService_comefrom());
        return po;
    }

    /**
     * 时序图 5：save(serviceId)
     * 这里用于保存已有服务单（例如状态变更等场景）
     */
    public void save(ServiceOrder order, UserToken user) {
        ServiceOrderPo po = bo2po(order);
        serviceOrderMapper.save(po);
    }

    public ServiceOrder findById(Long id) {
        ServiceOrderPo po = serviceOrderMapper.selectById(id);
        return po2bo(po);
    }

    /**
     * 创建服务单
     * 对应时序图中的步骤 2～5：
     * 2. create(serviceId)
     * 4. getAllservicedata(serviceId)   （目前仅作为占位，真实实现可在此补充）
     * 5. save(serviceId)
     */
    public ServiceOrder create(Long serviceId, UserToken user) {
        log.debug("create: serviceId = {}", serviceId);
        ServiceOrder order = new ServiceOrder();
        order.setStatus(ServiceOrder.STATUS_VALID);
        order.setService_comefrom(ServiceOrder.COMEFROM_AFTER_SALE);
        // 这里可以根据 serviceId 调用其它服务获取详细数据（对应时序图 getAllservicedata）

        ServiceOrderPo po = bo2po(order);
        ServiceOrderPo newPo = serviceOrderMapper.save(po);
        return po2bo(newPo);
    }
}
