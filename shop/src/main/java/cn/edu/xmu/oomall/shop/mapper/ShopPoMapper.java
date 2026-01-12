package cn.edu.xmu.oomall.shop.mapper;

import cn.edu.xmu.oomall.shop.mapper.po.ShopPo;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShopPoMapper extends JpaRepository<ShopPo, Long> {
    List<ShopPo> findByNameContainingAndStatusIn(String name, List<Byte> status, Pageable pageable);
    List<ShopPo> findByCreator(String creator, Pageable pageable);
}
