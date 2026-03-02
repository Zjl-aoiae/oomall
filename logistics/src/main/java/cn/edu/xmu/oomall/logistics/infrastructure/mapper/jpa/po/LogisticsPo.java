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
@Table(name = "logistics_logistics")
public class LogisticsPo {
    @Id
    @Column(name = "id", columnDefinition = "int UNSIGNED not null")
    private Long id;

    @Size(max = 128)
    @NotNull
    @Column(name = "name", nullable = false, length = 128)
    private String name;

    @Size(max = 64)
    @NotNull
    @Column(name = "app_id", nullable = false, length = 64)
    private String appId;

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

    @Size(max = 128)
    @Column(name = "sn_pattern", length = 128)
    private String snPattern;

    @Size(max = 128)
    @Column(name = "secret", length = 128)
    private String secret;

    @Size(max = 64)
    @Column(name = "logistics_class", length = 64)
    private String logisticsClass;

    @Size(max = 128)
    @Column(name = "app_account", length = 128)
    private String appAccount;

}