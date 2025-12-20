package cn.edu.xmu.oomall.aftersale.service.strategies;

import cn.edu.xmu.oomall.aftersale.controller.dto.Confirm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class AftersaleConfirmStrategyFactory {

    private final Map<Confirm, AftersaleConfirmStrategy> strategyMap;

    @Autowired
    public AftersaleConfirmStrategyFactory(List<AftersaleConfirmStrategy> strategies) {
        // 将策略列表转换为Map，key为确认类型
        strategyMap = strategies.stream()
            .flatMap(strategy ->
                List.of(Confirm.values()).stream()
                    .filter(strategy::supports)
                    .map(confirm -> Map.entry(confirm, strategy))
            )
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                Map.Entry::getValue,
                (existing, replacement) -> {
                    throw new IllegalStateException(
                        "多个策略支持同一个Confirm类型: " + existing.getClass() + " 和 " + replacement.getClass()
                    );
                }
            ));
    }

    /**
     * 根据确认类型获取策略
     */
    public AftersaleConfirmStrategy getStrategy(Confirm confirm) {
        AftersaleConfirmStrategy strategy = strategyMap.get(confirm);
        if (strategy == null) {
            throw new IllegalArgumentException("不支持的确认类型: " + confirm);
        }
        return strategy;
    }

    /**
     * 另一种实现：动态查找
     */
    public AftersaleConfirmStrategy findStrategy(Confirm confirm, List<AftersaleConfirmStrategy> strategies) {
        return strategies.stream()
            .filter(strategy -> strategy.supports(confirm))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("未找到对应的策略: " + confirm));
    }
}