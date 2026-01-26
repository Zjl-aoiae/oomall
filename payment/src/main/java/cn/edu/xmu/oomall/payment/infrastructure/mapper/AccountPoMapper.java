package cn.edu.xmu.oomall.payment.infrastructure.mapper;

import cn.edu.xmu.oomall.payment.infrastructure.mapper.po.AccountPo;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountPoMapper extends JpaRepository<AccountPo, Long> {
    List<AccountPo> findByShopId(Long shopId, Pageable pageable);
    List<AccountPo> findByChannelId(Long channelId, Pageable pageable);
}
