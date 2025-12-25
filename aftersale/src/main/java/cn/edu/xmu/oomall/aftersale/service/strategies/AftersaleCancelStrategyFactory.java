package cn.edu.xmu.oomall.aftersale.service.strategies;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 新增：售后取消策略工厂，按状态选择对应策略。
 */
@Component
public class AftersaleCancelStrategyFactory {

    private final Map<Integer, AftersaleCancelStrategy> strategyMap;

    @Autowired
    public AftersaleCancelStrategyFactory(List<AftersaleCancelStrategy> strategies) {
        // 将策略列表转换为以状态为键的 Map，保证一个状态只有一个策略
        this.strategyMap = strategies.stream()
                .flatMap(strategy ->
                        List.of(0, 1, 2, 3, 4, 5).stream()
                                .filter(strategy::supports)
                                .map(status -> Map.entry(status, strategy))
                )
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (existing, replacement) -> {
                            throw new IllegalStateException("多个取消策略支持同一状态: " + existing.getClass() + " 与 " + replacement.getClass());
                        }
                ));
    }

    /**
     * 新增：根据当前状态获取取消策略。
     */
    public AftersaleCancelStrategy getStrategy(Integer status) {
        AftersaleCancelStrategy strategy = strategyMap.get(status);
        if (strategy == null) {
            throw new IllegalArgumentException("当前状态不支持取消: " + status);
        }
        return strategy;
    }
}
