package cn.edu.xmu.oomall.aftersale.service.execution;

import cn.edu.xmu.oomall.aftersale.service.ExecuteConfirm;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class repair implements ExecuteConfirm {

    // private final RemoteServiceOrderFeignClient remoteServiceOrderFeignClient;

    @Override
    public void execute() {
        // remoteServiceOrderFeignClient.createServiceOrder(shopId, afterSaleOrderId);
    }
}
