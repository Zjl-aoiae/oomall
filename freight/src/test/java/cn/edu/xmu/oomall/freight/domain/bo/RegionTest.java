package cn.edu.xmu.oomall.freight.domain.bo;

import cn.edu.xmu.oomall.freight.domain.RegionRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Region 单元测试，覆盖 getAncestors 等
 */
class RegionTest {

    @Test
    void getAncestorsWhenRepositoryNull() {
        Region r = new Region();
        r.setId(1L);
        Optional<List<Region>> opt = r.getAncestors();
        assertTrue(opt.isEmpty());
    }

    @Test
    void getAncestorsWhenRepositorySet() {
        Region r = new Region();
        r.setId(10L);
        RegionRepository mockRepo = mock(RegionRepository.class);
        Region parent = new Region();
        parent.setId(1L);
        parent.setName("父级地区");
        List<Region> parents = List.of(parent);
        when(mockRepo.retrieveParentRegionsById(10L)).thenReturn(parents);
        r.setRegionRepository(mockRepo);

        Optional<List<Region>> opt = r.getAncestors();
        assertTrue(opt.isPresent());
        assertEquals(1, opt.get().size());
        assertEquals(1L, opt.get().get(0).getId());
        assertEquals("父级地区", opt.get().get(0).getName());
        verify(mockRepo).retrieveParentRegionsById(10L);
    }

    @Test
    void getAncestorsWhenRepositoryReturnsEmptyList() {
        Region r = new Region();
        r.setId(20L);
        RegionRepository mockRepo = mock(RegionRepository.class);
        when(mockRepo.retrieveParentRegionsById(20L)).thenReturn(List.of());
        r.setRegionRepository(mockRepo);

        Optional<List<Region>> opt = r.getAncestors();
        assertTrue(opt.isPresent());
        assertTrue(opt.get().isEmpty());
    }
}
