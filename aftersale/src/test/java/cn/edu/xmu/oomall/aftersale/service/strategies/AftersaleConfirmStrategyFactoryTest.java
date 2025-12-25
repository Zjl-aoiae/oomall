package cn.edu.xmu.oomall.aftersale.service.strategies;

import cn.edu.xmu.oomall.aftersale.controller.dto.Confirm;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AftersaleConfirmStrategyFactoryTest {

    @Test
    @DisplayName("按确认类型选择对应策略")
    void getStrategyReturnsMatch() {
        AftersaleConfirmStrategy strategy = new StubConfirmStrategy(Confirm.RefundOnly);
        AftersaleConfirmStrategyFactory factory = new AftersaleConfirmStrategyFactory(List.of(strategy));

        assertThat(factory.getStrategy(Confirm.RefundOnly)).isSameAs(strategy);
    }

    @Test
    @DisplayName("未找到策略时抛出 IllegalArgumentException")
    void unsupportedConfirmThrows() {
        AftersaleConfirmStrategyFactory factory = new AftersaleConfirmStrategyFactory(List.of(new StubConfirmStrategy(Confirm.Reject)));

        assertThatThrownBy(() -> factory.getStrategy(Confirm.Service))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("不支持的确认类型");
    }

    @Test
    @DisplayName("findStrategy 未找到对应策略时抛 IllegalArgumentException")
    void findStrategyThrowsWhenMissing() {
        AftersaleConfirmStrategyFactory factory = new AftersaleConfirmStrategyFactory(List.of(new StubConfirmStrategy(Confirm.Reject)));

        assertThatThrownBy(() -> factory.findStrategy(Confirm.Service, List.of(new StubConfirmStrategy(Confirm.Reject))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("未找到对应的策略");
    }

    @Test
    @DisplayName("同一确认类型存在两个策略时抛出冲突异常")
    void duplicateConfirmThrows() {
        assertThatThrownBy(() -> new AftersaleConfirmStrategyFactory(List.of(
                new StubConfirmStrategy(Confirm.Service),
                new StubConfirmStrategy(Confirm.Service)
        )))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("多个策略支持同一个Confirm类型");
    }

    @Test
    @DisplayName("findStrategy 可从列表中动态查找")
    void findStrategyWorks() {
        AftersaleConfirmStrategyFactory factory = new AftersaleConfirmStrategyFactory(List.of(new StubConfirmStrategy(Confirm.RefundAndReturn)));
        AftersaleConfirmStrategy result = factory.findStrategy(Confirm.RefundAndReturn, List.of(new StubConfirmStrategy(Confirm.RefundAndReturn)));
        assertThat(result.supports(Confirm.RefundAndReturn)).isTrue();
    }

    private static class StubConfirmStrategy implements AftersaleConfirmStrategy {
        private final Confirm supported;

        StubConfirmStrategy(Confirm supported) {
            this.supported = supported;
        }

        @Override
        public boolean supports(Confirm confirm) {
            return supported == confirm;
        }

        @Override
        public void execute(cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder aftersaleOrder, cn.edu.xmu.oomall.aftersale.controller.dto.ConfirmDto dto) {
            // no-op for test
        }
    }
}
