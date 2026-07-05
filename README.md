# 🍽️ Fusion Feast — Full Stack Restaurant Web Application

> Where East meets West, tradition meets innovation, and every bite tells a story of two worlds.


---

## 📋 Table of Contents

- [About the Project](#about-the-project)
- [Technologies Used](#technologies-used)
- [Project Structure](#project-structure)
- [Database Design](#database-design)
- [API Endpoints](#api-endpoints)
- [Prerequisites](#prerequisites)
- [Setup & Installation](#setup--installation)
- [Running the Project](#running-the-project)
- [Features](#features)
- [API Integrations](#api-integrations)
- [Screenshots](#screenshots)

---

## 📖 About the Project

**Fusion Feast** is a complete full-stack restaurant web application built using Java EE technologies. It demonstrates the complete web development lifecycle from frontend HTML/CSS/JavaScript to backend Java Servlets, JSP, JDBC, and MySQL database connectivity.

The application allows customers to:
- Browse a dynamic menu loaded from MySQL database
- Make table reservations online
- Receive email confirmations via SendGrid API
- Pay reservation deposits via Razorpay API
- Receive SMS confirmations via Twilio API

Restaurant staff can:
- View today's reservations on the Admin Dashboard
- Confirm, complete or cancel bookings
- View featured dishes

---

## 🛠️ Technologies Used

| Layer | Technology |
|---|---|
| **Frontend** | HTML5, CSS3, JavaScript (ES6+) |
| **Backend** | Java Servlets, JSP |
| **Database** | MySQL 8+, JDBC |
| **Server** | Apache Tomcat 10.1 |
| **Build Tool** | Apache Maven 3.9.16 |
| **Email API** | SendGrid |
| **Payment API** | Razorpay |
| **SMS API** | Twilio |
| **Protocol** | HTTP (GET/POST), JSON |

---

## 📁 Project Structure

```
fusion-feast/
├── pom.xml                          # Maven build configuration
├── fusion_feast_db.sql              # Database schema + sample data
├── README.md                        # This file
└── src/
    └── main/
        ├── java/com/fusionfeast/
        │   ├── util/
        │   │   ├── DBConnection.java     # JDBC connection manager
        │   │   ├── EmailService.java     # SendGrid email API
        │   │   └── SMSService.java       # Twilio SMS API
        │   ├── model/
        │   │   ├── Customer.java         # Customer POJO
        │   │   ├── Reservation.java      # Reservation POJO
        │   │   ├── Dish.java             # Dish POJO
        │   │   ├── Review.java           # Review POJO
        │   │   └── ContactMessage.java   # Contact message POJO
        │   ├── dao/
        │   │   ├── CustomerDAO.java      # Customer DB operations
        │   │   ├── DishDAO.java          # Menu DB operations
        │   │   ├── ReservationDAO.java   # Reservation DB operations
        │   │   └── ContactMessageDAO.java# Contact message DB ops
        │   └── servlet/
        │       ├── MenuServlet.java      # GET  /menu
        │       ├── ReservationServlet.java# POST /reserve
        │       ├── AdminServlet.java     # GET/POST /admin
        │       ├── ContactServlet.java   # POST /contact
        │       └── PaymentServlet.java   # POST /payment/verify
        └── webapp/
            ├── index.html               # Main website
            └── WEB-INF/
                ├── web.xml              # Deployment descriptor
                └── jsp/
                    └── admin.jsp        # Admin dashboard
```

---

## 🗄️ Database Design

The application uses a MySQL database named `fusion_feast` with 10 tables:

| Table | Description |
|---|---|
| `categories` | Menu categories (Starters, Mains, Desserts, Drinks) |
| `dishes` | Full menu items with price, tag, availability |
| `customers` | Guest records with loyalty points |
| `tables` | Physical dining tables by section & capacity |
| `reservations` | Bookings with status tracking |
| `orders` | Order headers with payment info |
| `order_items` | Line items per order |
| `staff` | Employee records with roles |
| `reviews` | Customer ratings (approval workflow) |
| `contact_messages` | Website enquiry form submissions |

### Database Views
- `v_menu` — Available menu items with category
- `v_todays_reservations` — Today's bookings for host desk
- `v_order_summary` — Order overview
- `v_top_dishes` — Best-selling dishes

### Stored Procedures
- `sp_make_reservation()` — End-to-end reservation creation
- `sp_daily_revenue()` — Daily revenue report

---

## 🌐 API Endpoints

| Method | URL | Description |
|---|---|---|
| GET | `/fusion-feast/` | Restaurant website |
| GET | `/fusion-feast/menu` | All menu items (JSON) |
| GET | `/fusion-feast/menu?category=mains` | Filtered menu (JSON) |
| POST | `/fusion-feast/reserve` | Create reservation |
| POST | `/fusion-feast/contact` | Submit contact message |
| GET | `/fusion-feast/admin` | Admin dashboard (JSP) |
| POST | `/fusion-feast/admin` | Update reservation status |
| GET | `/fusion-feast/payment/key` | Get Razorpay key |
| GET | `/fusion-feast/payment/order` | Create payment order |
| POST | `/fusion-feast/payment/verify` | Verify payment |

---

## ✅ Prerequisites

Make sure you have these installed:

| Tool | Version | Download |
|---|---|---|
| Java JDK | 17+ | https://adoptium.net |
| Apache Maven | 3.9+ | https://maven.apache.org |
| Apache Tomcat | 10.1+ | https://tomcat.apache.org |
| MySQL | 8.0+ | https://dev.mysql.com |

---

## ⚙️ Setup & Installation

### 1. Clone or Download the Project
```bash
cd ~/Desktop
# Place the fusion-feast folder here
```

### 2. Setup MySQL Database
```bash
# Login to MySQL
mysql -u root -p

# Import the database
mysql -u root -p < fusion_feast_db.sql
```

### 3. Create Database User
```sql
CREATE USER 'fusionuser'@'localhost' IDENTIFIED BY 'fusion123';
GRANT ALL PRIVILEGES ON fusion_feast.* TO 'fusionuser'@'localhost';
FLUSH PRIVILEGES;
```

### 4. Configure Database Connection
Open `src/main/java/com/fusionfeast/util/DBConnection.java`:
```java
private static final String USER     = "fusionuser";
private static final String PASSWORD = "fusion123";
```

### 5. Configure API Keys (Optional)
**SendGrid Email** — `src/main/java/com/fusionfeast/util/EmailService.java`:
```java
private static final String API_KEY = "SG.your_sendgrid_key";
private static final String FROM    = "your_verified@email.com";
```

**Twilio SMS** — `src/main/java/com/fusionfeast/util/SMSService.java`:
```java
private static final String ACCOUNT_SID = "your_twilio_sid";
private static final String AUTH_TOKEN  = "your_twilio_token";
private static final String FROM_NUMBER = "+1XXXXXXXXXX";
```

**Razorpay Payment** — `src/main/java/com/fusionfeast/servlet/PaymentServlet.java`:
```java
private static final String KEY_ID     = "your_razorpay_key_id";
private static final String KEY_SECRET = "your_razorpay_key_secret";
```

---

## 🚀 Running the Project

### Step 1 — Start MySQL
```bash
# Mac
/usr/local/mysql/support-files/mysql.server start

# Windows
net start MySQL80
```

### Step 2 — Build the Project
```bash
cd ~/Desktop/fusion-feast
mvn clean package
```

You should see:
```
BUILD SUCCESS
```

### Step 3 — Deploy to Tomcat
```bash
# Copy WAR file
cp target/fusion-feast.war ~/Downloads/apache-tomcat-10.1.40/webapps/

# Start Tomcat
~/Downloads/apache-tomcat-10.1.40/bin/startup.sh
```

### Step 4 — Open in Browser
```
http://localhost:8080/fusion-feast/        → Website
http://localhost:8080/fusion-feast/admin   → Admin Dashboard
http://localhost:8080/fusion-feast/menu    → Menu JSON API
```

### To Stop the Application
```bash
~/Downloads/apache-tomcat-10.1.40/bin/shutdown.sh
```

---

## ✨ Features

### Website (index.html)
- **Hero Section** — Animated background with CTA buttons
- **Dynamic Menu** — Live data fetched from MySQL via AJAX
- **Tab Filtering** — Filter menu by Starters, Mains, Desserts, Drinks
- **Reservation Form** — Full booking form with client-side validation
- **Experience Section** — Chef's Table, Wine Pairing, Workshops
- **Gallery** — Interactive photo gallery
- **Testimonials** — Customer reviews
- **Responsive Design** — Works on all screen sizes

### Admin Dashboard (JSP)
- Today's reservations count
- All reservations with status badges
- Confirm / Complete / Cancel actions
- Featured dishes display

### Backend
- MVC architecture with Servlet + JSP
- DAO pattern for database operations
- PreparedStatement for SQL injection prevention
- Multithreaded email/SMS sending
- HMAC-SHA256 payment signature verification

---

## 🔌 API Integrations

### SendGrid (Email)
- Sends HTML reservation confirmation emails
- Sends payment receipt emails
- Sign up free at https://sendgrid.com

### Razorpay (Payment)
- Online deposit collection
- HMAC-SHA256 signature verification
- Test mode available
- Sign up at https://razorpay.com

### Twilio (SMS)
- Reservation confirmation SMS
- Payment confirmation SMS
- Cancellation SMS
- Sign up free at https://twilio.com

---

## 📊 Request Flow

```
Browser (HTML + CSS + JS)
        │
        │ HTTP GET/POST
        ▼
Apache Tomcat 10.1
        │
        ▼
Java Servlet (validates request)
        │
        ▼
DAO Layer (JDBC PreparedStatement)
        │
        ▼
MySQL Database (fusion_feast)
        │
        ▼
Response (JSON / JSP rendered HTML)
        │
        ▼
Browser (displays result)
```

---

## 👨‍💻 Author

**Ashish Dwivedi**
Full Stack Web Application — Java EE Course Project

---

## 📄 License

This project is built for educational purposes as part of a Web Technologies course covering HTTP, HTML, CSS, JavaScript, Servlets, JSP, and MySQL.
