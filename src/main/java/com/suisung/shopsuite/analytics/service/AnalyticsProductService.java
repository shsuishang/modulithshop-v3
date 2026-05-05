package com.suisung.shopsuite.analytics.service;

import com.suisung.shopsuite.analytics.model.input.AnalyticsProductInput;
import com.suisung.shopsuite.analytics.model.output.AnalyticsNumOutput;

public interface AnalyticsProductService {
    /**
     * 商品数量
     *
     * @return
     */
    AnalyticsNumOutput getProductDashboardNum(AnalyticsProductInput input);
}
