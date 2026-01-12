package com.wsm.exception;

public class InsufficientStockException extends BusinessException {

    public InsufficientStockException(String productName, String warehouseName) {
        super(String.format("Insufficient stock for product '%s' in warehouse '%s'", productName, warehouseName));
    }

    public InsufficientStockException(String message) {
        super(message);
    }
}
