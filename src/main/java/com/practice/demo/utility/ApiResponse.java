package com.practice.demo.utility;


public class ApiResponse<T> {
    private String msg;

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    private boolean status;
    private T data;

    public ApiResponse() {
    }

    public ApiResponse(String msg, boolean status, T data) {
        this.msg = msg;
        this.status = status;
        this.data = data;
    }
}
