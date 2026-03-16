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

        // Build the UNION pipeline properly (as AggregationOperation list)
        List<AggregationOperation> unionPipeline = List.of(
                Aggregation.match(Criteria.where("clientName").is(firmCode)),
                Aggregation.unwind("formatDetails"),
                Aggregation.project().and("formatDetails.fileFormat").as("val")
        );

        // Correct Spring Data 4.x unionWith usage
        UnionWithOperation unionWith = UnionWithOperation
                .unionWith("DispatcherMapping")
                .pipeline(unionPipeline);

        Aggregation aggregation = Aggregation.newAggregation(
                // 1. Match firm
                Aggregation.match(Criteria.where("firmCode").is(firmCode)),

                // 2. Extract nested fileType
                Aggregation.project().and("inboundConfigs.configurations.fileType").as("val"),

                // 3. UNION with dispatcherMapping
                unionWith,

                // 4. Flatten arrays
                Aggregation.unwind("val", true),
                Aggregation.unwind("val", true),

                // 5. Remove nulls
                Aggregation.match(Criteria.where("val").exists(true).ne("").ne(null)),

                // 6. Deduplicate
                Aggregation.group().addToSet("val").as("finalSet")
        );

        List<Document> result = mongoTemplate.aggregate(aggregation, "RefFirm", Document.class)
                .getMappedResults();

        if (result.isEmpty()) return new ArrayList<>();

        return (List<String>) result.get(0).get("finalSet");
    }
}