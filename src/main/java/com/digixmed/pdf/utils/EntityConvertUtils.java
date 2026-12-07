package com.digixmed.pdf.utils;

import cn.hutool.core.bean.BeanUtil;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Bean 拷贝工具。
 */
@Component
public class EntityConvertUtils {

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

    public static <T> T copyTargetObject(Object resourceObject, Class<T> classObj) {
        if (null != resourceObject) {
            try {
                T data = classObj.getDeclaredConstructor().newInstance();
                BeanUtil.copyProperties(resourceObject, data);
                return data;
            } catch (ReflectiveOperationException e) {
                e.printStackTrace();
            }
        }
        return null;
    }
}
