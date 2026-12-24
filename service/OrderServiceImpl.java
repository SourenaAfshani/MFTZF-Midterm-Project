package service;

import model.Customer;
import model.Order;
import model.OrderItem;
import model.Product;

import java.util.List;

public interface OrderServiceImpl {
    Order NewOrder(int OrderId,int CustomerId, OrderItem[] items);
    boolean QuantityCheck(Product pr,OrderItem Or);
    double OrderTotal(Order or);
    void SaveOrder(Order or);
    Order OrderSearch(int OrderId);
    List<Order> ShowCustomerOrder(int CustomerId);
    void CancelOrder(int OrderId);
    void CompleteOrder(int OrderId);
    Order[] ShowAllOrders();
    double CalculateTotalSale();
    public void SaveOrderItems(OrderItem[] items);
    public void RestoreStock(int OrderId);


}