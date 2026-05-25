package com.ton618.tachyon.state;

import static com.ton618.tachyon.utils.Constants.*;

public class OrderPool {

  // Constants
  private final int INVALID_INDEX = -1;
  private final int RESTING_ORDERS = 1_000_000;
  private final int QUANTITY_BIT_RANGE = 31;

  // Bit Masks for manipulating data
  private static final class BitMask {
    // Mask for MSB
    static final long PRESENCE_BIT_MASK = 0x8000000000000000L;

    // Mask for the bit after MSB
    static final long SELL_SIDE_BIT_MASK = 0x4000000000000000L;

    // Bit Masks for sanity check price and quantity
    static final long SANITY_AND_PRICE_BIT_MASK = 0x7FFFFFFFL;

    // Used to zero-out the top 32 bits of an order when the last order is canceled
    // or gets matched. This ensures the presence bit is set to 0 after
    // cancellation/matching
    static final long LAST_ORDER_CANCEL_OR_PROCESS_MASK = 0xFFFFFFFFL;
  }

  // An array implementation of an intrusive linked list for storing order data
  private final long[] orderData = new long[RESTING_ORDERS];

  // An array implementation of an intrusive linked list for storing order indices
  // sorted by time for a specific price level
  public final long[] orderChain = new long[RESTING_ORDERS];

  // Tracks the next free index in the intrusive linked list
  int next = 0;

  // Each index of the orderData stores the index for the next free location in
  // the list
  {
    for (int i = 0; i < RESTING_ORDERS; ++i) {
      orderData[i] = i + 1;
    }
    // ! this implementation might crash with precision bit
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
    // memory for an already matched/canceled order
    orderData[currIndex] = 0L;

    // Turn presence bit on
    orderData[currIndex] |= BitMask.PRESENCE_BIT_MASK;

    // Only set the `SIDE` bit for 'sell side', as it is represented using 1 in the
    // system. Buy side is represented using 0, hence no modification is required
    if (sell_side)
      orderData[currIndex] |= BitMask.SELL_SIDE_BIT_MASK;

    setPrice(currIndex, price);

    setQuantity(currIndex, quantity);

    return currIndex;
  }

  public void cancelOrder(int index) {
    // Swap pointers to maintain a valid chain in orderData
    // The presence bit gets set as 0 automatically
    orderData[index] = next & BitMask.LAST_ORDER_CANCEL_OR_PROCESS_MASK;
    next = index;
  }

  // --------------- Helpers --------------------

  public long getPrice(int index) {
    return orderData[index] & BitMask.SANITY_AND_PRICE_BIT_MASK;
  }

  private void setPrice(int index, long price) {
    price &= BitMask.SANITY_AND_PRICE_BIT_MASK;
    orderData[index] |= price;
  }

  public long getQuantity(int index) {
    return (orderData[index] >>> QUANTITY_BIT_RANGE) & BitMask.SANITY_AND_PRICE_BIT_MASK;
  }

  private void setQuantity(int index, long quantity) {
    quantity &= BitMask.SANITY_AND_PRICE_BIT_MASK;
    orderData[index] |= (quantity << QUANTITY_BIT_RANGE);
  }

  public void unLinkOrdersAtPriceLevel(int index) {
    int prev = getPrev(index);
    int next = getNext(index);

    if (prev != -1 && next != -1) {
      updateNext(prev, next);
      updatePrev(next, prev);
    }

    if (prev == -1 && next != -1) {
      updatePrev(next, prev);
    }

    if (prev != -1 && next == -1) {
      updateNext(prev, next);
    }

    orderChain[index] = 0;
  }

  public void updatePrev(int index, int prev) {
    orderChain[index] = (orderChain[index] & BOTTOM_32_BIT_MASK) | ((long) prev << 32);
  }

  public void updateNext(int index, int next) {
    orderChain[index] = (orderChain[index] & TOP_32_BIT_MASK) | (next &  BOTTOM_32_BIT_MASK);
  }

  public int getPrev(int index) {
    return (int) ((orderChain[index] & TOP_32_BIT_MASK) >>> 32);
  }

  public int getNext(int index) {
    return (int) (orderChain[index] & BOTTOM_32_BIT_MASK);
  }

  // DEBUG
  public long[] getOrders() {
    return orderData;
  }
}
