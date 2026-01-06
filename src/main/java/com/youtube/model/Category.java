package com.youtube.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Category {
	//Table: category
	//Columns:
	//cat_id int AI PK 
	//cat_name varchar(45)
	private int catId;
	private String catName;
	

}
