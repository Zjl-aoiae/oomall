package cn.edu.xmu.oomall.shop.mapper.po

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import org.hibernate.annotations.ColumnDefault
import java.time.Instant

@Entity
@Table(name = "shop_shop")
open class ShopPo {
    @Id
    @Column(name = "id", columnDefinition = "int UNSIGNED not null")
    open var id: Long? = null

    @Size(max = 128)
    @Column(name = "name", length = 128)
    open var name: String? = null

    @Column(name = "deposit", columnDefinition = "int UNSIGNED")
    open var deposit: Long? = null

    @Column(name = "deposit_threshold", columnDefinition = "int UNSIGNED")
    open var depositThreshold: Long? = null

    @ColumnDefault("0")
    @Column(name = "status")
    open var status: Byte? = null

    @Size(max = 128)
    @Column(name = "creator", length = 128)
    open var creator: String? = null

    @Size(max = 128)
    @Column(name = "modifier", length = 128)
    open var modifier: String? = null

    @NotNull
    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "gmt_create", nullable = false)
    open var gmtCreate: Instant? = null

    @Column(name = "gmt_modified")
    open var gmtModified: Instant? = null

    @Size(max = 512)
    @Column(name = "address", length = 512)
    open var address: String? = null

    @Size(max = 64)
    @Column(name = "consignee", length = 64)
    open var consignee: String? = null

    @Size(max = 64)
    @Column(name = "mobile", length = 64)
    open var mobile: String? = null

    @NotNull
    @ColumnDefault("0")
    @Column(name = "free_threshold", nullable = false)
    open var freeThreshold: Int? = null

    @Column(name = "region_id", columnDefinition = "int UNSIGNED")
    open var regionId: Long? = null
}