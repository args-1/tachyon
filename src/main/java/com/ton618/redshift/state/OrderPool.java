package com.ton618.redshift.state;

public class OrderPool {

  private final int RESTING_ORDERS = 1_000_000;
  private final int QUANTITY_BIT_RANGE = 31;

  // Bit Masks for viewing data
  private final long PRESENCE_BIT_MASK = 0x8000000000000000L;
  private final long SELL_SIDE_BIT_MASK = 0x4000000000000000L;

  // Bit Masks for sanity check price and quantity
  private final long SANITY_AND_PRICE_BIT_MASK = 0x7FFFFFFFL;

  // Used to zero-out the top 32 bits of an order when the last order is cancelled
  // or gets matched. This ensures the presence bit is set to 0 after
  // cancellation/matching
  private final long LAST_ORDER_CANCEL_OR_PROCESS_MASK = 0xFFFFFFFFL;

  // An array implementation of an instrusive linked list for storing order data
  private long[] orderData = new long[RESTING_ORDERS];

  // Constants
  private final int INVALID_INDEX = -1;

  // Tracks the next free index in the intrusive linked list
  int next = 0;

  // Each index of the orderData stores the index for the next free location in
  // the list
  {
    for (int i = 0; i < RESTING_ORDERS; ++i) {
      orderData[i] = i + 1;
    }
    // this implementation might crash with precision bit
    orderData[RESTING_ORDERS - 1] = -1;
  }

  public int placeOrder(long price, long quantity, boolean sell_side) {
    // If orderData is full, reject incoming order
    if (next == INVALID_INDEX) {
      return INVALID_INDEX;
    }

    // Update pointers to maintain a valid chain in orderData
    int currIndex = next;
    next = (int) orderData[currIndex];

    // Clear out entire order data before setting new value
    // Prevents data corruption while reusing previously allocated
    // memory for an already matched/cancelled order
    orderData[currIndex] = 0L;

    // Turn presense bit on
    orderData[currIndex] |= PRESENCE_BIT_MASK;

    // Only set the `SIDE` bit for sell side, as it is represented using 1 in the
    // system. Buy side is represented using 0, hence no modification is required
    if (sell_side)
      orderData[currIndex] |= SELL_SIDE_BIT_MASK;

    setPrice(currIndex, price);

    setQuantity(currIndex, quantity);

    return currIndex;
  }

  public void cancelOrder(int index) {
    // Swap pointers to maintain a valid chain in orderData
    // The presence bit gets set as 0 automatically
    orderData[index] = next & LAST_ORDER_CANCEL_OR_PROCESS_MASK;
    next = index;
  }

  // --------------- Helpers --------------------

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

  // DEBUG
  public long[] getOrders() {
    return orderData;
  }
}
