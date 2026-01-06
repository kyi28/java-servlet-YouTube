package com.youtube.model;

import java.sql.Timestamp;

import lombok.Getter;
import lombok.Setter;
@Getter
@Setter

public class User {
	  private int userId;
	    private String name;
	    private String email;
	    private String password;
	    private String phone;
	    private byte[] profilePicture;  
	    private Timestamp createdAt;
}
