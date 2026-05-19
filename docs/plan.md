## Phase 1: The Memory Subsystem (Order Pool & Free List)

* **Focus:** Laying the foundation for zero-allocation storage using primitive arrays to completely bypass the JVM Garbage Collector.
* **Milestones Achieved:**
* **Bit-Packing:** Successfully compressed an order's lifecycle state (Presence, Side, Price, and Quantity) into a single 64-bit `long`.
* **Defensive Masking:** Implemented 31-bit boundary constraints to prevent data corruption or field bleeding during high-volume entries.
* **Intrusive Free List:** Constructed an inline tracking stack that recycles empty memory slots in $O(1)$ time by leveraging inactive slots as pointers, eliminating sign-extension traps.



---

## Phase 2: The Price Indexing Layer (Hierarchical Bitmap)

* **Focus:** Solving the price sparsity problem to achieve instant discovery of the Best Bid and Best Ask without looping through empty prices.
* **Current Milestones:**
* **Bitwise Trie Design:** Transitioning from a flat search space to a tiered structure (Manager-Worker architecture) that condenses thousands of price levels into a tiny memory footprint.
* **Hardware Acceleration:** Utilizing intrinsic CPU operations (`Long.numberOfLeadingZeros` / `numberOfTrailingZeros`) to navigate the book in constant time.
* **Bubble-Up State:** Mapping precise bit-flipping mechanics to handle order insertions and empty-level cleanups efficiently.



---

## Phase 3: The Orchestration Layer (The Order Book)

* **Focus:** Bridging the gap between the lookup map (Bitmap) and the physical data pool (`OrderPool`) to maintain strict **Price-Time (FIFO) Priority**.
* **Key Problems to Tackle:**
* **Price Level Headers:** Allocating direct-mapped Head and Tail arrays to track the boundaries of every active price tier.
* **Intrusive Doubly Linked Lists:** Upgrading the `OrderPool` so that active orders can point to their neighbors (Prev/Next) at the same price level, allowing $O(1)$ mid-list cancellations.



---

## Phase 4: The Core Matching Engine (Execution Logic)

* **Focus:** Implementing the deterministic rules of the exchange.
* **Key Problems to Tackle:**
* **Order Crossing:** Writing the core match loop that compares an incoming aggressive order against resting liquidity.
* **Trade Generation:** Decrementing book quantities atomically and emitting transaction/fill events while maintaining zero-allocation hygiene in the execution path.



---

## Phase 5: High-Throughput Infrastructure & Gateway

* **Focus:** Embedding the isolated memory state into the broader low-latency network ecosystem.
* **Key Problems to Tackle:**
* **Thread Containment:** Utilizing a single-writer ring buffer pattern (Disruptor) to feed the engine sequentially without lock contention.
* **Zero-Copy Transport:** Interfacing with low-latency transport protocols (like Aeron UDP) to handle rapid market data dissemination and order ingress.



