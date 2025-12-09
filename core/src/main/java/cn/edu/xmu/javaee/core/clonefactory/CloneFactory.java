package cn.edu.xmu.javaee.core.clonefactory;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

public class CloneFactory {

    // 定义需要忽略的内部字段，防止 copy 时报错
    private static final String[] IGNORE_PROPERTIES = new String[]{"regionDao", "parentRegion", "class"};

    public static <T> T copy(T target, Object source) {
        if (source == null || target == null) {
            return null;
        }
        // 修改点：传入 IGNORE_PROPERTIES
        BeanUtils.copyProperties(source, target, IGNORE_PROPERTIES);
        return target;
    }

    public static <T> T copyNotNull(T target, Object source) {
        if (source == null || target == null) {
            return null;
        }
        // 获取值为 null 的属性
        String[] nullProperties = getNullPropertyNames(source);

        // 合并 null 属性和需要忽略的属性
        String[] allIgnore = Stream.concat(Stream.of(nullProperties), Stream.of(IGNORE_PROPERTIES))
                .toArray(String[]::new);

        BeanUtils.copyProperties(source, target, allIgnore);
        return target;
    }

    private static String[] getNullPropertyNames(Object source) {
        final BeanWrapper src = new BeanWrapperImpl(source);
        java.beans.PropertyDescriptor[] pds = src.getPropertyDescriptors();

        Set<String> emptyNames = new HashSet<>();
        for (java.beans.PropertyDescriptor pd : pds) {
            // 防止访问 regionDao 导致报错
            if ("regionDao".equals(pd.getName()) || "parentRegion".equals(pd.getName())) {
                continue;
            }
            Object srcValue = src.getPropertyValue(pd.getName());
            if (srcValue == null) {
                emptyNames.add(pd.getName());
            }
        }
        String[] result = new String[emptyNames.size()];
        return emptyNames.toArray(result);
    }
}