//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.mapper.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "aftersale_history")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class HistoryPo {
    @Id
    // 不使用自动生成，因为代码中使用 SnowFlakeIdWorker 手动设置 ID
    private Long id;

    private Long aftersaleId;

    private String content;

    private Long creatorId;

    private String creatorName;

    private Long modifierId;

    private String modifierName;

    private LocalDateTime gmtCreate;

    private LocalDateTime gmtModified;
}


