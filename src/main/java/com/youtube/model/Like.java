package com.youtube.model;

import java.sql.Timestamp;

import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class Like {
	private int likedId;
	private int userId;
	private int videoId;
	private Timestamp createdAt;

}
