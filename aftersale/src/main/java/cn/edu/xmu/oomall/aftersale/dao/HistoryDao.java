//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.dao;

import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.SnowFlakeIdWorker;
import cn.edu.xmu.oomall.aftersale.dao.bo.History;
import cn.edu.xmu.oomall.aftersale.mapper.HistoryPoMapper;
import cn.edu.xmu.oomall.aftersale.mapper.po.HistoryPo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 售后轨迹数据访问对象
 */
@Repository
@Slf4j
public class HistoryDao {

    private final HistoryPoMapper historyPoMapper;
    private final SnowFlakeIdWorker snowFlakeIdWorker;

    @Autowired
    @Lazy
    public HistoryDao(HistoryPoMapper historyPoMapper, SnowFlakeIdWorker snowFlakeIdWorker) {
        this.historyPoMapper = historyPoMapper;
        this.snowFlakeIdWorker = snowFlakeIdWorker;
    }

    /**
     * 构建BO对象
     */
    private History build(HistoryPo po) {
        return CloneFactory.copy(new History(), po);
    }

    /**
     * 根据售后单ID查询轨迹列表
     */
    public List<History> retrieveByAftersaleId(Long aftersaleId, Integer page, Integer pageSize) {
        log.debug("retrieveByAftersaleId: aftersaleId = {}, page = {}, pageSize = {}", aftersaleId, page, pageSize);
        Pageable pageable = PageRequest.of(page - 1, pageSize);
        List<HistoryPo> pos = this.historyPoMapper.findByAftersaleId(aftersaleId, pageable).getContent();
        return pos.stream().map(this::build).collect(Collectors.toList());
    }

    /**
     * 插入轨迹记录
     */
    public History insert(Long aftersaleId, String content, UserToken userToken) {
        History history = new History();
        history.setId(snowFlakeIdWorker.nextId());
        history.setAftersaleId(aftersaleId);
        history.setContent(content);
        history.setCreatorId(userToken.getId());
        history.setCreatorName(userToken.getName());
        history.setGmtCreate(LocalDateTime.now());
        HistoryPo po = CloneFactory.copy(new HistoryPo(), history);
        log.debug("insert: po = {}", po);
        this.historyPoMapper.save(po);
        return history;
    }
}


