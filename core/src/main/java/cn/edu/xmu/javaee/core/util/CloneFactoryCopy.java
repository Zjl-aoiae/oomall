package cn.edu.xmu.javaee.core.util;

@FunctionalInterface
public interface CloneFactoryCopy<T,K> {
    T apply(K k);
}
