package com.suisung.shopsuite.pt.model.output;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.suisung.shopsuite.pt.model.entity.ProductBase;
import com.suisung.shopsuite.pt.model.entity.ProductInfo;
import lombok.Data;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class ProductBaseAndInfoOutput {

    private ProductBase productBase;

    private ProductInfo productInfo;

}
