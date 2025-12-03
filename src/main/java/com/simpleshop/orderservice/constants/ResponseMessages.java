package com.simpleshop.orderservice.constants;

public class ResponseMessages {

    public static final String FORBIDDEN_ONLY_ADMIN = "You are not authorized to access this resource.";

    public static final String ALL_ORDERS_FETCHED = "All orders fetched successfully.";
    public static final String ORDERS_FETCHED = "Orders fetched successfully.";
    public static final String ORDER_FETCHED = "Order fetched successfully.";

    public static final String ORDER_CREATED = "Order created successfully.";
    public static final String ORDER_UPDATED = "Order updated successfully.";
    public static final String ORDER_DELETED = "Order deleted successfully.";

    public static final String ORDER_NOT_ALLOWED_OR_NOT_FOUND = "You do not have permission to view this order or the order does not exist.";
    public static final String ORDER_UPDATE_FORBIDDEN_OR_NOT_FOUND = "You cannot update this order or the order was not found.";
    public static final String ORDER_DELETE_FORBIDDEN_OR_NOT_FOUND = "You cannot delete this order or the order was not found.";

    private ResponseMessages() {
    }
}
