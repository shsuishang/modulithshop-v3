package com.suisung.shopsuite;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.suisung.shopsuite.common.api.StateCode;
import com.suisung.shopsuite.common.exception.BusinessException;
import com.suisung.shopsuite.shop.model.entity.UserVoucher;
import com.suisung.shopsuite.shop.repository.UserVoucherRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Date;

import static com.suisung.shopsuite.common.utils.I18nUtil.__;


@SpringBootTest
class ShopsuiteApplicationTests {
    @Autowired
    private UserVoucherRepository userVoucherRepository;

    @Test
    void contextLoads() {
        Date now = new Date();

        UserVoucher userVoucher = new UserVoucher();
        //userVoucher.setUserVoucherId(3);
        userVoucher.setVoucherStateId(StateCode.VOUCHER_STATE_USED);
        userVoucher.setOrderId("tttt");
        userVoucher.setUserVoucherActivetime(now);

        boolean voucherStateId = userVoucherRepository.edit(userVoucher, new QueryWrapper<UserVoucher>().eq("user_voucher_id", 3).eq("voucher_state_id", StateCode.VOUCHER_STATE_UNUSED));
        if (!voucherStateId) {
            throw new BusinessException(__("订单优惠券信息失败"));
        }
    }

}
