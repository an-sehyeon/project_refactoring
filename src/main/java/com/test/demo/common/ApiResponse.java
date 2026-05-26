package com.test.demo.common;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ApiResponse<T> {
	
    private int status;
    private String message;
    private T data;

    public ApiResponse(ResponseCode code, T data) {
        this.status = code.getStatus();
        this.message = code.getMessage();
        this.data = data;
    }

}
