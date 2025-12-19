package cn.edu.xmu.oomall.aftersale.mapper; // 新包名

import cn.edu.xmu.oomall.aftersale.mapper.po.Aftersale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface AftersaleRepository extends JpaRepository<Aftersale, Long> {

    @Override
    Optional<Aftersale> findById(Long id);
}