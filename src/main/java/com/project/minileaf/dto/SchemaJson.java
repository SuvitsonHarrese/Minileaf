package com.project.minileaf.dto;


import java.util.List;


import lombok.Data;


@Data
public class SchemaJson {
  
   private String version;


   List<FeildDefination> fields;
}
