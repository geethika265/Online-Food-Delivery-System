# Online Food Delivery System

Spring Boot + HTML/JavaScript mini-project aligned with the UML model for an online food delivery platform.

## Implemented Modules

- Customer registration and login
- Menu management
- Order placement, tracking, cancellation, and customer order history
- Payment processing with card, UPI, and cash on delivery
- Restaurant and delivery status updates
- Review submission after delivery
- Admin views for customers, orders, and customer reviews

## Architecture

- `controller`: REST endpoints
- `service`: business logic and design pattern implementations
- `repository`: persistence with Spring Data JPA
- `model`: JPA entities and enums
- `dto`: validated request/response payloads
- `service/payment`: payment Factory, Strategy-style payment methods, and Adapter integration

## Design Pattern Coverage

- Factory: `PaymentFactory`
- Adapter: `PaymentGatewayAdapter` with `MockPaymentGatewayAdapter`
- Behavior/Observer: `OrderStatusObserver` implementations
- Strategy-style variation: `PaymentMethod` implementations

## Steps To Run Backend

1. Install Java 17.
2. Install Maven.
3. Install MySQL and create or allow auto-create for database `food_db`.
4. Update MySQL username/password in `src/main/resources/application.properties`.
5. Run:

```bash
mvn clean install
mvn spring-boot:run
```

## Steps To Open Frontend

1. Make sure backend is running on `http://localhost:8080`.
2. Open `index.html` in your browser.
3. Use the forms to:
   - register a customer account
   - log in as customer, restaurant, delivery agent, or admin
   - load or add menu items
   - place and pay for orders
   - update restaurant and delivery states
   - cancel orders, view history, and submit reviews

## Demo Notes

- A demo restaurant is inserted automatically with `id = 1`.
- A demo delivery agent is inserted automatically with `id = 1`.
- Demo menu items are inserted automatically.
- Demo accounts are created automatically:
  - `admin / admin123`
  - `restaurant1 / restaurant123`
  - `agent1 / agent123`
