package cn.edu.xmu.oomall.service.mapper;


import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;

@Mapper
public interface ServiceOrderMapper {

    /**
     * @param order 服务单对象
     * @return 受影响的行数
     */

    @Insert("INSERT INTO service_order (" +
            "service_sn, type, address, consignee, mobile, " +
            "status, description, service_time, result, serial_no, " +
            "shop_id, service_staff_id, product_id, customer_id, " +
            "express_id, service_id, orderitem_id, order_id" +
            ") VALUES (" +
            "#{serviceSN}, #{type}, #{address}, #{consignee}, #{mobile}, " +
            "#{status}, #{description}, #{service_time}, #{result}, #{serial_no}, " +
            "#{shopId}, null, null, null, " +
            "null, #{serviceId}, null, null" +
            ")")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int save(ServiceOrder order);
}