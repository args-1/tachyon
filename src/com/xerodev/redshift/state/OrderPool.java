package com.xerodev.redshift.state;

public class OrderPool {

  // bit indices for representing an order
  private final int RESTING_TRADES = 1_000_000;
  private final long PRESENCE_BIT_MASK = 0b1000000000000000000000000000000000000000000000000000000000000000L;
  private final long BUY_SIDE_BIT_MASK = 0b0000000000000000000000000000000000000000000000000000000000000000L;
  private final long SELL_SIDE_BIT_MASK = 0b0100000000000000000000000000000000000000000000000000000000000000L;
  private final long PRICE_MASK = 0b000000000000000000000000000000011111111111111111111111111111111L;
  private final int QUANTITY_BIT_RANGE = 31;

  private final long[] orderData = new long[RESTING_TRADES];
  private int next = 0;

  public long placeOrder(long price, long quantity, boolean side) {

    orderData[next] |= PRESENCE_BIT_MASK;

    System.out.println(Long.toBinaryString(orderData[next]));
    if (side == false) { // buy side
      orderData[next] |= BUY_SIDE_BIT_MASK;
    } else { // sell side
      orderData[next] |= SELL_SIDE_BIT_MASK;
    }

    System.out.println(Long.toBinaryString(orderData[next]));
    setPrice(next, price);
    setQuantity(next, quantity);

    System.out.println(Long.toBinaryString(orderData[next]));
    return next;
  }

  public long getPrice(int index) {
    return orderData[index] & PRICE_MASK;
  }

  private void setPrice(int index, long price) {
    orderData[index] |= price;
  }

  public long getQuantity(int index) {
    return orderData[index] >> QUANTITY_BIT_RANGE;
  }

  private void setQuantity(int index, long quantity) {
    orderData[index] |= (quantity << QUANTITY_BIT_RANGE);
  }
}
