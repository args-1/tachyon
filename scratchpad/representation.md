# Representation

## 1. How do i represent an order?
Order consists of:
  - id
  - quantity
  - price

### Challenge
Building an object each time a new order is received will cause new heap memory allocation, which the Garbage Collector has to clean later on making it slower.

### Thoughts
Primitive types live in the stack, so instead of using reference types, primitives can be used to speed things up.

Now how do i store an order in a single primitive type?
- what is the maximum price of a single unit of instrument?
- what is the maximum quantity an individual can buy or sell?
- how many orders are processed per day? based on that max size of an id can be determined.

> Using a long type(64 bits) we allocate different sections of that for different fields. So, the entire order can be represented in a single datatype. A long[] can be used to store a list of orders placed. Although a long array might cause problems during insertion or deletion of records, as deletion from the middle will take O(n) time in worst case.

A long has 64 bits:

---
- Highest recorded stock price is Berkshire Hathaway ($809,350)
- Highest recorded quantity ever placed ...
---

- order throughput is 5,000,000/sec
assuming the market stays open for 6hrs, possible maximum: 6 * 3,600 * 5,000,000 = 108000000000 trades/day is possible. In binary this takes up ceil(log2(6 * 3,600 * 5,000,000)) = 37 bits
So, anyway I need to reserve the first 32 bits of a long to represent the id

This leaves me with 27 bits for price and quantity. The max recorded price ever is 809,350. Lets assume max price that can occur in this system is $10,000,000. So I'll need ceil(log2(10,000,000)) = 24 bits reserved for the price.

This leaves me with only 3 bits to store the quantity. So, I'll be able to store a highest of 2^3 - 1 = 8 quantity per order. 

Final Verdict: It seems like this will not work, either I'll need to think of another way of storing things, else bring the numbers down.
