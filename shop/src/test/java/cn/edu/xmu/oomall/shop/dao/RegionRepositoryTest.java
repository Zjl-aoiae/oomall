package cn.edu.xmu.oomall.shop.dao;

import cn.edu.xmu.javaee.core.model.InternalReturnObject;
import cn.edu.xmu.oomall.shop.dao.bo.Region;
import cn.edu.xmu.oomall.shop.mapper.RegionClient;
import cn.edu.xmu.oomall.shop.mapper.po.RegionPo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegionRepositoryTest {

    @Mock
    private RegionClient regionClient;

    @InjectMocks
    private RegionRepository regionRepository;

    @Test
    void findById() {
        // 创建RegionPo对象
        RegionPo regionPo = new RegionPo();
        regionPo.setId(1L);
        regionPo.setName("测试地区");
        regionPo.setStatus(Region.VALID);

        // 模拟regionClient的findRegionById方法
        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        ret.setData(regionPo);
        when(regionClient.findRegionById(1L)).thenReturn(ret);

        // 调用findById方法
        Region region = regionRepository.findById(1L);

        // 验证结果
        assertNotNull(region);
        assertEquals(1L, region.getId());
        assertEquals("测试地区", region.getName());
        assertEquals(Region.VALID, region.getStatus());
    }

    @Test
    void retrieveParentRegionsById() {
        // 创建RegionPo列表
        List<RegionPo> regionPos = new ArrayList<>();
        RegionPo regionPo1 = new RegionPo();
        regionPo1.setId(1L);
        regionPo1.setName("测试地区1");
        regionPo1.setStatus(Region.VALID);
        regionPos.add(regionPo1);

        RegionPo regionPo2 = new RegionPo();
        regionPo2.setId(2L);
        regionPo2.setName("测试地区2");
        regionPo2.setStatus(Region.VALID);
        regionPos.add(regionPo2);

        // 模拟regionClient的retrieveParentRegionsById方法
        InternalReturnObject<List<RegionPo>> ret = new InternalReturnObject<>();
        ret.setData(regionPos);
        when(regionClient.retrieveParentRegionsById(1L)).thenReturn(ret);

        // 调用retrieveParentRegionsById方法
        List<Region> regions = regionRepository.retrieveParentRegionsById(1L);

        // 验证结果
        assertNotNull(regions);
        assertEquals(2, regions.size());
        assertEquals(1L, regions.get(0).getId());
        assertEquals("测试地区1", regions.get(0).getName());
        assertEquals(2L, regions.get(1).getId());
        assertEquals("测试地区2", regions.get(1).getName());
    }
}
