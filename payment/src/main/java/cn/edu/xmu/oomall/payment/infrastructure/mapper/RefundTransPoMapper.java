package cn.edu.xmu.oomall.payment.infrastructure.mapper;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import cn.edu.xmu.oomall.payment.infrastructure.mapper.po.RefundTransPo;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RefundTransPoMapper extends JpaRepository<RefundTransPo, Long>, JpaSpecificationExecutor<RefundTransPo> {
    Page<RefundTransPo> findByPayTransId(Long payTransId, Pageable pageable);
}
