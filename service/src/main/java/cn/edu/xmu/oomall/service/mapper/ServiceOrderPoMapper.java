//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.service.mapper;

import cn.edu.xmu.oomall.service.mapper.po.ServiceOrderPo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ServiceOrderPoMapper extends JpaRepository<ServiceOrderPo, Long> {

    Page<ServiceOrderPo> findByShopId(Long shopId, Pageable pageable);

    Page<ServiceOrderPo> findByShopIdAndStatus(Long shopId, Byte status, Pageable pageable);

    Page<ServiceOrderPo> findByMaintainerId(Long maintainerId, Pageable pageable);

    Page<ServiceOrderPo> findByMaintainerIdAndStatus(Long maintainerId, Byte status, Pageable pageable);

    Optional<ServiceOrderPo> findByIdAndShopId(Long id, Long shopId);

    Optional<ServiceOrderPo> findByIdAndMaintainerId(Long id, Long maintainerId);
}

