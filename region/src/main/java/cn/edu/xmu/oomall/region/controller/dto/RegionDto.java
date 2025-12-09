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
    @NotBlank(message = "{region.name.notnull}", groups = {NewGroup.class})
    private String name;

    @NotBlank(message = "{region.shortname.notnull}", groups = {NewGroup.class})
    private String shortName;

    @NotBlank(message = "{region.mergername.notnull}", groups = {NewGroup.class})
    private String mergerName;

    @NotBlank(message = "{region.pinyin.notnull}", groups = {NewGroup.class})
    private String pinyin;

    @NotNull(message = "{region.lng.notnull}", groups = {NewGroup.class})
    private Double lng;

    @NotNull(message = "{region.lat.notnull}", groups = {NewGroup.class})
    private Double lat;

    @NotBlank(message = "{region.areacode.notnull}", groups = {NewGroup.class})
    private String areaCode;

    @NotBlank(message = "{region.zipcode.notnull}", groups = {NewGroup.class})
    private String zipCode;

    @NotBlank(message = "{region.citycode.notnull}", groups = {NewGroup.class})
    private String cityCode;
}
