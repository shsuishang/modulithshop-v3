package com.suisung.shopsuite.common.utils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.suisung.shopsuite.account.model.entity.UserBase;
import com.suisung.shopsuite.common.api.ResultCode;
import com.suisung.shopsuite.common.consts.ConstantRole;
import com.suisung.shopsuite.common.exception.BusinessException;
import com.suisung.shopsuite.common.web.ContextUser;
import com.suisung.shopsuite.sys.repository.CurrencyBaseRepository;
import com.suisung.shopsuite.sys.service.ConfigBaseService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Locale;

import static com.suisung.shopsuite.common.consts.ConstantJwt.TOKEN_EXPIRED_CODE;
import static com.suisung.shopsuite.common.utils.I18nUtil.__;

@Component
@Slf4j
public class ContextUtil {
    @Resource
    private ConfigBaseService configBaseService;
    private static ConfigBaseService staticConfigBaseService;

    @Resource
    private CurrencyBaseRepository currencyBaseRepository;

    private static CurrencyBaseRepository staticCurrencyBaseRepository;

    @PostConstruct
    public void init() {
        ContextUtil.staticConfigBaseService = configBaseService;
        ContextUtil.staticCurrencyBaseRepository = currencyBaseRepository;
    }


    /**
     * 获取当前登录用户
     *
     * @return
     */
    public static ContextUser getLoginUser() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null) {
                Object object = authentication.getPrincipal();
                if (object instanceof UserBase) {
                    ContextUser contextUser = BeanUtil.copyProperties(object, ContextUser.class);
                    return contextUser;
                }
            }
        } catch (Exception e) {
            //System.out.println(e.getMessage());
        }

        return null;
    }

    /**
     * 获取当前登录的userId
     *
     * @return userId
     */
    public static ContextUser checkLoginUser() {
        ContextUser loginUser = getLoginUser();

        if (loginUser == null) {
            throw new BusinessException(ResultCode.NEED_LOGIN);
        }

        return loginUser == null ? null : loginUser;
    }

    /**
     * 获取当前登录的userId
     *
     * @return userId
     */
    public static Integer getLoginUserId() {
        ContextUser loginUser = getLoginUser();
        return loginUser == null ? null : loginUser.getUserId();
    }

    /**
     * 获取当前登录的userId
     *
     * @return userId
     */
    public static Integer checkLoginUserId() {
        ContextUser loginUser = getLoginUser();

        if (loginUser == null) {
            throw new BusinessException(TOKEN_EXPIRED_CODE, __("请重新登录"));
        } else {

        }

        return loginUser.getUserId();
    }

    /**
     * 取得需要翻译的语言
     *
     * @return null 不翻译
     */
    public static String getToLang() {
        if (!staticConfigBaseService.getConfig("auto_translate_enable", false)) {
            return null;
        }

        return getCurrentLang();
    }

    /**
     * 取得当前语言
     *
     * @return null 不翻译
     */
    public static String getCurrentLang() {

        Locale locale = LocaleContextHolder.getLocale();
        if (ObjectUtil.isEmpty(locale)) {
            return null;
        }

        //判断有效后台设置语言包  staticCurrencyBaseRepository
        if (!staticCurrencyBaseRepository.ifEffective(locale.getLanguage() + "-" + locale.getCountry())) {
            return null;
        }

        ContextUser user = ContextUtil.getLoginUser();

        if (locale.equals(Locale.SIMPLIFIED_CHINESE) || (user != null && user.getClientId().equals(1))) {
            return null;
        }

        //locale.toLanguageTag().replace("-", "_");
        String to = locale.getLanguage() + "_" + locale.getCountry();
        return to;
    }

    /**
     * 获取当前登录用户的租户id
     *
     * @return Integer
     */
    public static Integer getSiteId() {
        Integer siteId = 0;

        try {
            HttpServletRequest request = HttpServletUtils.getRequest();
            String requestURI = request.getRequestURI();

            //后台根据 用户
            if (requestURI.startsWith("/manage")) {
                ContextUser loginUser = ContextUtil.getLoginUser();

                //管理员 放行
                if (loginUser.getRoleId().intValue() == ConstantRole.ROLE_ADMIN) {

                } else if (loginUser.getRoleId().intValue() == ConstantRole.ROLE_SITE) {
                    siteId = loginUser.getSiteId();
                } else {

                }
            } else if (requestURI.startsWith("/front")) {
                siteId = RequestUtil.getParameter("site_id", 0);
            } else {
            }
        } catch (Exception e) {
        }

        return siteId;
    }

    /**
     * 获取当前店铺编号
     *
     * @return Integer
     */
    public static Integer getStoreId() {
        Integer storeId = 0;

        try {
            HttpServletRequest request = HttpServletUtils.getRequest();
            String requestURI = request.getRequestURI();

            //后台根据 用户
            if (requestURI.startsWith("/manage")) {
                ContextUser loginUser = ContextUtil.getLoginUser();

                //管理员 放行
                if (loginUser.getRoleId().intValue() == ConstantRole.ROLE_ADMIN) {
                } else if (loginUser.getRoleId().intValue() == ConstantRole.ROLE_SITE) {
                } else if (loginUser.getRoleId().intValue() == ConstantRole.ROLE_CHAIN) {
                } else if (loginUser.getRoleId().intValue() == ConstantRole.ROLE_SELLER) {
                    storeId = loginUser.getStoreId();
                }
            } else if (requestURI.startsWith("/front")) {
                storeId = RequestUtil.getParameter("store_id", 0);
            } else {
            }
        } catch (Exception e) {
        }

        return storeId;
    }


    /**
     * 判断是否管理端后端请求
     *
     * @return Boolean
     */
    public static Boolean isManage() {
        Boolean flag = false;

        try {
            HttpServletRequest request = HttpServletUtils.getRequest();
            String requestURI = request.getRequestURI();

            //后台根据 用户
            if (requestURI.startsWith("/manage")) {
                flag = true;
            } else if (requestURI.startsWith("/front")) {
                flag = false;
            } else {
            }
        } catch (Exception e) {
        }

        return flag;
    }
}
