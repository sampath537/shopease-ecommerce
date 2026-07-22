# ShopEase — E-Commerce Web Application

A full-stack e-commerce web app built with **Java (Spring Boot)**, **HTML/CSS/JavaScript**, and **MySQL**.

Matches this resume bullet set:
- Built a responsive e-commerce web application using HTML, CSS, JavaScript, Java, and SQL
- Implemented user authentication, product management, and database integration
- Applied CRUD operations and relational database concepts

## What it does

- **Storefront** — browse products, search, filter by category, add to cart, checkout
- **Authentication** — register/login with BCrypt-hashed passwords, token-based sessions
- **Product management (admin)** — full CRUD (create/edit/delete products) from an admin panel
- **Orders** — checkout creates real `orders` + `order_items` rows linked to the user and products, decrements stock
- **Relational database** — MySQL, 4 tables with foreign keys (`users`, `products`, `orders`, `order_items`)

## Project structure

```
ecommerce-project/
├── backend/                  Spring Boot REST API (Java)
│   ├── pom.xml
│   └── src/main/java/com/ecommerce/
│       ├── model/            JPA entities (User, Product, Order, OrderItem)
│       ├── repository/       Spring Data JPA repositories (CRUD/SQL layer)
│       ├── controller/       REST endpoints (Auth, Product, Order)
│       ├── service/          SessionService (token-based auth)
│       └── dto/               Request/response objects
├── database/
│   └── schema.sql            Table definitions + sample data (readable SQL reference)
└── frontend/                  Plain HTML/CSS/JS
    ├── index.html             Product catalog
    ├── login.html / register.html
    ├── cart.html               Cart + checkout
    ├── orders.html             Order history
    ├── admin.html               Product management (CRUD UI)
    ├── css/style.css
    └── js/api.js, cart.js
```

## How to run it locally

This project uses **H2**, a file-based database that needs **no install, no server, no password** — it just creates a database file on disk the first time you run the app. (Originally built for MySQL — see the note at the bottom if you'd rather use that instead.)

### 1. Run the backend
You need Java 17+ (Maven is bundled with most IDEs, or install it separately).

In VS Code / IntelliJ: open the `backend` folder, open `EcommerceApplication.java`, click **Run**.

Or from a terminal:
```bash
cd backend
mvn spring-boot:run
```
This starts the API at `http://localhost:8080`. On first run it automatically creates a file called `ecommerce_db.mv.db` right in the `backend` folder, with all the tables — nothing else to configure.

You can browse the database visually anytime the app is running: visit `http://localhost:8080/h2-console` in your browser. On the login screen, set the **JDBC URL** to `jdbc:h2:file:./ecommerce_db`, username `sa`, leave password blank, then click Connect.

### 2. Create an admin account
There's no pre-seeded admin user in H2. Register a normal account through the site first, then promote it to admin:
1. Go to `http://localhost:8080/h2-console` (see above) and connect
2. Run this SQL:
   ```sql
   UPDATE USERS SET ROLE='ADMIN' WHERE EMAIL='youremail@example.com';
   ```
3. Log out and back in on the site — you'll now see an **Admin** link.

### Switching to MySQL instead
If you'd prefer real MySQL (e.g. because a course/employer specifically wants to see it), `database/schema.sql` still has the full MySQL-flavored schema and sample data as reference. To switch: add the `mysql-connector-j` dependency back to `pom.xml`, and swap `application.properties` to the MySQL connection string (see comments in that file for the shape it takes).

### 4. Run the frontend
No build step needed — it's plain HTML/CSS/JS. Just open `frontend/index.html` in a browser, or serve it with a simple local server (recommended, avoids some browser file:// quirks):
```bash
cd frontend
python3 -m http.server 5500
```
Then visit `http://localhost:5500`.

## How each resume bullet maps to the code

| Resume bullet | Where it lives |
|---|---|
| Responsive e-commerce web app (HTML/CSS/JS/Java/SQL) | `frontend/*.html`, `frontend/css/style.css`, `backend/` (Spring Boot), `database/schema.sql` |
| User authentication | `AuthController.java` (register/login), `SessionService.java` (tokens), BCrypt hashing via `PasswordEncoder` |
| Product management | `ProductController.java` — full CRUD, `admin.html` — CRUD UI |
| CRUD operations | Every controller: `GET/POST/PUT/DELETE` mapped to repository calls |
| Relational database concepts | `database/schema.sql` — foreign keys between `orders → users`, `order_items → orders/products`; `Order.java`/`OrderItem.java` — `@ManyToOne`/`@OneToMany` JPA relationships |

## Talking points for interviews

- **Why token-based auth instead of a session cookie or JWT?** Kept it simple and easy to explain: on login/register, the server generates a UUID token and remembers which user it maps to in memory. The frontend stores it and sends it as an `Authorization` header. This is explicitly *not* production-grade (no expiry, resets on server restart) — a natural place to say "next I'd swap this for JWTs or Spring Security."
- **Why Spring Data JPA instead of raw JDBC/SQL?** JPA still generates real SQL and enforces the relational schema (see `schema.sql` for the equivalent raw SQL) — it's the industry-standard way to do CRUD against MySQL from Java, and it's what most Java job postings expect.
- **Where's the relational design?** `orders.user_id` and `order_items.order_id` / `order_items.product_id` are foreign keys — an order belongs to one user, and can contain many products through the `order_items` join table (classic many-to-many resolved with a join table that also carries `quantity` and `price_at_purchase`).
- **What would you add next?** Pagination, JWT auth, image uploads, order status updates, product reviews, payment integration (Stripe sandbox).
