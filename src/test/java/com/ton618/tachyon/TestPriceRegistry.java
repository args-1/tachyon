package com.ton618.tachyon.state;

import com.ton618.tachyon.service.OrderManager;
import static com.ton618.tachyon.utils.Constants.MAX_PRICE_AND_QUANTITY;

import java.util.Random;

public class TestPriceRegistry {
  static Random random = new Random();

  static class Order {
    int price;
    int quantity;
    char buy_sell_flag;

    public Order(int price, int quantity, char buy_sell_flag) {
      this.price = price;
      this.quantity = quantity;
      this.buy_sell_flag = buy_sell_flag;
    }

    public String toString() {
      return "Price: " + price + "\nQuantity: " + quantity + "\nBuy sell flag: " + buy_sell_flag;
    }
  }

  public static void main(String[] args) {
    OrderManager om = new OrderManager();
    PriceRegistry pr = new PriceRegistry();


    for (int i=0; i<5; ++i) {
      var order = new Order(random.nextInt(MAX_PRICE_AND_QUANTITY), random.nextInt(MAX_PRICE_AND_QUANTITY), 'B');

      System.out.println("=== PROCESSING ORDER ===");
      System.out.println("Order Details\n" + order);

      int res = om.acceptOrder(order.buy_sell_flag, order.quantity, order.price) ;
      pr.add(order.price);

      System.out.println("=== ORDER ACCEPTED ===");
      System.out.println("Order Index: " + res);
      System.out.println("Highest Price: " + pr.getHighest());
      System.out.println("Lowest Price: " + pr.getLowest());

      System.out.println("\n--------------------------------------\n");
    }
  }
}
