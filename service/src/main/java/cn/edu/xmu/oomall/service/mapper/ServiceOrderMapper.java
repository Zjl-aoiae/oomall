package cn.edu.xmu.oomall.service.mapper;


import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ServiceOrderMapper {

    /**
     * 插入服务单
     * @param order 服务单对象
     * @return 受影响的行数
     */
    @Insert("INSERT INTO service_order (" +
            "service_sn, type, address, consignee, mobile, " +
            "status, description, service_time, result, serial_no, " +
            "shop_id, service_staff_id, product_id, customer_id, " +
            "express_id, service_id, orderitem_id, order_id, service_provider_id" +
            ") VALUES (" +
            "#{serviceSN}, #{type}, #{address}, #{consignee}, #{mobile}, " +
            "#{status}, #{description}, #{service_time}, #{result}, #{serial_no}, " +
            "#{shopId}, null, null, null, " +
            "null, #{serviceId}, null, null, #{serviceProviderId}" +
            ")")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(ServiceOrder order);

    /**
     * 根据ID查询服务单
     * @param id 服务单ID
     * @return 服务单对象
     */
    @Select("SELECT * FROM service_order WHERE id = #{id}")
    ServiceOrder findById(Long id);

    /**
     * 更新服务单
     * @param order 服务单对象
     * @return 受影响的行数
     */
    @Update("UPDATE service_order SET " +
            "status = #{status}, " +
            "result = #{result}, " +
            "service_provider_id = #{serviceProviderId} " +
            "WHERE id = #{id}")
    int update(ServiceOrder order);
}