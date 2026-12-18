# ShopEase Order Management System

A menu-driven Java console application that replaces the paper order notebook of the ShopEase store. Staff can create orders, add products, calculate totals, take simulated payments, move orders through shipping and delivery, and cancel them.

The project is a practice exercise in object-oriented programming: encapsulation, inheritance, abstraction, interfaces, enums and runtime polymorphism.

## Requirements

- Java 17 or newer (developed and tested with Java 17)
- No external libraries, only the standard JDK

## How to compile and run

Run these commands from the project root (the folder that contains `app`, `orders`, `payments` and `products`).

**Linux / macOS**

```bash
javac -d out products/*.java payments/*.java orders/*.java app/*.java
java -cp out app.Main
```

**Windows (Command Prompt)**

```bat
javac -d out products\*.java payments\*.java orders\*.java app\*.java
java -cp out app.Main
```

## Project structure

```
.
├── app/
│   ├── Main.java            Console menu (input and output only)
│   └── Store.java           Product catalog and all orders in memory
├── orders/
│   ├── Order.java           Items, total, payment, status rules, cancellation
│   ├── OrderItem.java       One order line (a Product and a quantity)
│   └── OrderStatus.java     Enum: PENDING, PAID, SHIPPED, DELIVERED, CANCELLED
├── payments/
│   ├── PaymentMethod.java   Interface: getName, calculateFee, pay
│   ├── CashOnDelivery.java  Fee 25.00, declined above 5000.00
│   ├── CardPayment.java     Fee 2%, declined above the available limit
│   └── WalletPayment.java   No fee, declined if the balance is too low
├── products/
│   ├── Product.java         Abstract parent class
│   ├── RegularProduct.java  base price x quantity
│   ├── BulkProduct.java     discount when the quantity reaches a threshold
│   └── FragileProduct.java  (base price + packaging fee) x quantity
├── README.md
└── sample-run.txt
```

## Menu

| Option | Action |
|---|---|
| 1 | View products |
| 2 | Create new order |
| 3 | Add product to order |
| 4 | Remove product from order |
| 5 | View order details |
| 6 | Pay for order (Cash on Delivery, Card or Wallet) |
| 7 | Ship order |
| 8 | Mark order as delivered |
| 9 | Cancel order |
| 10 | View all orders |
| 0 | Exit |

## Business rules

**Pricing**

| Product kind | Price for a quantity |
|---|---|
| Regular | base price x quantity |
| Bulk | base price x quantity, minus a percentage if the quantity reaches the threshold |
| Fragile | (base price + packaging fee) x quantity |

**Payment**

| Method | Fee | Declined when |
|---|---|---|
| Cash on Delivery | 25.00 | amount to pay is more than 5000.00 |
| Card | 2% of the order total | amount to pay is more than the available limit |
| Wallet | 0.00 | balance is less than the amount to pay |

The amount to pay is the order total plus the fee. A declined payment leaves the order PENDING and changes nothing.

**Order status flow**

```
PENDING --> PAID --> SHIPPED --> DELIVERED
   |          |
   +----------+--> CANCELLED
```

- Items can only be added or removed while the order is PENDING.
- An order can be cancelled only from PENDING (refund 0.00) or PAID (refund of the order total; the payment fee is not refunded).
- Any other status change is rejected with an error message.

## Design notes

- **Encapsulation:** every field is private, and `Order.getItems()` returns a read-only copy.
- **Inheritance and abstraction:** `Product` is abstract. Each subclass overrides `calculateItemTotal` and `getPricingNote`.
- **Interfaces:** `Order` accepts any `PaymentMethod`, so a new payment method needs no change in `Order`.
- **Runtime polymorphism:** `Order` and `OrderItem` never check object types. There is no `instanceof` or `getClass()` anywhere.
- **Enums:** the allowed status changes live in one place, `OrderStatus.canMoveTo(...)`.
- **Error handling:** model classes never print. They throw `IllegalArgumentException` (invalid value) or `IllegalStateException` (action not allowed in the current status), and `Main` prints `Error: <message>`.

## Sample run

See [`sample-run.txt`](sample-run.txt) for a full session that covers each payment method, a declined payment, a cancellation with a refund, and several error messages.

## Known issues / not implemented

- No known bugs.
- All data is kept in memory and is lost when the program closes (by design).
- Optional extras were not implemented: refunding money back to the card or wallet, filtering orders by status, showing the reason for a declined payment, and a separate test class.
