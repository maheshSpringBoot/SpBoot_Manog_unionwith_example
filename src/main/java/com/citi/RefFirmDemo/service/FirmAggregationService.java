package com.citi.RefFirmDemo.service;

import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FirmAggregationService {

    @Autowired
    private MongoTemplate mongoTemplate;

    public List<String> getUniqueFormats(String firmCode) {

        // 1. Build the UNION pipeline for DispatcherMapping
        // Goal: "formatName (fileFormat)"
        List<AggregationOperation> unionPipeline = List.of(
                Aggregation.match(Criteria.where("clientName").is(firmCode)),
                Aggregation.unwind("formatDetails"),
                Aggregation.project()
                        .and(StringOperators.Concat.valueOf("formatDetails.formatName")
                                .concat(" (")
                                .concatValueOf("formatDetails.fileFormat")
                                .concat(")"))
                        .as("val")
        );

        // 2. Setup the UnionWith targeting the DispatcherMapping collection
        UnionWithOperation unionWith = UnionWithOperation
                .unionWith("DispatcherMapping")
                .pipeline(unionPipeline);



        // 3. Main Aggregation starting from RefFirm
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("firmCode").is(firmCode)),

                // Extract RefFirm fileTypes (no change here)
                Aggregation.project().and("inboundConfigs.configurations.fileType").as("val"),

                unionWith,

                // Unwind both nested arrays from RefFirm and combined strings from Union
                Aggregation.unwind("val", true),
                Aggregation.unwind("val", true),

                // Clean up: filter out any nulls or empty strings resulting from the unwind
                Aggregation.match(Criteria.where("val").exists(true).ne("").ne(null)),

                // Group to return a unique Set of Strings
                Aggregation.group().addToSet("val").as("finalSet"),

                Aggregation.project("finalSet").andExclude("_id")
        );

        // 4. Execution
        List<Document> result = mongoTemplate.aggregate(aggregation, "RefFirm", Document.class)
                .getMappedResults();

        if (result.isEmpty() || result.get(0).get("finalSet") == null) {
            return new ArrayList<>();
        }

        return (List<String>) result.get(0).get("finalSet");
    }
}