package com.digixmed.pdf.utils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * 集合拷贝工具（与 EntityConvertUtils.copyList 等价，保留双实现以兼容原调用点）。
 */
public class MyCollectionUtil extends CollectionUtil {

    public static <T> List<T> copyList(List<?> resourceList, Class<T> classObj) {
        List<T> targetList = new ArrayList<>();
        if (null != resourceList && resourceList.size() > 0) {
            resourceList.forEach(sourceObject -> {
                try {
                    T data = classObj.getDeclaredConstructor().newInstance();
                    BeanUtil.copyProperties(sourceObject, data, true);
                    targetList.add(data);
                } catch (ReflectiveOperationException e) {
                    e.printStackTrace();
                }
            });
            return targetList;
        }
        return targetList;
    }
}
