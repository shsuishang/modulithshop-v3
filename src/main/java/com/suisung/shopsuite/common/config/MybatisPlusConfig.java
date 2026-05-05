package com.suisung.shopsuite.common.config;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import com.baomidou.mybatisplus.extension.plugins.inner.BlockAttackInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import com.suisung.shopsuite.common.config.mybatis.PointTypeHandler;
import com.suisung.shopsuite.common.mybatisplus.SqlLogInterceptor;
import com.suisung.shopsuite.common.utils.ContextUtil;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import org.apache.ibatis.type.TypeHandlerRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.util.Arrays;

/**
 * MybatisPlus配置
 *
 * @author Xinze
 * @since 2018-02-22 11:29:28
 */
@EnableTransactionManagement
@Configuration
public class MybatisPlusConfig {

    @Bean
    public SqlLogInterceptor sqlLogInterceptor() {
        return new SqlLogInterceptor();
    }

    @Bean
    public MybatisPlusInterceptor optimisticLockerInnerInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());

        // 3. 防止全表更新/删除插件（生产环境必加）
        BlockAttackInnerInterceptor blockAttackInterceptor =
                new BlockAttackInnerInterceptor();

        interceptor.addInnerInterceptor(blockAttackInterceptor);
        return interceptor;
    }

    @Bean
    public TypeHandlerRegistry typeHandlerRegistry() {
        TypeHandlerRegistry registry = new TypeHandlerRegistry();
        registry.register(Point.class, new PointTypeHandler());
        return registry;
    }

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        // 多租户插件配置
        TenantLineHandler tenantLineHandler = new TenantLineHandler() {
            @Override
            public Expression getTenantId() {
                Integer siteId = ContextUtil.getSiteId();
                return new LongValue(siteId);
            }

            @Override
            public String getTenantIdColumn() {
                return "subsite_id";
            }

            @Override
            public boolean ignoreTable(String tableName) {
                Integer siteId = ContextUtil.getSiteId();

                if (siteId.intValue() == 0) {
                    return true;
                } else {
                    return false || Arrays.asList(
                            "sys_config_type",
                            "sys_config_base",
                            "sys_crontab_base",
                            "sys_district_base",

                            "admin_menu_base",
                            "admin_user_role",
                            "admin_user_admin",

//                            "account_user_base",
//                            "account_user_info",

                            "pay_trade_type",
                            "pt_product_kind",
                            "pt_product_verify",
                            "sys_number_seq",
                            "sys_dictionary",
                            "sys_dictionary_data"
                    ).contains(tableName);
                }
            }
        };

        TenantLineInnerInterceptor tenantLineInnerInterceptor = new TenantLineInnerInterceptor(tenantLineHandler);
        interceptor.addInnerInterceptor(tenantLineInnerInterceptor);

        // 多店铺插件配置 - 店铺
        TenantLineHandler tenantLineHandlerStore = new TenantLineHandler() {
            @Override
            public Expression getTenantId() {
                Integer storeId = ContextUtil.getStoreId();
                if (storeId == null) {
                    return new LongValue(0);
                } else {
                    return new LongValue(storeId);
                }
            }

            @Override
            public String getTenantIdColumn() {
                return "store_id";
            }

            @Override
            public boolean ignoreTable(String tableName) {
                Integer storeId = ContextUtil.getStoreId();

                if (storeId == 0) {
                    return true;
                } else {
                    return !Arrays.asList(
                            "shop_store_express_logistics",
                            "shop_store_shipping_address",
                            "shop_store_transport_type",
                            "pt_product_brand",
                            "pt_product_index",
                            "pt_product_spec_item",
                            "pt_product_comment",
                            "pt_product_item",
                            "admin_user_role",
                            "o2o_chain_base",
                            "pt_product_pricing_policy",
                            "marketing_activity_base",
                            "marketing_activity_item",
                            "pay_user_points_history",
                            "pay_consume_record",
                            "pay_consume_deposit",
                            "pay_consume_trade",
                            "sys_material_gallery",
                            "sys_material_base",
                            "pay_consume_withdraw",
                            "trade_order_info",
                            "trade_order_invoice",
                            "trade_order_return"
                    ).contains(tableName);
                }
            }
        };

        TenantLineInnerInterceptor tenantLineInnerInterceptorStore = new TenantLineInnerInterceptor(tenantLineHandlerStore);
        interceptor.addInnerInterceptor(tenantLineInnerInterceptorStore);

        // 分页插件配置
        PaginationInnerInterceptor paginationInnerInterceptor = new PaginationInnerInterceptor();
        interceptor.addInnerInterceptor(paginationInnerInterceptor);

        return interceptor;
    }
}
