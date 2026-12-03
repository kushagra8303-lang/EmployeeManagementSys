# Employee Management System - API Documentation

Base URL: `https://your-backend-service.onrender.com/api/v1`

All requests and responses use JSON.  
CORS is enabled for all origins (`@CrossOrigin(origins = "*")`).

---

## 1. Employees

### Get all employees
**GET** `/api/v1/employees`

Returns a list of all employees.

**Response:** `200 OK` — `[Employee]`

### Get employee by ID
**GET** `/api/v1/employees/{id}`

Returns a single employee.

**Response:** `200 OK` — `Employee`  
**Error:** `404 Not Found` — Employee not found

### Create employee
**POST** `/api/v1/employees`

Creates a new employee.

**Request body:**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "phone": "+1234567890",
  "jobTitle": "Software Engineer",
  "departmentId": "dept_123",
  "managerId": "mgr_456"
}
```

**Response:** `201 Created` — `Employee`  
**Error:** `400 Bad Request` — Validation error or duplicate email

### Update employee
**PUT** `/api/v1/employees/{id}`

Updates an existing employee.

**Request body:** Same as create (all fields).

**Response:** `200 OK` — `Employee`  
**Error:** `404 Not Found` — Employee not found  
**Error:** `400 Bad Request` — Duplicate email

### Delete employee
**DELETE** `/api/v1/employees/{id}`

Deletes an employee.

**Response:** `204 No Content`  
**Error:** `404 Not Found` — Employee not found

---

## 2. Departments

### Get all departments
**GET** `/api/v1/departments`

**Response:** `200 OK` — `[Department]`

### Get department by ID
**GET** `/api/v1/departments/{id}`

**Response:** `200 OK` — `Department`  
**Error:** `404 Not Found`

### Create department
**POST** `/api/v1/departments`

**Request body:**
```json
{
  "name": "Engineering",
  "description": "Software development team"
}
```

**Response:** `201 Created` — `Department`

### Update department
**PUT** `/api/v1/departments/{id}`

**Response:** `200 OK` — `Department`

### Delete department
**DELETE** `/api/v1/departments/{id}`

**Response:** `204 No Content`

---

## 3. Attendance

### Get attendance by employee
**GET** `/api/v1/attendance/employee/{employeeId}`

Returns all attendance records for an employee.

**Response:** `200 OK` — `[Attendance]`  
**Error:** `404 Not Found` — Employee not found

### Check in
**POST** `/api/v1/attendance`

Creates a check-in record.

**Request body:**
```json
{
  "employeeId": "emp_123",
  "date": "2024-01-15",
  "checkInTime": "09:15:00"
}
```

**Response:** `201 Created` — `Attendance`  
**Error:** `400 Bad Request` — Already checked in for this date

### Check out
**PUT** `/api/v1/attendance/{id}/checkout`

Checks out an attendance record.

**Request body:**
```json
{
  "checkOutTime": "18:00:00"
}
```

**Response:** `200 OK` — `Attendance`  
**Error:** `400 Bad Request` — Check-out before check-in

### Delete attendance record
**DELETE** `/api/v1/attendance/{id}`

**Response:** `204 No Content`

---

## 4. Leave Requests

### Get all leave requests
**GET** `/api/v1/leaves`

**Response:** `200 OK` — `[LeaveRequest]`

### Get leave by ID
**GET** `/api/v1/leaves/{id}`

**Response:** `200 OK` — `LeaveRequest`

### Get leave by employee
**GET** `/api/v1/leaves/employee/{employeeId}`

**Response:** `200 OK` — `[LeaveRequest]`

### Create leave request
**POST** `/api/v1/leaves`

**Request body:**
```json
{
  "employeeId": "emp_123",
  "startDate": "2024-02-01",
  "endDate": "2024-02-05",
  "reason": "Vacation"
}
```

**Response:** `201 Created` — `LeaveRequest`  
**Error:** `400 Bad Request` — Invalid dates or overlapping request

### Update leave request
**PUT** `/api/v1/leaves/{id}`

**Response:** `200 OK` — `LeaveRequest`

### Update leave status (approve/reject)
**PUT** `/api/v1/leaves/{id}/status`

**Request body:**
```json
{
  "status": "APPROVED"
}
```

Valid values: `PENDING`, `APPROVED`, `REJECTED`

**Response:** `200 OK` — `LeaveRequest`  
**Error:** `400 Bad Request` — Invalid status

### Delete leave request
**DELETE** `/api/v1/leaves/{id}`

**Response:** `204 No Content`

---

## 5. Data Models

### Employee
| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | String | No (server-generated) | Employee ID |
| name | String | Yes | Employee full name |
| email | String | Yes | Valid email address |
| phone | String | No | Phone number |
| jobTitle | String | No | Job title |
| departmentId | String | No | Reference to Department |
| managerId | String | No | Reference to manager |

### Department
| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | String | No (server-generated) | Department ID |
| name | String | Yes | Department name |
| description | String | No | Department description |

### Attendance
| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | String | No (server-generated) | Attendance ID |
| employeeId | String | Yes | Employee ID |
| date | LocalDate | Yes | Attendance date |
| checkInTime | LocalTime | Yes | Check-in time |
| checkOutTime | LocalTime | No | Check-out time |
| status | AttendanceStatus | No | PRESENT or LATE |

**AttendanceStatus:** `PRESENT` (before 9:30 AM), `LATE` (after 9:30 AM)

### LeaveRequest
| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | String | No (server-generated) | Leave request ID |
| employeeId | String | Yes | Employee ID |
| startDate | LocalDate | Yes | Leave start date |
| endDate | LocalDate | Yes | Leave end date |
| reason | String | Yes | Leave reason |
| status | LeaveStatus | No | PENDING, APPROVED, REJECTED |

---

## 6. Error Responses

All errors return a JSON body:

```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Employee email must be valid",
  "path": "/api/v1/employees"
}
```

### Common status codes
| Code | Meaning |
|------|---------|
| 200 | OK |
| 201 | Created |
| 204 | No Content |
| 400 | Bad Request (validation error) |
| 404 | Not Found |

---

## 7. Render Deployment

### Environment variables

| Variable | Description | Example |
|----------|-------------|---------|
| `SPRING_MONGODB_URI` | MongoDB Atlas connection string | `mongodb+srv://user:pass@cluster.mongodb.net/db` |
| `PORT` | Port to listen on (set by Render) | `10000` |

### Deploy on Render

1. Connect your GitHub repository to Render
2. Create a new **Web Service**
3. Select the `backend/` directory as the root
4. Render will auto-detect the `Dockerfile`
5. Add the `SPRING_MONGODB_URI` environment variable (from MongoDB Atlas)
6. Deploy

### Health check

Render will health-check on the exposed port (`8080` in the Dockerfile, mapped to Render's `PORT` automatically).

---
