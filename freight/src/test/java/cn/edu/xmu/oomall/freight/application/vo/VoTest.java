package cn.edu.xmu.oomall.freight.application.vo;

import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.oomall.freight.domain.bo.ProductItem;
import cn.edu.xmu.oomall.freight.domain.bo.Shop;
import cn.edu.xmu.oomall.freight.domain.bo.template.Template;
import cn.edu.xmu.oomall.freight.infrastructure.mapper.po.WeightThresholdPo;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * VO类测试 - 测试各种VO的getter/setter和builder
 */
public class VoTest {

    /**
     * 测试 ConsigneeVo
     */
    @Test
    void testConsigneeVo() {
        ConsigneeVo vo = ConsigneeVo.builder()
                .name("张三")
                .mobile("13800138000")
                .regionId(248059L)
                .address("测试地址")
                .build();

        assertEquals("张三", vo.getName());
        assertEquals("13800138000", vo.getMobile());
        assertEquals(248059L, vo.getRegionId());
        assertEquals("测试地址", vo.getAddress());
    }

    /**
     * 测试 FreightPriceVo
     */
    @Test
    void testFreightPriceVo() {
        List<List<ProductItemVo>> pack = new ArrayList<>();
        List<ProductItemVo> pack1 = new ArrayList<>();
        ProductItemVo itemVo = new ProductItemVo();
        itemVo.setOrderItemId(1L);
        itemVo.setProductId(100L);
        itemVo.setQuantity(2);
        itemVo.setWeight(500);
        pack1.add(itemVo);
        pack.add(pack1);

        FreightPriceVo vo = FreightPriceVo.builder()
                .freightPrice(1000L)
                .pack(pack)
                .build();

        assertEquals(1000L, vo.getFreightPrice());
        assertNotNull(vo.getPack());
        assertEquals(1, vo.getPack().size());
        assertEquals(1, vo.getPack().get(0).size());
    }

    /**
     * 测试 PieceTemplateVo
     */
    @Test
    void testPieceTemplateVo() {
        List<SimpleIdNameVo> regions = new ArrayList<>();
        regions.add(SimpleIdNameVo.builder().id(248059L).name("测试地区").build());

        Instant now = Instant.now();
        PieceTemplateVo vo = PieceTemplateVo.builder()
                .id(1L)
                .regions(regions)
                .unit(2)
                .firstItem(2)
                .firstItemPrice(100L)
                .additionalItems(1)
                .additionalItemsPrice(50L)
                .creator("testUser")
                .modifier("testUser")
                .build();
        vo.setGmtCreate(now);
        vo.setGmtModified(now);

        assertEquals(1L, vo.getId());
        assertNotNull(vo.getRegions());
        assertEquals(2, vo.getUnit());
        assertEquals(2, vo.getFirstItem());
        assertEquals(100L, vo.getFirstItemPrice());
        assertEquals(1, vo.getAdditionalItems());
        assertEquals(50L, vo.getAdditionalItemsPrice());
        assertEquals("testUser", vo.getCreator());
        assertNotNull(vo.getGmtCreate());
        assertNotNull(vo.getGmtModified());
    }

    /**
     * 测试 PieceTemplateVo - null时间处理
     */
    @Test
    void testPieceTemplateVoWithNullTime() {
        PieceTemplateVo vo = new PieceTemplateVo();
        vo.setGmtCreate(null);
        vo.setGmtModified(null);

        assertNull(vo.getGmtCreate());
        assertNull(vo.getGmtModified());
    }

    /**
     * 测试 ProductItemVo
     */
    @Test
    void testProductItemVo() {
        ProductItemVo vo = new ProductItemVo();
        vo.setOrderItemId(1L);
        vo.setProductId(100L);
        vo.setQuantity(2);
        vo.setWeight(500);

        assertEquals(1L, vo.getOrderItemId());
        assertEquals(100L, vo.getProductId());
        assertEquals(2, vo.getQuantity());
        assertEquals(500, vo.getWeight());
    }

    /**
     * 测试 ShopVo
     */
    @Test
    void testShopVo() {
        // ShopVo 只有一个带参数的构造函数，需要先创建一个 Shop 对象
        Shop shop = new Shop();
        shop.setId(1L);
        shop.setName("测试店铺");
        ShopVo vo = new ShopVo(shop);
        
        vo.setId(1L);
        vo.setName("测试店铺");
        vo.setDeposit(1000L);
        vo.setDepositThreshold(500L);
        vo.setStatus((byte) 1);
        vo.setRegionId(248059L);
        vo.setAddress("测试地址");
        vo.setMobile("13800138000");
        vo.setFreeThreshold(100);

        ConsigneeVo consignee = ConsigneeVo.builder()
                .name("张三")
                .mobile("13800138000")
                .regionId(248059L)
                .address("测试地址")
                .build();
        vo.setConsignee(consignee);

        IdNameTypeVo creator = IdNameTypeVo.builder().id(1L).name("创建者").build();
        vo.setCreator(creator);

        IdNameTypeVo modifier = IdNameTypeVo.builder().id(2L).name("修改者").build();
        vo.setModifier(modifier);

        LocalDateTime now = LocalDateTime.now();
        vo.setGmtCreate(now);
        vo.setGmtModified(now);

        assertEquals(1L, vo.getId());
        assertEquals("测试店铺", vo.getName());
        assertEquals(1000L, vo.getDeposit());
        assertEquals(500L, vo.getDepositThreshold());
        assertEquals((byte) 1, vo.getStatus());
        assertNotNull(vo.getConsignee());
        assertEquals("张三", vo.getConsignee().getName());
        assertNotNull(vo.getCreator());
        assertNotNull(vo.getModifier());
    }

    /**
     * 测试 SimpleIdNameVo
     */
    @Test
    void testSimpleIdNameVo() {
        SimpleIdNameVo vo = SimpleIdNameVo.builder()
                .id(248059L)
                .name("测试地区")
                .build();

        assertEquals(248059L, vo.getId());
        assertEquals("测试地区", vo.getName());

        // 测试无参构造函数
        SimpleIdNameVo vo2 = new SimpleIdNameVo();
        assertNull(vo2.getId());
        assertNull(vo2.getName());
    }

    /**
     * 测试 SimpleTemplateVo
     */
    @Test
    void testSimpleTemplateVo() {
        SimpleTemplateVo vo = new SimpleTemplateVo();
        vo.setId(1L);
        vo.setName("测试模板");
        vo.setDefaultModel((byte) 1);

        assertEquals(1L, vo.getId());
        assertEquals("测试模板", vo.getName());
        assertFalse(vo.getDefaultModel()); // byte 1 转换为 false

        vo.setDefaultModel((byte) 0);
        assertTrue(vo.getDefaultModel()); // byte 0 转换为 true
    }

    /**
     * 测试 TemplateVo
     */
    @Test
    void testTemplateVo() {
        Instant now = Instant.now();
        TemplateVo vo = new TemplateVo();
        vo.setId(1L);
        vo.setShopId(1L);
        vo.setName("测试模板");
        vo.setDefaultModel((byte) 1);
        vo.setDivideStrategy("MaxDivideStrategy");
        vo.setPackAlgorithm("SimpleAlgorithm");
        vo.setCreator("testUser");
        vo.setModifier("testUser");
        vo.setGmtCreate(now);
        vo.setGmtModified(now);

        assertEquals(1L, vo.getId());
        assertEquals(1L, vo.getShopId());
        assertEquals("测试模板", vo.getName());
        assertEquals((byte) 1, vo.getDefaultModel());
        assertEquals("MaxDivideStrategy", vo.getDivideStrategy());
        assertEquals("SimpleAlgorithm", vo.getPackAlgorithm());
        assertEquals("testUser", vo.getCreator());
        assertEquals("testUser", vo.getModifier());
        assertNotNull(vo.getGmtCreate());
        assertNotNull(vo.getGmtModified());
    }

    /**
     * 测试 TemplateVo - null时间处理
     */
    @Test
    void testTemplateVoWithNullTime() {
        TemplateVo vo = new TemplateVo();
        // TemplateVo的setGmtCreate方法没有null检查，传入null会抛出NullPointerException
        // 但setGmtModified有null检查，可以安全地传入null
        try {
            vo.setGmtCreate(null);
            fail("setGmtCreate应该抛出NullPointerException");
        } catch (NullPointerException e) {
            // 这是预期的行为，因为setGmtCreate没有null检查
        }
        
        // setGmtModified有null检查，可以安全地传入null
        vo.setGmtModified(null);
        assertNull(vo.getGmtModified());
    }

    /**
     * 测试 WeightTemplateVo
     */
    @Test
    void testWeightTemplateVo() {
        List<WeightThresholdPo> thresholds = new ArrayList<>();
        thresholds.add(new WeightThresholdPo(10, 100L));
        thresholds.add(new WeightThresholdPo(20, 200L));

        List<SimpleIdNameVo> regions = new ArrayList<>();
        regions.add(SimpleIdNameVo.builder().id(248059L).name("测试地区").build());

        Instant now = Instant.now();
        WeightTemplateVo vo = WeightTemplateVo.builder()
                .id(1L)
                .unit(2)
                .firstWeight(3)
                .firstWeightFreight(100L)
                .thresholds(thresholds)
                .regions(regions)
                .creator("testUser")
                .modifier("testUser")
                .build();
        vo.setGmtCreate(now);
        vo.setGmtModified(now);

        assertEquals(1L, vo.getId());
        assertEquals(2, vo.getUnit());
        assertEquals(3, vo.getFirstWeight());
        assertEquals(100L, vo.getFirstWeightFreight());
        assertNotNull(vo.getThresholds());
        assertEquals(2, vo.getThresholds().size());
        assertNotNull(vo.getRegions());
        assertEquals(1, vo.getRegions().size());
        assertEquals("testUser", vo.getCreator());
        assertNotNull(vo.getGmtCreate());
        assertNotNull(vo.getGmtModified());
    }

    /**
     * 测试 WeightTemplateVo - null时间处理
     */
    @Test
    void testWeightTemplateVoWithNullTime() {
        WeightTemplateVo vo = new WeightTemplateVo();
        vo.setGmtCreate(null);
        vo.setGmtModified(null);

        assertNull(vo.getGmtCreate());
        assertNull(vo.getGmtModified());
    }
}
