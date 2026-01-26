//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.region.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.javaee.core.model.PageInfo;
import cn.edu.xmu.javaee.core.model.StatusVo;
import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.oomall.region.service.vo.RegionVo;
import cn.edu.xmu.oomall.region.dao.RegionDao;
import cn.edu.xmu.oomall.region.dao.bo.Region;
import cn.edu.xmu.oomall.region.model.RegionReturnNo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

import static cn.edu.xmu.javaee.core.util.Common.transferToPageInfo;
import static cn.edu.xmu.javaee.core.util.Common.transferToPageInfoList;

@Service
@Transactional(propagation = Propagation.REQUIRED)
@RequiredArgsConstructor
@Slf4j
public class RegionService  {

    private final RegionDao regionDao;
    private final RedisUtil redisUtil;

    /**
     * 获取所有的下级地区
     *
     * @param id                 父地区id
     * @param page               页码
     * @param pageSize           页大小
     * @return PageDto
     */
    public PageInfo<IdNameTypeVo> retrieveSubRegionsById(Long id, Integer page, Integer pageSize) {
        this.regionDao.findById(id);
        List<Region> regions = this.regionDao.retrieveSubRegionsById(id);
        return transferToPageInfoList(regions, page, pageSize, (Region o) -> IdNameTypeVo.builder().id(o.getId()).name(o.getName()).build());
    }

    /**
     * 获取有效的下级地区
     *
     * @param id                 父地区id
     * @param page               页码
     * @param pageSize           页大小
     * @return PageDto
     */
    public PageInfo<IdNameTypeVo> retrieveValidSubRegionsById(Long id, Integer page, Integer pageSize) {
        this.regionDao.findById(id);
        List<Region> regions = this.regionDao.retrieveSubRegionsById(id).stream().filter(region -> region.getStatus().equals(Region.VALID))
                .collect(Collectors.toList());
        return transferToPageInfoList(regions, page, pageSize, (Region o) -> IdNameTypeVo.builder().id(o.getId()).name(o.getName()).build());
    }

    /**
     * 创建新的子地区
     *
     * @param id region id
     * @param region 下级region对象
     * @return 新region对象，带id
     */
    public IdNameTypeVo createSubRegions(Long id, Region region) {
        Region parent = this.regionDao.findById(id);
        Region newRegion = parent.createSubRegion(region);
        IdNameTypeVo vo = IdNameTypeVo.builder().id(newRegion.getId()).name(newRegion.getName()).build();
        return vo;
    }

    /**
     * 创建新的子地区（贫血版本）
     * @param id
     * @param region
     * @return
     */
    public IdNameTypeVo createSubRegionsAnemia(Long id, Region region) {
        Region parent = this.regionDao.findById(id);
        if (Region.VALID.equals(parent.getStatus()) || Region.SUSPENDED.equals(parent.getStatus())) {
            region.setStatus(Region.SUSPENDED);
            region.setLevel((byte) (parent.getLevel() + 1));
            region.setPid(parent.getId());
            Region newRegion = this.regionDao.insert(region);
            return IdNameTypeVo.builder().id(newRegion.getId()).name(newRegion.getName()).build();
        } else {
            String[] args = new String[]{id.toString()};
            throw new BusinessException(RegionReturnNo.REGION_ABANDONE, JacksonUtil.toJson(args));
        }
    }

    /**
     * 通过id更新地区
     * 废弃地区不能修改
     * @param region   地区
     */

    public void updateById(Region region) {
        Region bo = this.regionDao.findById(region.getId());
        log.debug("updateRegionById: bo = {}", bo);
        if (Region.ABANDONED.equals(bo.getStatus())) {
            String[] args = new String[] {region.getId().toString()};
            throw new BusinessException(RegionReturnNo.REGION_ABANDONE, JacksonUtil.toJson(args));
        }
        String key = this.regionDao.update(region);
        this.redisUtil.del(key);
    }

    /**
     * 取消地区，会取消子地区
     *
     * @param id     地区id
     */
    public void abandonRegion(Long id) {
        Region region = this.regionDao.findById(id);
        List<String> keys = region.changeStatus(Region.ABANDONED);
        this.redisUtil.del(keys.toArray(new String[0]));
    }

    /**
     * 暂停地区，会暂停子地区
     * @param id     地区id
     */
    public void suspendRegion(Long id) {
        Region region = this.regionDao.findById(id);
        List<String> keys = region.changeStatus(Region.SUSPENDED);
        this.redisUtil.del(keys.toArray(new String[0]));
    }

    /**
     * 恢复地区，会恢复子地区
     * @param id     地区id
     */
    public void resumeRegion(Long id) {
        Region region = this.regionDao.findById(id);
        List<String> keys = region.resume();
        this.redisUtil.del(keys.toArray(new String[0]));
    }

    /**
     * 获取所有地区状态
     *
     * @return
     */
    public List<StatusVo> retrieveRegionsStates() {
        return Region.STATUSNAMES.keySet().stream()
                .map(key -> new StatusVo(key, Region.STATUSNAMES.get(key)))
                .collect(Collectors.toList());
    }

    /**
     * 通过id查找地区
     *
     * @param id 地区id
     * @return RegionDto
     */
    public RegionVo findById(Long id) {
        log.debug("findRegionById: id = {}", id);
        Region region =  this.regionDao.findById(id);
        RegionVo vo = CloneFactory.copy(new RegionVo(), region);
        return vo;
    }

    /**
     * 通过id查找所有上级地区
     * @param id 地区id
     * @return 上级地区列表
     */
    public List<IdNameTypeVo> retrieveParentsRegionsById(Long id) {
        log.debug("retrieveParentsRegionsById: id = {}", id);
        Region region = this.regionDao.findById(id);
        return this.regionDao.retrieveParentsRegions(region).stream().map(o -> IdNameTypeVo.builder().id(o.getId()).name(o.getName()).build()).collect(Collectors.toList());
    }
}
