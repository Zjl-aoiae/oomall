package cn.edu.xmu.oomall.shop.mapper.po;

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
@Table(name = "shop_shop")
public class ShopPo {
    @Id
    @Column(name = "id", columnDefinition = "int UNSIGNED not null")
    private Long id;

    @Size(max = 128)
    @Column(name = "name", length = 128)
    private String name;

    @Column(name = "deposit", columnDefinition = "int UNSIGNED")
    private Long deposit;

    @Column(name = "deposit_threshold", columnDefinition = "int UNSIGNED")
    private Long depositThreshold;

    @ColumnDefault("0")
    @Column(name = "status")
    private Byte status;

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

    @Size(max = 512)
    @Column(name = "address", length = 512)
    private String address;

    @Size(max = 64)
    @Column(name = "consignee", length = 64)
    private String consignee;

    @Size(max = 64)
    @Column(name = "mobile", length = 64)
    private String mobile;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "free_threshold", nullable = false)
    private Integer freeThreshold;

    @Column(name = "region_id", columnDefinition = "int UNSIGNED")
    private Long regionId;

}