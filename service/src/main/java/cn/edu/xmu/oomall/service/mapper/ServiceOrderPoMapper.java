package cn.edu.xmu.oomall.service.mapper;


import cn.edu.xmu.oomall.service.mapper.po.ServiceOrderPo;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 服务单JPA Mapper接口
 * 继承JpaRepository，获得默认的CRUD方法（findById、save、delete等）
 */
public interface ServiceOrderPoMapper extends JpaRepository<ServiceOrderPo, Long> {

    /**
     * 根据服务ID查询服务单（分页）
     * @param serviceId 服务ID
     * @param pageable 分页参数（页码、每页大小）
     * @return 服务单Po列表
     */
    List<ServiceOrderPo> findByServiceId(@Param("serviceId") Long serviceId, Pageable pageable);

    /**
     * 根据服务单号（模糊匹配）和状态列表查询服务单（分页）
     * @param serviceSN 服务单号（模糊匹配，对应SQL的LIKE %serviceSN%）
     * @param statusList 状态列表（对应SQL的IN）
     * @param pageable 分页参数
     * @return 服务单Po列表
     */
    List<ServiceOrderPo> findByServiceSNContainingAndStatusIn(@Param("serviceSN") String serviceSN,
                                                              @Param("statusList") List<Byte> statusList,
                                                              Pageable pageable);

    /**
     * 【可选】自定义SQL查询（示例：根据创建人ID查询服务单）
     * @param creatorId 创建人ID
     * @param pageable 分页参数
     * @return 服务单Po列表
     */
    List<ServiceOrderPo> findByCreatorId(@Param("creatorId") Long creatorId, Pageable pageable);

    ServiceOrderPo selectById(Long id);

    /**
     * 父接口JpaRepository已自带以下核心方法，无需重复定义：
     * 1. Optional<ServiceOrderPo> findById(Long id); // 根据ID查询
     * 2. <S extends ServiceOrderPo> S save(S entity); // 新增/更新（根据ID是否存在判断）
     * 3. List<ServiceOrderPo> findAll(); // 查询所有
     * 4. void deleteById(Long id); // 根据ID删除
     */
}