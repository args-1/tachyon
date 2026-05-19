package com.ton618.tachyon.state;

public class PriceRegistry {

  // private final float TICK_SIZE = 0.01F;

  private long l0 = 0L;
  private long[] l1 = new long[64];
  private long[] l2 = new long[64 * 64];
  private long[] l3 = new long[64 * 64 * 64];

  public void add(int price) {
    // Right shifting bits by 6 is equivalent to dividing it with 64(2^6)
    // As division is a expensive operation using bit shifts instead
    // Similarly to find out the bit position instead of a '%' bitwise and is used

    // The indices denote which long to operate on in the long[]
    int l3Index = price >>> 6;
    int l2Index = l3Index >>> 6;
    int l1Index = l2Index >>> 6;

    // The bit denotes which bit to flip to set the price
    int l3Bit = price & 63;
    int l2Bit = l3Index & 63;
    int l1Bit = l2Index & 63;
    int l0Bit = l1Index & 63;

    // Set the price
    // Nested branches are used here instead of setting individual bits
    // As setting bits at individual bits invalidates the entire cache line for each
    // level, causing cache thrashing. Also, in a real market scenario as the bids
    // tend to stick together at a certain price level, most of the time currState
    // will not be 0, hence the first if statement will be false, and the rest of
    // the nested branches will not be executed
    long currState = l3[l3Index];
    l3[l3Index] |= (1L << l3Bit);

    if (currState == 0L) {
      currState = l2[l2Index];
      l2[l2Index] |= (1L << l2Bit);

      if (currState == 0L) {
        currState = l1[l1Index];
        l1[l1Index] |= (1L << l1Bit);

        if (currState == 0L) {
          l0 |= (1L << l0Bit);
        }
      }
    }
  }

  public void remove(int price) {

    // The indices denote which long to operate on in the long[]
    int l3Index = price >>> 6;
    int l2Index = l3Index >>> 6;
    int l1Index = l2Index >>> 6;

    // The bit denotes which bit to flip to set the price
    int l3Bit = price & 63;
    int l2Bit = l3Index & 63;
    int l1Bit = l2Index & 63;
    int l0Bit = l1Index & 63;

    // Set the price bit to 0
    l3[l3Index] &= ~(1L << l3Bit);
    long state = l3[l3Index];

    if (state == 0L) {
      l2[l2Index] &= ~(1L << l2Bit);
      state = l2[l2Index];

      if (state == 0L) {
        l1[l1Index] &= ~(1L << l1Bit);
        state = l1[l1Index];

        if (state == 0L) {
          l0 &= ~(1L << l0Bit);
        }
      }
    }
  }

  public int getHighest() {
    if (l0 == 0L) {
      return -1;
    }

    int index = 63 - Long.numberOfLeadingZeros(l0);
    index = (index << 6) + (63 - Long.numberOfLeadingZeros(l1[index]));
    index = (index << 6) + (63 - Long.numberOfLeadingZeros(l2[index]));
    int price = (index << 6) + (63 - Long.numberOfLeadingZeros(l3[index]));

    return price;
  }

  public int getLowest() {
    if (l0 == 0L) {
      return -1;
    }

    int index = Long.numberOfTrailingZeros(l0);
    index = (index << 6) + Long.numberOfTrailingZeros(l1[index]);
    index = (index << 6) + Long.numberOfTrailingZeros(l2[index]);
    int price = (index << 6) + Long.numberOfTrailingZeros(l3[index]);

    return price;
  }
}
