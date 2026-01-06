package com.youtube.model;

import java.sql.Timestamp;

import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class Comment {
  private int commentId;
  private String message;
  private int userId;
  private int videoId;
  private Timestamp createdAt;
}
