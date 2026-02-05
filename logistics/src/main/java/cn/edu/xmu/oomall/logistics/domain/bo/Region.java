package cn.edu.xmu.oomall.logistics.domain.bo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.oomall.logistics.domain.openfeign.RegionRepository;
import cn.edu.xmu.oomall.logistics.infrastructure.openfeign.po.RegionPo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import java.util.List;
import java.util.Objects;

/**
 * @author 张宁坚
 * @Task 2023-dgn3-005
 */
@ToString
@NoArgsConstructor
@CopyFrom({RegionPo.class})
@Setter
public class Region {

    @Getter
    private Long id;

    /**
     * 名称
     */
    @Getter
    private String name;

    @ToString.Exclude
    @JsonIgnore
    private RegionRepository regionRepository;

    public List<Region> getAncestors(){
        List<Region> ret=null;
        if(Objects.nonNull(this.regionRepository)){
            ret=this.regionRepository.retrieveParentRegionsById(this.id);
        }
        return ret;
    }
}
