Here are the complete JSON requests for every endpoint:

---

## POST `/covid` — Create new entry
**Method:** `POST`
**URL:** `http://localhost:8080/covid`
**Body → raw → JSON:**
```json
{
  "country": "Australia",
  "active": 1200,
  "death": 300,
  "recovered": 85000
}
```
**Expected Response `201 Created`:**
```json
{
  "id": 11,
  "country": "Australia",
  "active": 1200,
  "death": 300,
  "recovered": 85000
}
```

---

## GET `/covid` — Get all entries
**Method:** `GET`
**URL:** `http://localhost:8080/covid`
**Body:** None
**Expected Response `200 OK`:**
```json
[
  { "id": 1, "country": "United States", "active": 574000, "death": 95000, "recovered": 3200000 },
  { "id": 2, "country": "Brazil",        "active": 320000, "death": 72000, "recovered": 2800000 },
  { "id": 3, "country": "India",         "active": 450000, "death": 48000, "recovered": 4100000 }
]
```

---

## GET `/covid/{id}` — Get single entry
**Method:** `GET`
**URL:** `http://localhost:8080/covid/1`
**Body:** None
**Expected Response `200 OK`:**
```json
{
  "id": 1,
  "country": "United States",
  "active": 574000,
  "death": 95000,
  "recovered": 3200000
}
```
**If ID not found → `404 Not Found`:**
```json
{}
```

---

## PUT `/covid/{id}` — Full update (all fields required)
**Method:** `PUT`
**URL:** `http://localhost:8080/covid/1`
**Body → raw → JSON:**
```json
{
  "country": "United States Updated",
  "active": 600000,
  "death": 100000,
  "recovered": 3500000
}
```
**Expected Response `200 OK`:**
```json
{
  "id": 1,
  "country": "United States Updated",
  "active": 600000,
  "death": 100000,
  "recovered": 3500000
}
```
**If ID not found → `404 Not Found`**

---

## PATCH `/covid/{id}` — Partial update (only send fields to change)
**Method:** `PATCH`
**URL:** `http://localhost:8080/covid/1`
**Body → raw → JSON:**
```json
{
  "active": 999,
  "death": 50
}
```
**Expected Response `200 OK`:**
```json
{
  "id": 1,
  "country": "United States",
  "active": 999,
  "death": 50,
  "recovered": 3200000
}
```
> `country` and `recovered` are **unchanged** because they were not sent.

**If ID not found → `404 Not Found`**

---

## DELETE `/covid/{id}` — Delete entry
**Method:** `DELETE`
**URL:** `http://localhost:8080/covid/1`
**Body:** None
**Expected Response `200 OK`:**
```json
{
  "message": "Entry with id 1 deleted successfully."
}
```
**If ID not found → `404 Not Found`**

---

## GET `/covid/top5?by=` — Top 5 by field
**Method:** `GET`
**URL:** `http://localhost:8080/covid/top5?by=death`
**Body:** None
**Expected Response `200 OK`:**
```json
[
  { "id": 1, "country": "United States", "active": 574000, "death": 95000,  "recovered": 3200000 },
  { "id": 2, "country": "Brazil",        "active": 320000, "death": 72000,  "recovered": 2800000 },
  { "id": 3, "country": "India",         "active": 450000, "death": 48000,  "recovered": 4100000 },
  { "id": 4, "country": "Russia",        "active": 210000, "death": 31000,  "recovered": 1900000 },
  { "id": 5, "country": "France",        "active": 180000, "death": 29000,  "recovered": 1600000 }
]
```
**Invalid field → `400 Bad Request`:**
```json
{
  "error": "Invalid field: 'xyz'. Valid fields: active, death, recovered."
}
```

---

## GET `/covid/total?by=` — Total sum by field
**Method:** `GET`
**URL:** `http://localhost:8080/covid/total?by=active`
**Body:** None
**Expected Response `200 OK`:**
```json
{
  "field": "active",
  "total": 2304000
}
```
**Invalid field → `400 Bad Request`:**
```json
{
  "error": "Invalid field: 'xyz'. Valid fields: active, death, recovered."
}
```

---

## Quick Reference — Postman Setup for Body requests

For `POST`, `PUT`, `PATCH`:
1. Click **Body** tab
2. Select **raw**
3. Change dropdown from `Text` to **JSON**
4. Paste the JSON and hit **Send**
