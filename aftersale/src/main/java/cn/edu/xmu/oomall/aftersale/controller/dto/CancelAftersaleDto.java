package cn.edu.xmu.oomall.aftersale.controller.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 取消售后请求体，避免原因出现在路径中。
 */
@Data
@NoArgsConstructor
public class CancelAftersaleDto {

    @NotBlank
    @Size(max = 200)
    private String reason;
}
