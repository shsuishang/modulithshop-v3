package com.suisung.shopsuite.pt.model.res;

import com.suisung.shopsuite.core.web.model.res.BaseListRes;
import com.suisung.shopsuite.pt.model.output.ProductAssistOutput;
import com.suisung.shopsuite.pt.model.output.ProductOutput;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class ProductListRes extends BaseListRes<ProductOutput> {
    @Schema(description = "分类辅助属性")
    List<ProductAssistOutput> assists = new ArrayList<>();
}
