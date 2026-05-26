package com.example.session11_ex4;

public class OrderService {

    public double calculateDiscount(double totalAmount, boolean isVip) {
        double discount = 0;
        if (totalAmount > 100 && isVip) {
            discount = 0.2;
        }
        return totalAmount * discount;
    }

    public void processPayment(Order order, PaymentGateway paymentGateway, OrderRepository orderRepository) {
        try {
            paymentGateway.charge(order.getAmount());
            order.setStatus("SUCCESS");
        } catch (Exception e) {
            System.out.println("Payment failed: " + e.getMessage());
        }
        orderRepository.save(order);
    }

    public static class Order {
        private double amount;
        private String status;

        public Order(double amount) { this.amount = amount; }
        public double getAmount() { return amount; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public interface PaymentGateway {
        void charge(double amount) throws Exception;
    }

    public interface OrderRepository {
        void save(Order order);
    }
}