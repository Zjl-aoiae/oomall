package cn.edu.xmu.oomall.logistics.application;

import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.logistics.domain.UndeliverableRepository;
import cn.edu.xmu.oomall.logistics.domain.bo.Undeliverable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class UndeliverableService {

    private final UndeliverableRepository undeliverableRepository;

    /**
     * 2024-dsg-112
     *
     * @author Hao Chen
     * 新增不可达地区
     */
    public void addUndeliverableRegion(Undeliverable undeliverable, UserToken user) {
        undeliverable = undeliverableRepository.build(undeliverable);
        undeliverableRepository.insert(undeliverable, user);
    }

    /**
     * 2024-dsg-112
     *
     * @author Hao Chen
     * 删除无法配送的地区
     */
    public void deleteUndeliverableRegion(Long regionId, Long logisticsId, UserToken user){
        undeliverableRepository.delete(regionId, logisticsId, user);
    }

    /**
     * 2024-dsg-112
     *
     * @author Hao Chen
     * 获取无法配送的地区
     */
    public List<Undeliverable> retrieveUndeliverableRegion(Long logisticsId, Integer page, Integer pageSize){
        return undeliverableRepository.retrieveByLogisticsId(logisticsId, page, pageSize);
    }
}
