package cn.edu.xmu.oomall.freight.infrastructure.mapper;

import cn.edu.xmu.oomall.freight.infrastructure.mapper.po.TemplateRegionPo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface TemplateRegionPoMapper extends JpaRepository<TemplateRegionPo, Long> {
    List<TemplateRegionPo> findByRegionTemplateId(Long regionTemplateId);
    @Transactional
    void deleteAllByRegionTemplateId(Long regionTemplateId);
}
