//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.mapper.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "aftersale_aftersale")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class AftersalePo {
    @Id
    // 不使用自动生成，因为代码中使用 SnowFlakeIdWorker 手动设置 ID
    private Long id;

    private Long orderItemId;

    private Long customerId;

    private Long shopId;

    private String aftersaleSn;

    private Byte type;

    private String reason;

    private String conclusion;

    private Long quantity;

    private Long regionId;

    private String address;

    private String consignee;

    private String mobile;

    private Byte status;

    private Long serviceId;

    private String serialNo;

    private String name;

    private Long creatorId;

    private String creatorName;

    private Long modifierId;

    private String modifierName;

    private LocalDateTime gmtCreate;

    private LocalDateTime gmtModified;

    private Byte inArbitrated;
}


