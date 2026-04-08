package com.example.practice.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseDto<T> implements Serializable {
    private  static final long serialVersionUID  = 1L;
    private int status;
    private String message;
    private T data;


    public ResponseDto(int status, String message) {
        this.status = status;
        this.message = message;
    }
}
