package com.youtube.model;

import java.sql.Timestamp;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Channel {
	  private int channelId;
	    private int userId;
	    private String channelName;
	    private byte[] logo; // for Blob
	    private String description;
	    private int totalViews;
	    private String status; // 'active' or 'inactive'
	    private int subscribersCount;
	    private Timestamp createdAt; // must
}
