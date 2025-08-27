package org.example.model;

public class Views {
    public interface UserSummary {}
    public interface UserDetails extends UserSummary {}
    public interface OrderSummary {}
    public interface OrderDetails extends OrderSummary {}
}