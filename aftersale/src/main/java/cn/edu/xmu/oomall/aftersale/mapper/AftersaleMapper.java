package cn.edu.xmu.oomall.aftersale.mapper;

import cn.edu.xmu.oomall.aftersale.mapper.po.AftersalePo;
import org.apache.ibatis.annotations.*;

@Mapper
public interface AftersaleMapper {

    /**
     * 根据ID查找售后单（排除已删除的）
     */
    @Select("""
        SELECT * FROM aftersale_order 
        WHERE id = #{id} AND be_deleted = 0
    """)
    AftersalePo selectById(@Param("id") Long id);

    /**
     * 根据ID和店铺ID查找售后单
     */
    @Select("""
        SELECT * FROM aftersale_order 
        WHERE id = #{id} AND shop_id = #{shopId} AND be_deleted = 0
    """)
    AftersalePo selectByIdAndShopId(@Param("id") Long id, @Param("shopId") Long shopId);

    /**
     * 插入售后单
     */
    @Insert("""
        INSERT INTO aftersale_order (
            aftersale_sn, type, quantity, address, contact, mobile, 
            serial_no, order_item_id, status, apply_refund_amount, 
            time, result, reason_customer, reason_shop, shop_id, 
            service_order_id, express_id, confirm_time, confirmed_by,
            creator_id, creator_name, modifier_id, modifier_name,
            gmt_create, gmt_modified, be_deleted
        ) VALUES (
            #{aftersaleSn}, #{type}, #{quantity}, #{address}, #{contact}, #{mobile},
            #{serialNo}, #{orderItemId}, #{status}, #{applyRefundAmount},
            #{time}, #{result}, #{reasonCustomer}, #{reasonShop}, #{shopId},
            #{serviceOrderId}, #{expressId}, #{confirmTime}, #{confirmedBy},
            #{creatorId}, #{creatorName}, #{modifierId}, #{modifierName},
            #{gmtCreate}, #{gmtModified}, #{beDeleted}
        )
    """)
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(AftersalePo po);

    /**
     * 更新售后单
     */
    @Update("""
        UPDATE aftersale_order SET
            aftersale_sn = #{aftersaleSn},
            type = #{type},
            quantity = #{quantity},
            address = #{address},
            contact = #{contact},
            mobile = #{mobile},
            serial_no = #{serialNo},
            order_item_id = #{orderItemId},
            status = #{status},
            apply_refund_amount = #{applyRefundAmount},
            time = #{time},
            result = #{result},
            reason_customer = #{reasonCustomer},
            reason_shop = #{reasonShop},
            shop_id = #{shopId},
            service_order_id = #{serviceOrderId},
            express_id = #{expressId},
            confirm_time = #{confirmTime},
            confirmed_by = #{confirmedBy},
            modifier_id = #{modifierId},
            modifier_name = #{modifierName},
            gmt_modified = #{gmtModified}
        WHERE id = #{id} AND be_deleted = 0
    """)
    int update(AftersalePo po);

    /**
     * 逻辑删除
     */
    @Update("""
        UPDATE aftersale_order 
        SET be_deleted = 1, gmt_modified = NOW() 
        WHERE id = #{id} AND be_deleted = 0
    """)
    int deleteById(@Param("id") Long id);
}