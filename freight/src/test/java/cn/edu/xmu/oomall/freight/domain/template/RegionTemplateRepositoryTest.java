package cn.edu.xmu.oomall.freight.domain.template;

import cn.edu.xmu.oomall.freight.ShopTestApplication;
import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.oomall.freight.domain.bo.template.PieceTemplate;
import cn.edu.xmu.oomall.freight.domain.bo.template.RegionTemplate;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * RegionTemplateRepository 单元测试，提高 build 等方法的 Jacoco 覆盖率
 */
@SpringBootTest(classes = ShopTestApplication.class)
class RegionTemplateRepositoryTest {

    @Resource
    private RegionTemplateRepository regionTemplateRepository;

    @MockitoBean
    private RedisUtil redisUtil;

    /**
     * 测试 build(RegionTemplate bo)：注入 regionRepository、templateRepository、templateRegionRepository
     */
    @Test
    void buildRegionTemplateBo() {
        PieceTemplate bo = new PieceTemplate();
        bo.setId(1L);
        bo.setTemplateId(23L);
        bo.setUnit(1);
        bo.setRegionIds(Arrays.asList(112L));
        bo.setFirstItems(1);
        bo.setFirstPrice(10L);
        bo.setAdditionalItems(3);
        bo.setAdditionalPrice(15L);
        bo.setUpperLimit(5);

        RegionTemplate result = regionTemplateRepository.build(bo);

        assertSame(bo, result);
        assertNotNull(bo.getRegionIds());
        assertEquals(Arrays.asList(112L), bo.getRegionIds());
    }
}
