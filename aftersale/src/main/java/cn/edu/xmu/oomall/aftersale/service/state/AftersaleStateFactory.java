package cn.edu.xmu.oomall.aftersale.service.state;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import static cn.edu.xmu.oomall.aftersale.service.state.AftersaleStatus.*;

/**
 * 状态工厂：根据当前状态分发到对应的取消处理策略。
 */
@Component
public class AftersaleStateFactory {

    private final List<AftersaleState> states = new ArrayList<>();

    public AftersaleStateFactory() {
        // 顾客未审核阶段，写入顾客原因
        states.add(new CancelableState(NEW, true));
        // 商家已介入的几个可取消状态，写入商家原因
        states.add(new CancelableState(REFUND_PENDING, false));
        states.add(new CancelableState(RETURN_PENDING, false));
        states.add(new CancelableState(SERVICE_PENDING, false));
    }

    public AftersaleState from(Integer status) {
        // 按状态匹配策略，未命中则抛出“不可取消”业务异常
        return states.stream()
                .filter(state -> state.supports(status))
                .findFirst()
                .orElseThrow(() -> new BusinessException(ReturnNo.AFTERSALE_CANCEL_NOT_ALLOWED));
    }
}
