# 📘 How to Use the Online Courier Service Application

## 🚀 Starting the Application

### First Time Setup

1. Open PowerShell in the project directory
2. Run the setup script (if Maven isn't installed):
   ```powershell
   .\setup-maven.ps1
   ```

### Starting the Server

```powershell
.\run-app.ps1
```

The application will start on **http://localhost:8080**

### Stopping the Server

Press `Ctrl + C` in the terminal where the app is running

---

## 🌐 Using the Web Interface

### 1. Welcome Page

**URL:** http://localhost:8080/

**What you see:**

- Application information
- List of all available endpoints
- Quick links to test the API

**Example Response:**

```json
{
  "application": "Online Courier Service",
  "version": "1.0.0",
  "status": "RUNNING",
  "available_endpoints": {
    "Track Shipment": "GET /api/shipments/track/{id}",
    "Book Shipment": "POST /api/shipments/book",
    "Health Check": "GET /api/health"
  }
}
```

---

### 2. Tracking Shipments

**URL:** http://localhost:8080/api/shipments/track/{id}

**How to use:**

1. Open your browser
2. Go to: http://localhost:8080/api/shipments/track/1
3. Replace `1` with any shipment ID (1-5)

**What you get:**

```json
{
  "id": 1,
  "origin": "New York",
  "destination": "Los Angeles",
  "recipientName": "Robert Johnson",
  "status": "IN_TRANSIT",
  "createdAt": "2025-10-02T14:07:07",
  "createdBy": {
    "id": 2,
    "username": "john.doe",
    "role": "ROLE_CUSTOMER"
  },
  "agent": {
    "id": 4,
    "username": "agent.mike",
    "role": "ROLE_AGENT"
  }
}
```

**Available Test Shipments:**

- **ID 1:** New York → Los Angeles (IN_TRANSIT)
- **ID 2:** Chicago → Miami (DELIVERED)
- **ID 3:** Seattle → Boston (ASSIGNED)
- **ID 4:** Houston → Phoenix (PENDING)
- **ID 5:** San Francisco → Denver (IN_TRANSIT)

---

### 3. Health Check

**URL:** http://localhost:8080/api/health

**What it does:** Checks if the application is running properly

**Response:**

```json
{
  "status": "UP",
  "timestamp": "2025-10-04T14:07:07.123"
}
```

---

## 💻 Using with Command Line (curl/PowerShell)

### Track a Shipment

```powershell
curl http://localhost:8080/api/shipments/track/1
```

Or in PowerShell:

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/shipments/track/1" -Method Get
```

### Book a New Shipment

```powershell
curl -X POST http://localhost:8080/api/shipments/book `
  -H "Content-Type: application/json" `
  -d '{
    "origin": "Dallas",
    "destination": "Seattle",
    "recipientName": "Alice Cooper"
  }'
```

Or in PowerShell:

```powershell
$body = @{
    origin = "Dallas"
    destination = "Seattle"
    recipientName = "Alice Cooper"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/shipments/book" `
  -Method Post `
  -Body $body `
  -ContentType "application/json"
```

---

## 🗄️ Accessing the Database

### H2 Console Access

1. **Open your browser** to: http://localhost:8080/h2-console

2. **Enter connection details:**

   - **JDBC URL:** `jdbc:h2:mem:courierdb`
   - **Username:** `sa`
   - **Password:** _(leave empty)_

3. **Click "Connect"**

### Useful SQL Queries

**View all shipments:**

```sql
SELECT * FROM SHIPMENTS;
```

**View all users:**

```sql
SELECT * FROM USERS;
```

**Find shipments by status:**

```sql
SELECT * FROM SHIPMENTS WHERE STATUS = 'IN_TRANSIT';
```

**Join shipments with customer info:**

```sql
SELECT s.id, s.origin, s.destination, s.status, u.username AS customer
FROM SHIPMENTS s
JOIN USERS u ON s.created_by_id = u.id;
```

---

## 📱 Complete API Reference

### All Available Endpoints

| Method | Endpoint                         | Description            | Access      |
| ------ | -------------------------------- | ---------------------- | ----------- |
| GET    | `/`                              | Welcome page           | Public      |
| GET    | `/api`                           | API documentation      | Public      |
| GET    | `/api/health`                    | Health check           | Public      |
| GET    | `/api/shipments/track/{id}`      | Track shipment         | Public      |
| POST   | `/api/shipments/book`            | Book new shipment      | Customer    |
| POST   | `/api/shipments/assign`          | Assign to agent        | Admin       |
| PUT    | `/api/shipments/{id}/status`     | Update status          | Admin/Agent |
| GET    | `/api/shipments/my-shipments`    | Get customer shipments | Customer    |
| GET    | `/api/shipments/agent/{agentId}` | Get agent shipments    | Admin/Agent |

---

## 🔐 Test Users

Your application comes with pre-configured test users:

| Username    | Password    | Role     | Use Case                 |
| ----------- | ----------- | -------- | ------------------------ |
| admin       | admin123    | Admin    | Full system access       |
| john.doe    | customer123 | Customer | Book and track shipments |
| jane.smith  | customer123 | Customer | Book and track shipments |
| agent.mike  | agent123    | Agent    | Update delivery status   |
| agent.sarah | agent123    | Agent    | Update delivery status   |

---

## 🎯 Common Use Cases

### Use Case 1: Customer Tracks Their Shipment

**Scenario:** John Doe wants to track his shipment

**Steps:**

1. Open browser
2. Go to: http://localhost:8080/api/shipments/track/1
3. View shipment details including current status

**Result:** See complete shipment information with delivery status

---

### Use Case 2: Book a New Shipment

**Scenario:** Customer wants to book a new delivery

**Using Browser/Postman:**

1. Open Postman or similar tool
2. Set Method to `POST`
3. URL: http://localhost:8080/api/shipments/book
4. Headers: `Content-Type: application/json`
5. Body:

```json
{
  "origin": "Austin",
  "destination": "Portland",
  "recipientName": "Mark Davis"
}
```

6. Send request

**Using PowerShell:**

```powershell
$shipment = @{
    origin = "Austin"
    destination = "Portland"
    recipientName = "Mark Davis"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/shipments/book" `
  -Method Post `
  -Body $shipment `
  -ContentType "application/json"
```

---

### Use Case 3: Admin Assigns Shipment to Agent

**URL:** POST http://localhost:8080/api/shipments/assign?shipmentId=4&agentId=4

**Using PowerShell:**

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/shipments/assign?shipmentId=4&agentId=4" `
  -Method Post
```

---

### Use Case 4: Agent Updates Shipment Status

**URL:** PUT http://localhost:8080/api/shipments/1/status?status=DELIVERED

**Using PowerShell:**

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/shipments/1/status?status=DELIVERED" `
  -Method Put
```

**Available Status Values:**

- `PENDING`
- `ASSIGNED`
- `IN_TRANSIT`
- `DELIVERED`
- `CANCELLED`

---

## 🛠️ Troubleshooting

### Problem: Port 8080 Already in Use

**Solution:**

```powershell
# Stop the process using port 8080
Stop-Process -Id (Get-NetTCPConnection -LocalPort 8080).OwningProcess -Force
```

Then restart: `.\run-app.ps1`

---

### Problem: Application Won't Start

**Check if Java is installed:**

```powershell
java -version
```

**Should show:** Java 17 or higher

**If not installed:** Download from https://www.oracle.com/java/technologies/downloads/

---

### Problem: Maven Not Found

**Run the setup script:**

```powershell
.\setup-maven.ps1
```

This downloads and configures Maven locally.

---

### Problem: Cannot Track Shipment (404 Error)

**Check if shipment exists:**

1. Go to: http://localhost:8080/h2-console
2. Login (Username: `sa`, Password: empty)
3. Run: `SELECT * FROM SHIPMENTS;`
4. Use IDs from the result (1-5 are pre-loaded)

---

## 📊 Monitoring and Logs

### View Application Logs

The logs appear in the terminal where you ran `.\run-app.ps1`

**Key things to look for:**

- `Tomcat started on port(s): 8080` - Server is ready
- `Started CourierServiceApplication` - Application is running
- SQL queries - Database operations
- Error messages - Any issues

---

## 🎓 Learning Examples

### Example 1: Simple Tracking Flow

```powershell
# 1. Check if server is running
curl http://localhost:8080/api/health

# 2. Track a shipment
curl http://localhost:8080/api/shipments/track/1

# 3. View all available endpoints
curl http://localhost:8080/api
```

---

### Example 2: Complete Workflow

```powershell
# 1. Customer books a shipment (Postman/Browser)
# 2. Admin assigns to agent (ID 4)
Invoke-RestMethod -Uri "http://localhost:8080/api/shipments/assign?shipmentId=6&agentId=4" -Method Post

# 3. Agent updates status
Invoke-RestMethod -Uri "http://localhost:8080/api/shipments/6/status?status=IN_TRANSIT" -Method Put

# 4. Customer tracks shipment
curl http://localhost:8080/api/shipments/track/6

# 5. Agent marks as delivered
Invoke-RestMethod -Uri "http://localhost:8080/api/shipments/6/status?status=DELIVERED" -Method Put
```

---

## 🔗 Useful Resources

**Project Files:**

- `README.md` - Complete project documentation
- `APPLICATION_STATUS.md` - Detailed application status
- `QUICK_START.md` - Quick reference guide

**Testing Tools:**

- **Browser:** Chrome, Firefox, Edge
- **API Testing:** Postman, Insomnia
- **Command Line:** PowerShell, curl

---

## 💡 Pro Tips

1. **Keep the terminal open** - Don't close the terminal running the app
2. **Use Postman** - For easier API testing with POST/PUT requests
3. **Check H2 Console** - To see database changes in real-time
4. **Read the logs** - They show what's happening in the application
5. **Test with different IDs** - Try shipments 1-5 for different scenarios

---

## 🆘 Need Help?

1. **Check logs** in the terminal
2. **Verify server is running** at http://localhost:8080/api/health
3. **Test with simple GET request** first
4. **Use H2 Console** to verify data exists
5. **Review documentation** in README.md

---

## 📞 Quick Command Reference

```powershell
# Start application
.\run-app.ps1

# Stop application
Ctrl + C

# Track shipment
curl http://localhost:8080/api/shipments/track/1

# Check health
curl http://localhost:8080/api/health

# View database
# Browser: http://localhost:8080/h2-console

# Kill port 8080
Stop-Process -Id (Get-NetTCPConnection -LocalPort 8080).OwningProcess -Force
```

---

**🎉 You're all set! Start exploring your courier service application!**

For detailed documentation, see `README.md`
