package cn.edu.xmu.oomall.freight.infrastructure.mapper;

import cn.edu.xmu.oomall.freight.infrastructure.mapper.po.TemplatePo;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

public interface TemplatePoMapper extends JpaRepository<TemplatePo, Long>{

    List<TemplatePo> findByShopId(Long shopId, Pageable pageable);

    List<TemplatePo> findByNameAndShopId(String name, Long shopId, Pageable pageable);
    
    /**
     * 查找店铺下所有默认模板（用于取消默认）
     * @param shopId 店铺ID
     * @param defaultModel 默认标志（1为默认）
     * @return 默认模板列表
     */
    List<TemplatePo> findByShopIdAndDefaultModel(Long shopId, Byte defaultModel);
}
