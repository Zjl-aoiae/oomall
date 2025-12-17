package cn.edu.xmu.javaee.core.util;

import java.beans.PropertyDescriptor;
import java.util.Objects;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;

/**
 * Simple bean copier used by modules without generated clone helpers.
 */
public final class CloneFactory {
    private CloneFactory() {
    }

    public static <T, S> T copy(T target, S source) {
        if (Objects.isNull(source) || Objects.isNull(target)) {
            return target;
        }
        BeanUtils.copyProperties(source, target);
        return target;
    }

    public static <T, S> T copyNotNull(T target, S source) {
        if (Objects.isNull(source) || Objects.isNull(target)) {
            return target;
        }
        BeanUtils.copyProperties(source, target, getNullPropertyNames(source));
        return target;
    }

    private static String[] getNullPropertyNames(Object source) {
        BeanWrapper src = new BeanWrapperImpl(source);
        return java.util.Arrays.stream(src.getPropertyDescriptors())
                .map(PropertyDescriptor::getName)
                // Skip properties without readable getters to avoid BeanWrapper errors
                .filter(name -> src.isReadableProperty(name))
                .filter(name -> Objects.isNull(src.getPropertyValue(name)))
                .toArray(String[]::new);
    }
}
