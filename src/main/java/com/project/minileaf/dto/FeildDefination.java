package com.project.minileaf.dto;


import lombok.Data;


public class FeildDefination {
  
   private String id;
   private String label;
   private String description;
   private boolean required;
   private FieldType type;
   private Integer maxLength;
   private Integer minLength;
   private Integer maxItems;
}
