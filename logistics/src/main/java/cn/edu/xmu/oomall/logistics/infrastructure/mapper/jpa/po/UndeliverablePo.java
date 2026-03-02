package cn.edu.xmu.oomall.logistics.infrastructure.mapper.jpa.po;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "logistics_undeliverable")
public class UndeliverablePo {
    @Id
    @Column(name = "id", columnDefinition = "int UNSIGNED not null")
    private Long id;

    @Column(name = "region_id", columnDefinition = "int UNSIGNED not null")
    private Long regionId;

    @NotNull
    @Column(name = "begin_time", nullable = false)
    private Instant beginTime;

    @NotNull
    @Column(name = "end_time", nullable = false)
    private Instant endTime;

    @Size(max = 128)
    @Column(name = "creator", length = 128)
    private String creator;

    @Size(max = 128)
    @Column(name = "modifier", length = 128)
    private String modifier;

    @NotNull
    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "gmt_create", nullable = false)
    private Instant gmtCreate;

    @Column(name = "gmt_modified")
    private Instant gmtModified;

    @Column(name = "logistics_id", columnDefinition = "int UNSIGNED")
    private Long logisticsId;

}