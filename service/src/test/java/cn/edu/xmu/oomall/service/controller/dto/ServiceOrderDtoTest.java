package cn.edu.xmu.oomall.service.controller.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * ServiceOrderDto 测试类
 */
public class ServiceOrderDtoTest {

    @Test
    public void testNoArgsConstructor() {
        ServiceOrderDto dto = new ServiceOrderDto();
        assertNotNull(dto);
        assertNull(dto.getType());
        assertNull(dto.getConsignee());
    }

    @Test
    public void testConstructorWithParameters() {
        String name = "张三";
        String mobile = "13800138000";
        String address = "测试地址";
        Integer regionId = 1001;
        Integer type = 0;

        ServiceOrderDto dto = new ServiceOrderDto(type, name, mobile, address, regionId);

        assertNotNull(dto);
        assertEquals(type, dto.getType());
        assertNotNull(dto.getConsignee());
        assertEquals(name, dto.getConsignee().getName());
        assertEquals(mobile, dto.getConsignee().getMobile());
        assertEquals(address, dto.getConsignee().getAddress());
        assertEquals(regionId, dto.getConsignee().getRegionId());
    }

    @Test
    public void testSettersAndGetters() {
        ServiceOrderDto dto = new ServiceOrderDto();
        Integer type = 1;
        dto.setType(type);
        assertEquals(type, dto.getType());

        ServiceOrderDto.ConsigneeDTO consignee = new ServiceOrderDto.ConsigneeDTO();
        String name = "李四";
        String mobile = "13900139000";
        String address = "另一个地址";
        Integer regionId = 1002;

        consignee.setName(name);
        consignee.setMobile(mobile);
        consignee.setAddress(address);
        consignee.setRegionId(regionId);

        dto.setConsignee(consignee);

        assertNotNull(dto.getConsignee());
        assertEquals(name, dto.getConsignee().getName());
        assertEquals(mobile, dto.getConsignee().getMobile());
        assertEquals(address, dto.getConsignee().getAddress());
        assertEquals(regionId, dto.getConsignee().getRegionId());
    }

    @Test
    public void testConsigneeDTOSettersAndGetters() {
        ServiceOrderDto.ConsigneeDTO consignee = new ServiceOrderDto.ConsigneeDTO();
        
        String name = "王五";
        String mobile = "13700137000";
        String address = "第三个地址";
        Integer regionId = 1003;

        consignee.setName(name);
        consignee.setMobile(mobile);
        consignee.setAddress(address);
        consignee.setRegionId(regionId);

        assertEquals(name, consignee.getName());
        assertEquals(mobile, consignee.getMobile());
        assertEquals(address, consignee.getAddress());
        assertEquals(regionId, consignee.getRegionId());
    }
}

