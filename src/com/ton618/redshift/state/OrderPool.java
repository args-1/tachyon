package com.ton618.redshift.state;

public class OrderPool {

  private final int RESTING_ORDERS = 1_000_000;
  private final int QUANTITY_BIT_RANGE = 31;

  // Bit Masks for viewing data
  private final long PRESENCE_BIT_MASK = 0x8000000000000000L;
  private final long BUY_SIDE_BIT_MASK = 0x0;
  private final long SELL_SIDE_BIT_MASK = 0x4000000000000000L;

  // Bit Masks for sanity check price and quantity
  private final long SANITY_AND_PRICE_BIT_MASK = 0x7FFFFFFFL;

  // Array for storing order data
  private long[] orderData = new long[RESTING_ORDERS];
  int next = 0;

  public long placeOrder(long price, long quantity, boolean side) {
    // Clear out entire order data before setting new value
    // Prevents data corruption while reusing previously allocated
    // memory for an already matched/cancelled order
    orderData[next] = 0L;

    // Turn presense bit on
    orderData[next] |= PRESENCE_BIT_MASK;

    // false represents but side and true represents sell side
    if (side == false) {
      orderData[next] |= BUY_SIDE_BIT_MASK;
    } else {
      orderData[next] |= SELL_SIDE_BIT_MASK;
    }

    setPrice(next, price);

    setQuantity(next, quantity);

    next++;

    return next - 1;
  }

  public long getPrice(int index) {
    return orderData[index] & SANITY_AND_PRICE_BIT_MASK;
  }

  private void setPrice(int index, long price) {
    price &= SANITY_AND_PRICE_BIT_MASK;
    orderData[index] |= price;
  }

  public long getQuantity(int index) {
    return (orderData[index] >>> QUANTITY_BIT_RANGE) & SANITY_AND_PRICE_BIT_MASK;
  }

  private void setQuantity(int index, long quantity) {
    quantity &= SANITY_AND_PRICE_BIT_MASK;
    orderData[index] |= (quantity << QUANTITY_BIT_RANGE);
  }
}
