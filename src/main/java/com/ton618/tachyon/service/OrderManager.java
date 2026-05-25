package com.ton618.tachyon.service;

import com.ton618.tachyon.state.*;

import static com.ton618.tachyon.utils.Constants.BOTTOM_32_BIT_MASK;
import static com.ton618.tachyon.utils.Constants.MAX_PRICE_AND_QUANTITY;

public class OrderManager {

  OrderPool orderPool = new OrderPool();
  PriceRegistry priceRegistry = new PriceRegistry();

  public int acceptOrder(char buy_sell_flag, int quantity, int price) {
    // Validate price range
    if (price <= 0 || price > MAX_PRICE_AND_QUANTITY) {
      return -2; // denotes invalid price to the outer system
    }

    // Accept Order
    int orderNo = orderPool.placeOrder(price, quantity, buy_sell_flag == 'S');
    if (orderNo == -1) {
      return orderNo;
    }

    int lastOrderIndexAtPriceLevel = priceRegistry.getTail(price);

    int prev=-1, next=-1;
    if (lastOrderIndexAtPriceLevel == -1) {
      priceRegistry.add(price);
      priceRegistry.addPriceHeader(price, orderNo, orderNo);
      orderPool.orderChain[orderNo] = ((long) prev << 32) | (next & BOTTOM_32_BIT_MASK);
    } else {
      orderPool.orderChain[orderNo] = ((long) lastOrderIndexAtPriceLevel << 32) | (next & BOTTOM_32_BIT_MASK);
      orderPool.updateNext(lastOrderIndexAtPriceLevel, orderNo);
      priceRegistry.setTail(price, orderNo);
    }

    return orderNo;
  }

  public int cancelOrder(int orderNo) {
    // Cancel Order
    int price = (int) orderPool.getPrice(orderNo);
    int prev = orderPool.getPrev(orderNo);
    int next = orderPool.getNext(orderNo);

    if (prev != -1 && next != -1) {
      orderPool.updateNext(prev, next);
      orderPool.updatePrev(next, prev);
    }

    if (prev == -1 && next != -1) {
      orderPool.updatePrev(next, prev);
      priceRegistry.setHead(price, next);
    }

    if (prev != -1 && next == -1) {
      orderPool.updateNext(prev, next);
      priceRegistry.setTail(price, prev);
    }

    if (prev == -1 && next == -1) {
      priceRegistry.remove(price);
      priceRegistry.setHead(price, -1);
      priceRegistry.setTail(price, -1);
    }

    orderPool.orderChain[orderNo] = 0;
    orderPool.cancelOrder(orderNo);

    return orderNo;
  }
}
