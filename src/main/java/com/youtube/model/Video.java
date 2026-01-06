package com.youtube.model;

import java.sql.Timestamp;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Video {
	  private int videoId;
	    private int channelId;
	    private int categoryId;
	    private String videoPath;
	    private String thumbnailPath;
	    private String title;
	    private String description;
	    private Timestamp uploadTime;
	    private int viewsCount;
	    private int likesCount;
	    private int commentsCount;

	    
}
