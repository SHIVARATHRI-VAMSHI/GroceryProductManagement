# Grocery Product Management System

An Eclipse Dynamic Web Project using **Java 21, Apache Tomcat 9, MySQL, JDBC, Servlets, JSP and JSTL**. Its folders, Java packages, interface/implementation pattern, login pages and sidebar layout follow the supplied `ApartmentMaintenance_Formatted.zip` reference.

The application manages product **name, category, price, quantity and expiry date**. Administrators add, view, update and delete products. Registered users browse/search products and view their profile. Prices use rupees and quantities represent whole units or packs.

## Installation in Eclipse

1. Extract the ZIP. If your workspace already has `GroceryProductManagement`, back it up or use a separate Eclipse workspace before importing this version.
2. Select **File → Import → General → Existing Projects into Workspace**. Select the extracted `GroceryProductManagement` folder and click **Finish**.
3. In MySQL Workbench, run the database setup below. Existing products are preserved when the existing table has the original grocery project's schema. These commands do not migrate incompatible tables.
4. Open `src/main/java/com/demo/util/DBConnection.java`. The defaults match the reference's local connection style: host `localhost:3306`, user `root`, password `root12`; the database is **grocery_db**. Set the password to your own local MySQL password if it differs. Never publish real database credentials. Optional process environment variables `GROCERY_DB_URL`, `GROCERY_DB_USER`, and `GROCERY_DB_PASSWORD` override these constants.
5. Select a **JDK 21** in **Window → Preferences → Java → Installed JREs**. Right-click project → **Properties → Targeted Runtimes** → select **Apache Tomcat v9.0**. This is a `javax.servlet` project; use Tomcat 9 rather than Tomcat 10/11.
6. Check Project Facets: **Java 21**, **Dynamic Web Module 4.0**. If Eclipse shows a missing Tomcat runtime, select your installed Tomcat 9 runtime in Targeted Runtimes and rebuild. The bundled JDBC/JSTL libraries are in `src/main/webapp/WEB-INF/lib`.
7. Right-click `com.demo.bootstrap.AdminBootstrap` → **Run As → Java Application**. This creates the local demonstration administrator. If the standalone launch cannot find the MySQL driver, right-click the included `mysql-connector-j-9.7.0.jar` → **Build Path → Add to Build Path** and retry.
8. Right-click the project → **Run As → Run on Server** → choose Tomcat 9 → Finish.
9. Open **http://localhost:8080/GroceryProductManagement/**. Substitute your configured port if Tomcat uses another port, such as 7075.

Run the project or index.jsp on Tomcat. DBConnection.java is a utility, not the application entry point. This is an Eclipse project like the reference; it does not require npm or Maven.

## Database setup

Like the reference, SQL is provided here in the README rather than as a separate SQL file. Open a new MySQL Workbench query tab and execute:

```sql
CREATE DATABASE IF NOT EXISTS grocery_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE grocery_db;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    contact VARCHAR(20) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'USER') NOT NULL DEFAULT 'USER'
);

CREATE TABLE IF NOT EXISTS products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(60) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL,
    expiry_date DATE NOT NULL,
    CONSTRAINT chk_price CHECK (price >= 0),
    CONSTRAINT chk_quantity CHECK (quantity BETWEEN 0 AND 1000000)
);

SHOW TABLES;
```

Requires MySQL 8.0+. If you have the previous grocery project, retain its `products` table and create the new `users` table. No credentials from the old apartment application are imported.

Optional sample inventory — run once, because repeating this INSERT adds another batch of sample rows:

```sql
USE grocery_db;
INSERT INTO products (name, category, price, quantity, expiry_date) VALUES
('Organic milk - 1 litre', 'Dairy', 65.00, 24, DATE_ADD(CURDATE(), INTERVAL 3 DAY)),
('Basmati rice - 1 kg', 'Grains & Pulses', 145.00, 40, DATE_ADD(CURDATE(), INTERVAL 180 DAY)),
('Whole wheat bread', 'Bakery', 45.00, 4, DATE_ADD(CURDATE(), INTERVAL 2 DAY)),
('Orange juice - 1 litre', 'Beverages', 120.50, 12, DATE_SUB(CURDATE(), INTERVAL 1 DAY)),
('Turmeric powder - 100 g', 'Spices', 35.00, 30, DATE_ADD(CURDATE(), INTERVAL 365 DAY));
```

## Login details

Both account types use the same login page, as in the reference.

| Account | Email | Password | Creation |
| --- | --- | --- | --- |
| Local demo administrator | admin@portal.com | Admin@123 | Run AdminBootstrap after creating the tables |
| Regular user | Your registered email | Your chosen password | Select Create an account on the login page |

The bootstrap stores a salted password hash. It does not overwrite, reset, or promote an existing account with the same email. These known demo admin credentials are for local coursework; change the constants in AdminBootstrap before creating an account intended for real use. Regular registration always creates the USER role, even if a request submits a different role.

## Project structure

All Java packages below sit inside **src/main/java/com/demo**, matching the reference.

| Package | Files | Purpose |
| --- | --- | --- |
| bootstrap | AdminBootstrap.java | Create the local administrator |
| controller | ProductServlet.java, LoginServlet.java, LogoutServlet.java, RegisterServlet.java | Handle routes, requests and JSP forwarding |
| dao | ProductDao.java, ProductDaoImpl.java, UserDao.java, UserDaoImpl.java | DAO interfaces and JDBC implementations |
| exceptions | GroceryException.java, ProductNotFoundException.java, DuplicateEmailException.java, InvalidCredentialsException.java | Application errors |
| filter | AuthenticationFilter.java | Require login, check CSRF tokens and set request encoding |
| model | Product.java, User.java | Product and account Java beans |
| service | ProductService.java, ProductServiceImpl.java, UserService.java, UserServiceImpl.java | Service interfaces, validation and business operations |
| util | DBConnection.java, PasswordUtil.java | Database access and password hashing |

| Web location | Files |
| --- | --- |
| src/main/webapp | index.jsp, login.jsp, register.jsp |
| src/main/webapp/css | style.css |
| src/main/webapp/WEB-INF/views | dashboard.jsp, product-list.jsp, product-form.jsp, user-list.jsp, profile.jsp, error.jsp, sidebar.jspf |
| src/main/webapp/WEB-INF/lib | jstl-1.2.jar, mysql-connector-j-9.7.0.jar |
| src/main/webapp/WEB-INF | web.xml |
| src/main/webapp/META-INF | MANIFEST.MF |
| Project root | .project, .classpath, .settings, README.md |

The reference's `RegisterService` controller is named **RegisterServlet** here because it extends HttpServlet. `User` replaces `Resident`, and `Product` replaces `Complaint`. Apartment-only fields and complaint status workflows are replaced by grocery inventory fields and expiry indicators.

## Roles and operations

| Feature | Administrator | Regular user |
| --- | --- | --- |
| Login / logout | Yes | Yes |
| Dashboard | Inventory totals and registered-user count | Inventory totals |
| Browse/search all products | Yes | Yes |
| Create/update/delete products | Yes | No |
| View registered users | Yes | No |
| View own profile | Yes | Yes |

Products form one shared store inventory. Hiding buttons is only a UI convenience: the servlet also rejects unauthorized direct requests. All writes use POST, successful writes redirect to the product list, and logout invalidates the session.

## Request flow and routes

A JSP form submits to a controller servlet. The controller calls a service interface; its implementation validates the request and calls a DAO interface. The DAO implementation uses DBConnection and PreparedStatement to access MySQL. The servlet forwards data to a JSP under WEB-INF/views or redirects after a successful write.

| Method | Route | Action |
| --- | --- | --- |
| POST | /register | Register USER account |
| POST | /login | Verify password and create a new authenticated session |
| POST | /logout | Invalidate session |
| GET | /products/dashboard | Inventory summary |
| GET | /products/list?q=milk | Read/search products |
| GET | /products/new | Add form, ADMIN only |
| GET | /products/edit?id=1 | Load a product for editing, ADMIN only |
| POST | /products/create | Create product, ADMIN only |
| POST | /products/update | Update product, ADMIN only |
| POST | /products/delete | Delete product, ADMIN only |
| GET | /products/users | Registered USER accounts, ADMIN only |
| GET | /products/profile | Logged-in account details |

Routes are relative to `/GroceryProductManagement`. Obtain and submit the session CSRF token from the rendered forms, including login and registration forms.

## Validation and inventory rules

- Product name is required, trimmed and limited to 100 characters; category is required and limited to 60. Suggested categories can be selected or another category entered.
- Price ranges from 0 to 99,999,999.99, with at most two decimal places. Java uses BigDecimal and MySQL uses DECIMAL.
- Quantity is a whole number from 0 to 1,000,000. Package size belongs in the name (for example, Rice - 1 kg).
- Expiry date is required, with year 1000–9999. Past dates are allowed for tracking expired stock. Expired means before today; Expiring soon includes today and the next seven days.
- Expiry calculations use the Java server's timezone. For an Indian store, use Tomcat VM argument `-Duser.timezone=Asia/Kolkata`.
- Low stock means 5 units or fewer. Dashboard value includes all inventory, including expired products.
- Duplicate product names are allowed for separate batches. Updates use last-write-wins.
- Registration requires a name, valid email, 10-digit contact and an 8–128-character password. Passwords are stored as salted PBKDF2 hashes.
- Invalid product form submissions preserve entered fields; missing products return a 404 page. Database errors are logged server-side and shown as a friendly message.

## Verification

All 23 delivered Java sources compiled for Java 21 without warnings. All 46 HTTP checks passed, along with bootstrap idempotence and password verification checks. The actual servlets, filter, services, DAO classes and JSPs were exercised on embedded Tomcat 9 with an in-memory H2 database in MySQL compatibility mode. The checks cover account bootstrap, password verification, registration, duplicate email, login/logout, role restrictions, product CRUD, validation, HTML escaping, CSRF protection, search, dashboards and all JSP pages.

A real MySQL server and Eclipse GUI were not available for verification. Compatibility-mode checks do not replace running the database setup and acceptance steps on your local MySQL/Tomcat installation.

Manual acceptance steps:
1. Run the SQL setup, run AdminBootstrap and log in as the administrator.
2. Add a product; search for it; edit price/quantity; reload to verify persistence.
3. Use an expired date and a quantity of 4; verify the expiry and low-stock indicators.
4. Submit a negative price, fractional quantity or blank name; verify rejection.
5. Register a regular user. Confirm products are visible while add/edit/delete and registered-user controls are unavailable.
6. As that user, open /products/new directly; confirm access is denied.
7. Log in as admin, delete a product, then confirm it stays deleted after reload.
8. Sign out and try to reopen a protected page; confirm redirection to login.

## Common setup issues

| Issue | Fix |
| --- | --- |
| Database access denied | Update DBConnection.java to your actual MySQL credentials, then clean/restart Tomcat |
| Communications link failure | Start MySQL and check the host and port |
| Unknown database or table | Run the setup SQL on the same database server |
| javax.servlet cannot be resolved | Add Tomcat 9 under Targeted Runtimes |
| JavaSE-21 is missing | Add JDK 21 under Installed JREs and configure the execution environment |
| JDBC driver not found in bootstrap | Add the bundled MySQL JAR to the Eclipse Java Build Path |
| JSTL tag library missing | Check that WEB-INF/lib contains the included JSTL JAR in the deployed app |
| 404 on project URL | Add the project to the server and check context root and HTTP port |
| 403 after a session timeout | Reopen the login page and submit a fresh form |
| Public Key Retrieval is not allowed | Configure the local MySQL account/driver authentication; for a trusted local test server, allowPublicKeyRetrieval=true can be added to the JDBC URL if needed |
