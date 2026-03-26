package com.mzstarter.feignapi.fallback;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public abstract class GlobalFeignFallbackFactory<T> implements FallbackFactory<T> {

    @Override
    public T create(Throwable throwable) {
        log.error("Feign 调用异常：", throwable);
        return buildFallback();
    }

    protected abstract T buildFallback();
}