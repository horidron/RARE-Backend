package com.RARE.Code.entity;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.UUID;

@Document(collation = "users")
public class Users {
    @Id
    private UUID id;

    private String fullName;
    private String mobileNumber;
    private String password;
    private String emailId;
}
