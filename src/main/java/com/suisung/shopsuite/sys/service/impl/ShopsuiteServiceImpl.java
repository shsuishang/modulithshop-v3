package com.suisung.shopsuite.sys.service.impl;

import com.suisung.shopsuite.common.exception.BusinessException;
import com.suisung.shopsuite.common.pojo.dto.ErrorTypeEnum;
import com.suisung.shopsuite.common.pojo.dto.SmsDto;
import com.suisung.shopsuite.common.pojo.dto.UploadDto;
import com.suisung.shopsuite.common.utils.LogUtil;
import com.suisung.shopsuite.core.web.service.CloundService;
import com.suisung.shopsuite.sys.service.ConfigBaseService;
import com.suisung.shopsuite.sys.service.ThirdService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Primary
public class ShopsuiteServiceImpl implements ThirdService {

    @Autowired
    private ConfigBaseService configBaseService;

    @Autowired
    private CloundService cloundService;

    @Override
    public void send(SmsDto smsDto) {
        boolean flag = true;
        String configBaseUserId = configBaseService.getConfig("service_user_id", "");
        String configBaseAppKey = configBaseService.getConfig("service_app_key", "");

        com.suisung.shopsuite.core.web.model.SmsDto smsData = new com.suisung.shopsuite.core.web.model.SmsDto();
        smsData.setMobile(smsDto.getMobile());
        smsData.setServiceUserId(configBaseUserId);
        smsData.setServiceAppKey(configBaseAppKey);

        String msgContent = smsDto.getContent();

        for (Map.Entry<String, Object> entry : smsDto.getParamMap().entrySet()) {
            String variable = "[" + entry.getKey() + "]";
            Object value = entry.getValue();
            msgContent = msgContent.replace(variable, value.toString());
        }

        smsData.setContent(msgContent);


        String smsSign = configBaseService.getConfig("sms_sign");
        smsData.setMessageTplSender(smsSign);
        smsData.setTplId(smsDto.getTemplateCode());
        smsData.setTplParas(smsDto.getParamMap());

        try {
            cloundService.send(smsData);
        } catch (Exception e) {
            LogUtil.error(ErrorTypeEnum.ERR_NOT_DEFINITION.getValue(), e);
            throw new BusinessException(e.getMessage());
        }
    }

    @Override
    public String upload(UploadDto uploadDto) {
        return "";
    }
}
