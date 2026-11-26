package com.RARE.Code;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "mongo_test")
public class MongoTest {
    @Id
    private String id;

    private String message;

    public MongoTest(String message) {
        this.message = message;
    }
}
