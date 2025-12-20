//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.mapper;

import cn.edu.xmu.oomall.aftersale.mapper.po.AftersalePo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AftersalePoMapper extends JpaRepository<AftersalePo, Long> {

    Page<AftersalePo> findByCustomerId(Long customerId, Pageable pageable);

    Page<AftersalePo> findByCustomerIdAndType(Long customerId, Byte type, Pageable pageable);

    Page<AftersalePo> findByCustomerIdAndStatus(Long customerId, Byte status, Pageable pageable);

    Page<AftersalePo> findByCustomerIdAndTypeAndStatus(Long customerId, Byte type, Byte status, Pageable pageable);

    Page<AftersalePo> findByShopId(Long shopId, Pageable pageable);

    Page<AftersalePo> findByShopIdAndType(Long shopId, Byte type, Pageable pageable);

    Page<AftersalePo> findByShopIdAndStatus(Long shopId, Byte status, Pageable pageable);

    Page<AftersalePo> findByShopIdAndTypeAndStatus(Long shopId, Byte type, Byte status, Pageable pageable);

    Page<AftersalePo> findByShopIdAndGmtCreateBetween(Long shopId, LocalDateTime beginTime, LocalDateTime endTime, Pageable pageable);

    Page<AftersalePo> findByShopIdAndTypeAndGmtCreateBetween(Long shopId, Byte type, LocalDateTime beginTime, LocalDateTime endTime, Pageable pageable);

    Page<AftersalePo> findByShopIdAndStatusAndGmtCreateBetween(Long shopId, Byte status, LocalDateTime beginTime, LocalDateTime endTime, Pageable pageable);

    Page<AftersalePo> findByShopIdAndTypeAndStatusAndGmtCreateBetween(Long shopId, Byte type, Byte status, LocalDateTime beginTime, LocalDateTime endTime, Pageable pageable);

    Optional<AftersalePo> findByIdAndCustomerId(Long id, Long customerId);

    Optional<AftersalePo> findByIdAndShopId(Long id, Long shopId);

    List<AftersalePo> findByOrderItemId(Long orderItemId);
}


