//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.service.mapper.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "service_service")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ServiceOrderPo {
    @Id
    // 不使用自动生成，因为代码中使用 SnowFlakeIdWorker 手动设置 ID
    private Long id;

    private Long maintainerId;

    private Long shopId;

    private Long productId;

    private String serialNo;

    private Byte type;

    private String description;

    private Long regionId;

    private String address;

    private String consignee;

    private String mobile;

    private Byte status;

    private String result;

    private String maintainerName;

    private String maintainerMobile;

    private Long creatorId;

    private String creatorName;

    private Long modifierId;

    private String modifierName;

    private LocalDateTime gmtCreate;

    private LocalDateTime gmtModified;
}

