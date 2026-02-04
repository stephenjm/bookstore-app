# How to Import the Sample Dashboard

**File:** `sample-dashboard-system-health.json`  
**Location:** `/monitoring/grafana/sample-dashboard-system-health.json`

---

## 📊 What's in the Sample Dashboard?

The sample dashboard includes 5 key visualizations:

1. **Application Status** (Gauge)
   - Shows if app is UP (1) or DOWN (0)
   - Green when healthy, red when down

2. **HTTP Request Rate** (Time Series)
   - Requests per second over time
   - Shows traffic patterns

3. **Response Latency** (Time Series)
   - P95 and P99 percentile response times
   - Helps identify performance issues

4. **JVM Heap Memory Usage** (Time Series)
   - Percentage of heap memory in use
   - Alerts when > 90%

5. **Database Connection Pool** (Time Series)
   - Active and available database connections
   - Shows connection pool health

---

## 🚀 How to Import (4 Easy Steps)

### **Step 1: Open Grafana**
```
http://localhost:7300
Login: admin / admin
```

### **Step 2: Navigate to Dashboard Import**
1. Click the **"+"** icon in left sidebar
2. Select **"Import"**
3. Or go directly to: http://localhost:7300/dashboard/import

### **Step 3: Upload the JSON File**
1. Click **"Upload JSON file"** button
2. Select: `/monitoring/grafana/sample-dashboard-system-health.json`
3. Click **"Open"**

### **Step 4: Configure & Save**
1. Leave default settings (or customize if needed)
2. Select **"Prometheus"** as datasource (if prompted)
3. Click **"Import"** button
4. Dashboard will appear with live data!

---

## 📋 Alternative Method (Copy-Paste)

If you prefer to copy-paste the JSON:

1. Open `sample-dashboard-system-health.json` in text editor
2. Copy all content
3. In Grafana, go to **Dashboard Import**
4. Click **"Paste JSON"** tab
5. Paste the content
6. Click **"Load"**
7. Click **"Import"**

---

## ✅ Verification

After importing, you should see:

- ✅ Dashboard titled "Bookstore System Health Dashboard (Sample)"
- ✅ 5 panels with data
- ✅ Green status gauge showing app is up
- ✅ Charts updating in real-time (30-second refresh)

If you don't see data:
- Wait 30 seconds (Prometheus needs time to collect metrics)
- Check Prometheus has data: http://localhost:7200/graph
- Verify app is sending metrics: `curl http://localhost:7100/actuator/prometheus`

---

## 🛠 Customizing the Dashboard

To modify the dashboard after import:

1. Click **"Edit"** button (top right)
2. Click on any panel to edit its query
3. Modify the PromQL expression
4. Change visualization type (graph, gauge, stat, etc.)
5. Click **"Save"** when done

**Example customizations:**
- Change P95 to P99 latency
- Add new metrics from DASHBOARD_QUERIES_CHEATSHEET.md
- Change color thresholds
- Add annotations for events

---

## 📚 Next Steps

After importing the sample:

1. **Review the queries** used in each panel
2. **Create your own dashboard** using CREATE_GRAFANA_DASHBOARDS.md
3. **Use DASHBOARD_QUERIES_CHEATSHEET.md** for additional metrics
4. **Add team-specific dashboards** for your use cases

---

## 🆘 Troubleshooting

### **"No data" showing in panels**

**Solution 1: Wait for data**
- Fresh Prometheus needs 15-30 seconds to scrape
- Wait 1 minute and refresh dashboard

**Solution 2: Verify Prometheus has data**
- Go to http://localhost:7200/graph
- Try query: `up{job="bookstore-app"}`
- Should return value 1

**Solution 3: Check datasource**
- In Grafana, go to Configuration → Data Sources
- Click Prometheus
- Click "Test" button
- Should say "Data source is working"

### **Dashboard won't import**

**Solution 1: Check JSON validity**
- Use JSON validator: https://jsonlint.com/
- Ensure file is not corrupted

**Solution 2: Try different method**
- If upload fails, use copy-paste method
- Or manually recreate panels using QUICK_REFERENCE_CARD.md

### **Dashboard shows different data**

**Solution: Verify queries**
- Each panel has a PromQL query
- Click panel → Edit to see the query
- Verify it matches your metrics names
- Use Prometheus UI to test query first

---

## 📖 Related Documentation

- **QUICK_REFERENCE_CARD.md** - More PromQL query examples
- **CREATE_GRAFANA_DASHBOARDS.md** - Step-by-step dashboard creation
- **DASHBOARD_QUERIES_CHEATSHEET.md** - Copy-paste queries for other dashboards
- **PROMETHEUS_GRAFANA_ONBOARDING.md** - Complete onboarding guide

---

**Version:** 1.0  
**Last Updated:** February 2, 2026
