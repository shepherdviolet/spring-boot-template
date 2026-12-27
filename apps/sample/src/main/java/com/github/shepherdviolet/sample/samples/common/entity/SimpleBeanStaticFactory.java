package com.github.shepherdviolet.sample.samples.common.entity;

public class SimpleBeanStaticFactory {

    public static SimpleBean newSimpleBean(String name) {
        return new SimpleBeanImpl(name);
    }

}
