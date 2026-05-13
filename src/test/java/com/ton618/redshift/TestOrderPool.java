package com.ton618.redshift.state;

public class TestOrderPool {
  public static void main(String[] args) {
    OrderPool op = new OrderPool();

    int orderIndex = op.placeOrder(Long.valueOf(args[0]), Long.valueOf(args[1]), args[2] == "S" ? true : false);
    System.out.println(Long.toBinaryString(op.getOrders()[orderIndex]));
  }
}
