package cn.edu.xmu.oomall.service.dao;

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
     * Dao层只负责数据访问，不包含业务逻辑
     * 如果id为null则插入，否则更新
     * @param order 服务单对象
     * @return 保存后的服务单对象（包含生成的ID）
     */
    public ServiceOrder save(ServiceOrder order) {
        if (order.getId() == null) {
            // id为null，执行插入
            serviceOrderMapper.insert(order);
        } else {
            // id不为null，执行更新
            serviceOrderMapper.update(order);
        }
        return order;
    }

    /**
     * 根据ID查询服务单
     * @param id 服务单ID
     * @return 服务单对象，如果不存在则返回null
     */
    public ServiceOrder findById(Long id) {
        return serviceOrderMapper.findById(id);
    }
}
