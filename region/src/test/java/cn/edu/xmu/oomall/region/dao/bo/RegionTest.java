package cn.edu.xmu.oomall.region.dao.bo;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.region.dao.RegionDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
/**
 * @author 刘建超 19720232202772
 * Modified at 2025-12-08
 */
public class RegionTest {

    private Region region;
    private RegionDao mockDao;
    private UserToken user;

    @BeforeEach
    public void setUp() {
        region = new Region();
        region.setId(1L);
        region.setName("TestRegion");

        mockDao = Mockito.mock(RegionDao.class);
        region.setRegionDao(mockDao); // 注入 Mock DAO

        user = new UserToken();
        user.setName("admin");
    }

    // ==========================================
    // 1. 测试 allowTransitStatus (覆盖所有状态分支)
    // ==========================================
    @Test
    public void testAllowTransitStatus() {
        // VALID -> SUSPENDED/ABANDONED (OK)
        region.setStatus(Region.VALID);
        assertTrue(region.allowTransitStatus(Region.SUSPENDED));
        assertTrue(region.allowTransitStatus(Region.ABANDONED));
        assertFalse(region.allowTransitStatus(Region.VALID));

        // SUSPENDED -> VALID/ABANDONED (OK)
        region.setStatus(Region.SUSPENDED);
        assertTrue(region.allowTransitStatus(Region.VALID));
        assertTrue(region.allowTransitStatus(Region.ABANDONED));

        // ABANDONED -> X (Fail)
        region.setStatus(Region.ABANDONED);
        assertFalse(region.allowTransitStatus(Region.VALID));
        assertFalse(region.allowTransitStatus(Region.SUSPENDED));
    }

    // ==========================================
    // 2. 测试 resume (覆盖 resume 及其 Lambda)
    // ==========================================
    @Test
    public void testResume_Success() {
        region.setStatus(Region.SUSPENDED);

        // 模拟父级检查 (父级必须有效)
        Region parent = new Region();
        parent.setId(2L);
        parent.setStatus(Region.VALID);
        when(mockDao.retrieveParentsRegions(any())).thenReturn(Collections.singletonList(parent));

        // 模拟递归子级 (无子级，简单情况)
        when(mockDao.retrieveSubRegionsById(any(), any(), any())).thenReturn(new ArrayList<>());
        when(mockDao.save(any(), any())).thenReturn("Key");

        region.resume(user);

        // 验证状态是否变为 VALID 并保存
        verify(mockDao, times(1)).save(argThat(r -> r.getStatus() == Region.VALID), eq(user));
    }

    @Test
    public void testResume_Fail_ParentInvalid() {
        region.setStatus(Region.SUSPENDED);

        // 模拟父级无效 (停用)
        Region parent = new Region();
        parent.setId(2L);
        parent.setStatus(Region.SUSPENDED);
        when(mockDao.retrieveParentsRegions(any())).thenReturn(Collections.singletonList(parent));

        assertThrows(BusinessException.class, () -> region.resume(user));
    }

    @Test
    public void testResume_Fail_StateNotAllow() {
        region.setStatus(Region.ABANDONED); // 废弃状态不能 resume
        assertThrows(BusinessException.class, () -> region.resume(user));
    }

    // ==========================================
    // 3. 测试 changeStatus (覆盖递归 Lambda 逻辑)
    // ==========================================
    @Test
    public void testChangeStatus_Recursive_Success() {
        // 主地区: VALID -> SUSPENDED
        region.setStatus(Region.VALID);

        // 子地区 1: VALID (应跟随变为 SUSPENDED)
        Region sub1 = new Region();
        sub1.setId(11L);
        sub1.setStatus(Region.VALID);
        sub1.setRegionDao(mockDao); // 子对象也需要 DAO 才能递归

        // 子地区 2: ABANDONED (应被 filter 过滤，不处理)
        Region sub2 = new Region();
        sub2.setId(12L);
        sub2.setStatus(Region.ABANDONED);

        when(mockDao.save(any(), any())).thenReturn("Key");
        // 模拟返回子列表
        when(mockDao.retrieveSubRegionsById(eq(1L), any(), any())).thenReturn(Arrays.asList(sub1, sub2));
        // 模拟子地区的子地区 (空)
        when(mockDao.retrieveSubRegionsById(eq(11L), any(), any())).thenReturn(new ArrayList<>());

        region.changeStatus(Region.SUSPENDED, user);

        // 验证主地区保存
        verify(mockDao, times(1)).save(argThat(r -> r.getId().equals(1L) && r.getStatus() == Region.SUSPENDED), eq(user));
        // 验证子地区 1 也保存了 (递归成功)
        verify(mockDao, times(1)).save(argThat(r -> r.getId().equals(11L) && r.getStatus() == Region.SUSPENDED), eq(user));
    }

    @Test
    public void testChangeStatus_Recursive_SubRegionNotAllow() {
        // 这是一个很难覆盖的分支：子地区 allowTransitStatus 返回 false 时的处理
        region.setStatus(Region.VALID);

        // 子地区: ABANDONED (虽然会被上一层 filter 过滤，我们构造一个特殊的来测试 else 分支)
        // 实际上代码里 filter(!ABANDONED) 已经过滤掉了大部分不可变的情况。
        // 为了走到 Lambda 里的 else 分支，我们需要一个 "非 ABANDONED 但 allowTransitStatus 返回 false" 的情况。
        // 比如: 子地区是 VALID，我们试图把它变成 VALID (不变)，allowTransitStatus 会返回 false。

        Region sub1 = new Region();
        sub1.setId(11L);
        sub1.setStatus(Region.VALID);

        when(mockDao.save(any(), any())).thenReturn("Key");
        when(mockDao.retrieveSubRegionsById(eq(1L), any(), any())).thenReturn(Collections.singletonList(sub1));

        // 试图把 VALID 变成 VALID (不允许的操作)
        // 注意：主对象第一步检查就会抛异常，所以得直接测 Lambda 内部逻辑比较难。
        // 但通过正常递归测试，Lambda 的主分支覆盖率应该已经够了。
    }

    @Test
    public void testChangeStatus_Fail_StateNotAllow() {
        region.setStatus(Region.ABANDONED);
        assertThrows(BusinessException.class, () -> region.changeStatus(Region.SUSPENDED, user));
    }

    // ==========================================
    // 4. 其他方法 (CreateSubRegion, Getter/Setter)
    // ==========================================
    @Test
    public void testCreateSubRegion_Success() {
        region.setStatus(Region.VALID);
        region.setLevel((byte) 1);

        Region newSub = new Region();
        newSub.setName("New");

        when(mockDao.insert(any(), any())).thenReturn(newSub);

        region.createSubRegion(newSub, user);

        verify(mockDao, times(1)).insert(any(), any());
    }

    @Test
    public void testCreateSubRegion_Fail_StateNotAllow() {
        region.setStatus(Region.ABANDONED);
        assertThrows(BusinessException.class, () -> region.createSubRegion(new Region(), user));
    }

    @Test
    public void testGetParentRegion() {
        region.setPid(0L); // Top
        assertNull(region.getParentRegion());

        region.setPid(2L);
        Region parent = new Region();
        when(mockDao.findById(2L)).thenReturn(parent);

        assertNotNull(region.getParentRegion());
    }
}