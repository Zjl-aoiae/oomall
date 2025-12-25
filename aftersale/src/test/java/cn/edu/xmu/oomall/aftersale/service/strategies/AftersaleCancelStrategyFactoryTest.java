package cn.edu.xmu.oomall.aftersale.service.strategies;

import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import cn.edu.xmu.oomall.aftersale.service.CancelOperator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AftersaleCancelStrategyFactoryTest {

    @Test
    @DisplayName("按状态选择对应取消策略")
    void getStrategyReturnsMatch() {
        AftersaleCancelStrategy strategy = new StubStrategy(2);
        AftersaleCancelStrategyFactory factory = new AftersaleCancelStrategyFactory(List.of(strategy));

        AftersaleCancelStrategy picked = factory.getStrategy(2);

        assertThat(picked).isSameAs(strategy);
    }

    @Test
    @DisplayName("不支持的状态抛出 IllegalArgumentException")
    void unsupportedStatusThrows() {
        AftersaleCancelStrategyFactory factory = new AftersaleCancelStrategyFactory(List.of(new StubStrategy(1)));

        assertThatThrownBy(() -> factory.getStrategy(99))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("不支持取消");
    }

    @Test
    @DisplayName("同一状态存在两个策略时抛出冲突异常")
    void duplicateStrategyThrows() {
        AftersaleCancelStrategyFactory factory;
        assertThatThrownBy(() -> new AftersaleCancelStrategyFactory(List.of(new StubStrategy(1), new StubStrategy(1))))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("多个取消策略支持同一状态");
    }

    private static class StubStrategy implements AftersaleCancelStrategy {
        private final int supported;

        StubStrategy(int supported) {
            this.supported = supported;
        }

        @Override
        public boolean supports(Integer status) {
            return supported == status;
        }

        @Override
        public void execute(AftersaleOrder aftersaleOrder, String reason, CancelOperator operator) {
            // no-op for test
        }
    }
}
