# Managing Orders

- OrderPool
  - orderData
    - presence bit (active/inactive i.e., matched, cancelled etc.)
    - side (buy/sell)
    - price
    - quantity
  - sequences
    - disruptor sequence (source of truth for time)

- PriceLevel
  - 
