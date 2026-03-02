package cn.edu.xmu.oomall.logistics.domain.openfeign;
//School of Informatics Xiamen University, GPL-3.0 license

import cn.edu.xmu.javaee.core.model.InternalReturnObject;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.oomall.logistics.domain.bo.Region;
import cn.edu.xmu.oomall.logistics.infrastructure.openfeign.RegionClient;
import cn.edu.xmu.oomall.logistics.infrastructure.openfeign.po.RegionPo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;
/**
 * @author 张宁坚
 * @Task 2023-dgn3-005
 */
@Repository
@RequiredArgsConstructor
public class RegionRepository {

    private final RegionClient regionClient;

    private Region build(RegionPo po){
        Region bo = CloneFactory.copy(new Region(), po);
        bo.setRegionRepository(this);
        return bo;
    }

    public Region findById(Long id){
        InternalReturnObject<RegionPo> ret = this.regionClient.findRegionById(id);
        return this.build(ret.getData());
    }

    public List<Region> retrieveParentRegionsById(Long id){
        InternalReturnObject<List<RegionPo>> ret= this.regionClient.retrieveParentRegionsById(id);
        return ret.getData().stream().map(this::build).collect(Collectors.toList());
    }

    public Region retrieveByName(String name){
        InternalReturnObject<RegionPo> ret=this.regionClient.retriveRegionIdByName(name);
        return CloneFactory.copy(new Region(), ret.getData());
    }
}
