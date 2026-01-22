package cn.edu.xmu.oomall.payment.infrastructure.mapper;

import cn.edu.xmu.oomall.payment.infrastructure.mapper.po.PayTransPo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.Instant;
import java.util.Optional;

public interface PayTransPoMapper extends JpaRepository<PayTransPo, Long>, JpaSpecificationExecutor<PayTransPo> {
    Optional<PayTransPo> findByOutNo(String outNo);
    Page<PayTransPo> findByAccountIdAndStatusAndSuccessTimeBefore(Long accountId, Byte status, Instant successTime, Pageable pageable);
}
