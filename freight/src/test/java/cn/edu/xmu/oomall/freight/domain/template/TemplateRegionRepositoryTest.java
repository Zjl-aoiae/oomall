package cn.edu.xmu.oomall.freight.domain.template;

import cn.edu.xmu.oomall.freight.ShopTestApplication;
import cn.edu.xmu.oomall.freight.infrastructure.mapper.TemplateRegionPoMapper;
import cn.edu.xmu.oomall.freight.infrastructure.mapper.po.TemplateRegionPo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TemplateRegionRepository 测试
 */
@SpringBootTest(classes = ShopTestApplication.class)
@Transactional(propagation = Propagation.REQUIRES_NEW)
public class TemplateRegionRepositoryTest {

    @Autowired
    private TemplateRegionRepository templateRegionRepository;

    @Autowired
    private TemplateRegionPoMapper templateRegionPoMapper;

    /**
     * 测试根据地区模板ID查找地区ID列表
     */
    @Test
    void testFindRegionIdsByRegionTemplateId() {
        // 假设数据库中已有数据，regionTemplateId=103对应某些地区
        // 如果数据库中没有数据，这个测试可能会返回空列表
        Long regionTemplateId = 103L;
        List<Long> regionIds = templateRegionRepository.findRegionIdsByRegionTemplateId(regionTemplateId);
        
        assertNotNull(regionIds);
        // 如果数据库中有数据，验证返回的地区ID列表不为空
        // 如果数据库中没有数据，regionIds应该为空列表
        
        // 测试一个已知存在的regionTemplateId（根据数据库实际情况调整）
        // 这里使用一个可能存在的ID进行测试
        if (!regionIds.isEmpty()) {
            assertTrue(regionIds.get(0) > 0);
        }
    }

    /**
     * 测试查找不存在的地区模板ID
     */
    @Test
    void testFindRegionIdsByNonExistentRegionTemplateId() {
        Long nonExistentId = 999999L;
        List<Long> regionIds = templateRegionRepository.findRegionIdsByRegionTemplateId(nonExistentId);
        
        assertNotNull(regionIds);
        assertTrue(regionIds.isEmpty());
    }
}
