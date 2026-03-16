package com.citi.RefFirmDemo.controller;

import com.citi.RefFirmDemo.service.FirmAggregationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class FirmGraphQLController {

    @Autowired
    private FirmAggregationService aggregationService;

    @QueryMapping
    public List<String> getCombinedFirmFormats(@Argument String firmCode) {
        return aggregationService.getUniqueFormats(firmCode);
    }
}