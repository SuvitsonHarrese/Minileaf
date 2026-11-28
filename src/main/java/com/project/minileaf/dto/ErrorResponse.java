package com.project.minileaf.dto;


import java.time.LocalDateTime;


import lombok.Builder;


@Builder
public class ErrorResponse{
   private LocalDateTime timestamp;
   private int status;
   private String error;
   private String message;
}
