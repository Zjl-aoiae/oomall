//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.region.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.StatusDto;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.clonefactory.CloneFactory;
import cn.edu.xmu.oomall.region.service.vo.RegionVo;
import cn.edu.xmu.oomall.region.dao.RegionDao;
import cn.edu.xmu.oomall.region.dao.bo.Region;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
/**
 * @author 刘建超 19720232202772
 * Modified at 2025-12-08
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
@RequiredArgsConstructor
@Slf4j
public class RegionService {

    private final RegionDao regionDao;
    private final RedisUtil redisUtil;

    /**
     * 获取所有的下级地区
     */
    public List<IdNameTypeVo> retrieveSubRegionsById(Long id, Integer page, Integer pageSize) {
        // 检查父ID是否存在，不存在抛出异常
        this.regionDao.findById(id);
        return this.regionDao.retrieveSubRegionsById(id, page, pageSize).stream()
                .map(o -> IdNameTypeVo.builder().id(o.getId()).name(o.getName()).build())
                .collect(Collectors.toList());
    }

    /**
     * 获取有效的下级地区
     */
    public List<IdNameTypeVo> retrieveValidSubRegionsById(Long id, Integer page, Integer pageSize) {
        this.regionDao.findById(id);
        return this.regionDao.retrieveSubRegionsById(id, page, pageSize).stream()
                .filter(region -> region.getStatus().equals(Region.VALID))
                .map(o -> IdNameTypeVo.builder().id(o.getId()).name(o.getName()).build())
                .collect(Collectors.toList());
    }

    /**
     * 创建新的子地区
     */
    public IdNameTypeVo createSubRegions(Long id, Region region, UserToken user) {
        Region parent = this.regionDao.findById(id);
        // 这里的 createSubRegion 内部会检查状态并抛出 BusinessException
        Region newRegion = parent.createSubRegion(region, user);
        return IdNameTypeVo.builder().id(newRegion.getId()).name(newRegion.getName()).build();
    }


    /**
     * 通过id更新地区
     * 废弃地区不能修改
     */
    public void updateById(Region region, UserToken user) {
        Region bo = this.regionDao.findById(region.getId());
        log.debug("updateRegionById: bo = {}", bo);

        if (Region.ABANDONED.equals(bo.getStatus())) {
            // 修改点：国际化适配，直接传参，不要 String.format
            throw new BusinessException(ReturnNo.REGION_ABANDONE, region.getId());
        }

        // 逻辑补充：将传入的 region 属性复制到数据库查出的 bo 上，防止覆盖掉未传的字段
        CloneFactory.copyNotNull(bo, region);

        String key = this.regionDao.save(bo, user);
        this.redisUtil.del(key);
    }

    /**
     * 取消地区，会取消子地区
     */
    public void abandonRegion(Long id, UserToken user) {
        Region region = this.regionDao.findById(id);
        List<String> keys = region.changeStatus(Region.ABANDONED, user);
        // 增加判空，防止空指针
        if (keys != null && !keys.isEmpty()) {
            this.redisUtil.del(keys.toArray(new String[0]));
        }
    }

    /**
     * 暂停地区，会暂停子地区
     */
    public void suspendRegion(Long id, UserToken user) {
        Region region = this.regionDao.findById(id);
        List<String> keys = region.changeStatus(Region.SUSPENDED, user);
        if (keys != null && !keys.isEmpty()) {
            this.redisUtil.del(keys.toArray(new String[0]));
        }
    }

    /**
     * 恢复地区，会恢复子地区
     */
    public void resumeRegion(Long id, UserToken user) {
        Region region = this.regionDao.findById(id);
        List<String> keys = region.resume(user);
        if (keys != null && !keys.isEmpty()) {
            this.redisUtil.del(keys.toArray(new String[0]));
        }
    }

    /**
     * 获取所有地区状态
     */
    public List<StatusDto> retrieveRegionsStates() {
        return Region.STATUSNAMES.keySet().stream()
                .map(key -> new StatusDto(key, Region.STATUSNAMES.get(key)))
                .collect(Collectors.toList());
    }

    /***
     * 通过id查找地区
     */
    public RegionVo findById(Long id) {
        log.debug("findRegionById: id = {}", id);
        Region region = this.regionDao.findById(id);
        // 确保 CloneFactory 已经修改为忽略 regionDao
        RegionVo vo = CloneFactory.copy(new RegionVo(), region);
        return vo;
    }

    /**
     * 通过id查找所有上级地区
     */
    public List<IdNameTypeVo> retrieveParentsRegionsById(Long id) {
        log.debug("retrieveParentsRegionsById: id = {}", id);
        Region region = this.regionDao.findById(id);
        return this.regionDao.retrieveParentsRegions(region).stream()
                .map(o -> IdNameTypeVo.builder().id(o.getId()).name(o.getName()).build())
                .collect(Collectors.toList());
    }
}