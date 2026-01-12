//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.region.controller.dto;

import cn.edu.xmu.javaee.core.clonefactory.CopyTo;
import cn.edu.xmu.javaee.core.validation.NewGroup;
import cn.edu.xmu.oomall.region.dao.bo.Region;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;


/**
 * 地区数据传输对象，用于从前端接收数据
 */
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@CopyTo(Region.class)
@Data
public class RegionDto {
    @NotBlank(message = "Region.name_not_null", groups = {NewGroup.class})
    private String name;
    @NotBlank(message = "Region.shortName_not_null", groups = {NewGroup.class})
    private String shortName;
    @NotBlank(message = "Region.mergerName_not_null", groups = {NewGroup.class})
    private String mergerName;
    @NotBlank(message = "Region.pinyin_not_null", groups = {NewGroup.class})
    private String pinyin;
    @NotNull(message = "Region.lng_not_null", groups = {NewGroup.class})
    private Double lng;
    @NotNull(message = "Region.lat_not_null", groups = {NewGroup.class})
    private Double lat;
    @NotBlank(message = "Region.areaCode_not_null", groups = {NewGroup.class})
    private String areaCode;
    @NotBlank(message = "Region.zipCode_not_null", groups = {NewGroup.class})
    private String zipCode;
    @NotBlank(message = "Region.cityCode_not_null", groups = {NewGroup.class})
    private String cityCode;
}
