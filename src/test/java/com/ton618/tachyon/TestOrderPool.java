package com.ton618.tachyon.state;

import com.ton618.tachyon.state.PriceRegistry;
import com.ton618.tachyon.state.OrderPool;

public class TestOrderPool {
  public static void main(String[] args) {
    // OrderPool op = new OrderPool();
    //
    // int orderIndex = op.placeOrder(Long.valueOf(args[0]), Long.valueOf(args[1]),
    // args[2] == "S" ? true : false);
    // System.out.println(Long.toBinaryString(op.getOrders()[orderIndex]));

    PriceRegistry registry = new PriceRegistry();
    System.out.println("Price 0 added");
    registry.add(0);
    System.out.println("Price 1 added");
    registry.add(1);
    System.out.println("Price 63 added");
    registry.add(63);
    System.out.println("Price 64 added");
    registry.add(64);
    System.out.println("Price 65 added");
    registry.add(65);
    System.out.println("Price 262144 added");
    registry.add(262144);
    System.out.println("Price 16777214 added");
    registry.add(16777214);
    System.out.println("Price 16777215 added");
    registry.add(16777215);

  }
}
