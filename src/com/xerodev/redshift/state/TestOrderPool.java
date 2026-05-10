package com.xerodev.redshift.state;

public class TestOrderPool {
  public static void main(String[] args) {
    OrderPool op = new OrderPool();
    long order = op.placeOrder(10, 6, true);
    System.out.println(order);
  }
}
