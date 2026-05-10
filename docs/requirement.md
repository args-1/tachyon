# Project Specification: Redshift
## Ultra-Low Latency High-Throughput Matching Engine

### 1. Project Overview
Redshift is a limit order book (LOB) matching engine designed for extreme performance. The goal is to process millions of orders per second with sub-100 microsecond tail latency (P99.9) using the LMAX Disruptor pattern and mechanical sympathy principles in Java 21+.

---

### 2. Functional Requirements (The Core Logic)
* **FR-1: Order Types:** Support for 'Limit' (Price/Time priority) and 'Market' orders.
* **FR-2: Order Lifecycle:** Implementation of Order Entry, Cancellation, and Modification (Cancel/Replace).
* **FR-3: Matching Algorithm:** Standard FIFO (First-In, First-Out) price-time priority matching logic.
* **FR-4: Order Book Depth:** Real-time maintenance of L2 (Price Aggregated) and L3 (Full Order List) order book state.
* **FR-5: Deterministic Journaling:** Every inbound message must be sequenced and persisted to a write-ahead log (WAL) before processing to ensure 100% state recovery upon crash.
* **FR-6: Snapshotting:** Periodic state serialization to allow fast restarts without replaying the entire day's journal.

---

### 3. Non-Functional Requirements (The "FAANG" Bar)
* **NFR-1: Throughput:** Minimum sustained throughput of 5,000,000 orders/second on a single-core matching thread.
* **NFR-2: Latency Profile:** * Mean Latency: < 20μs
    * P99.9 Latency: < 100μs (measured via J-Hiccup to account for OS/GC jitters).
* **NFR-3: Zero-Allocation Hot Path:** No `new` object allocations during the matching cycle. Use Flyweight patterns and object pooling to maintain a zero-GC impact during trading hours.
* **NFR-4: Thread Pinning:** Use of Affinity libraries to pin the matching engine thread to a specific isolated CPU core to minimize context switching.
* **NFR-5: Lock-Free Concurrency:** Zero use of `synchronized` or `ReentrantLock` in the critical path. All inter-thread communication must happen via the LMAX Disruptor RingBuffer.
* **NFR-6: Cache Line Awareness:** Use of padding (e.g., `@Contended` or manual long padding) to prevent false sharing on shared sequence counters.

---

### 4. Technical Constraints & Stack
* **Runtime:** Java 21+ (utilizing Scoped Values and Structured Concurrency for peripheral tasks).
* **Concurrency:** LMAX Disruptor 4.0+.
* **Networking:** Zero-copy binary protocol (SBE - Simple Binary Encoding or raw ByteBuffers).
* **I/O:** NIO or Netty with Epoll/Transport layer optimization.
* **Persistence:** Chronicle Queue or a custom memory-mapped file (mmap) implementation for ultra-fast sequential writes.
* **Memory Management:** Heavy use of `sun.misc.Unsafe` or `Foreign Function & Memory API` (Project Panama) for off-heap state management.

---

### 5. Benchmarking & Validation
* **JMH Suite:** Micro-benchmarks for the matching logic to measure clock cycles per match.
* **Load Testing:** Simulation of "Flash Crash" scenarios (10x normal burst load) to observe latency degradation.
* **Deterministic Replay Test:** Verification that replaying a 10-million-order journal produces the exact same final state (Checksum-verified) as the live run.

---

### 6. Deliverables for the "2%" Rejection Filter
1.  **Latency Histograms:** Visualization of latency under various loads.
2.  **Flame Graphs:** Proof that 90% of CPU time is spent on matching, not GC or kernel-level context switching.
3.  **The "No-New-Object" Proof:** A heap dump showing zero object creation over a 5-minute stress test.
