//package com.citi.RefFirmDemo.service;
//
//import org.bson.Document;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.data.mongodb.core.MongoTemplate;
//import org.springframework.data.mongodb.core.aggregation.Aggregation;
//import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
//import org.springframework.data.mongodb.core.query.Criteria;
//import org.springframework.stereotype.Service;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Set;
//import java.util.stream.Collectors;
//
//@Service
//public class FirmAggregationService_old {
//
//    @Autowired
//    private MongoTemplate mongoTemplate;
//
//    public List<String> getUniqueFormats(String firmCode) {
//
//        // Pipeline for the UNION collection (dispatcherMapping)
//        // Note: Mapping 'clientName' to the input 'firmCode'
//        String unionPipeline = "[ " +
//                "{ $match: { 'clientName': '" + firmCode + "' } }," +
//                "{ $unwind: '$formatDetails' }," +
//                "{ $project: { 'val': '$formatDetails.fileFormat' } }" +
//                "]";
//
//
//
//        Aggregation aggregation = Aggregation.newAggregation(
//            // 1. Match the specific firm in RefFirm
//            Aggregation.match(Criteria.where("firmCode").is(firmCode)),
//
//            // 2. Extract nested fileType (RefFirm has: inboundConfigs -> configurations -> fileType)
//            Aggregation.project()
//                .and("inboundConfigs.configurations.fileType").as("val"),
//
//            // 3. Union with the dispatcherMapping collection
//            AggregationOperation.unionWith("dispatcherMapping", unionPipeline),
//
//            // 4. Flatten the results (handles nested arrays from RefFirm and strings from Union)
//            Aggregation.unwind("val", true),
//            Aggregation.unwind("val", true),
//
//            // 5. Clean up: Remove nulls and empty strings
//            Aggregation.match(Criteria.where("val").exists(true).ne(null).ne("")),
//
//            // 6. Deduplicate using $group and $addToSet
//            Aggregation.group().addToSet("val").as("finalSet")
//        );
//
//        List<Document> result = mongoTemplate.aggregate(aggregation, "RefFirm", Document.class).getMappedResults();
//
//        if (result.isEmpty()) return new ArrayList<>();
//
//        // Extract the Set from the result document
//        return (List<String>) result.get(0).get("finalSet");
//    }
//}