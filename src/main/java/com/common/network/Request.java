package com.common.network;

import com.common.enums.Operation;

import java.io.Serializable;

public class Request implements Serializable {
    private static final long serialVersionUID = 1L;

    private Operation operation;
    private String data;

    public Request() {
    }

    public Request(Operation operation, String data) {
        this.operation = operation;
        this.data = data;
    }

    public Request(Operation operation) {
        this(operation, null);
    }

    public Operation getOperation() {
        return operation;
    }

    public String getData() {
        return data;
    }

    public void setOperation(Operation operation) {
        this.operation = operation;
    }

    public void setData(String data) {
        this.data = data;
    }
}