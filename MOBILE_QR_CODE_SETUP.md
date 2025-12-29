# Mobile QR Code Setup Guide

## Problem
When scanning QR codes on mobile devices, you may see "ERR_CONNECTION_REFUSED" or "This site can't be reached" because the QR code uses `localhost` which doesn't work on mobile devices.

## Solution
The backend now automatically detects your computer's local IP address for QR code generation. However, you can also manually configure it.

---

## Option 1: Auto-Detection (Recommended)
The backend will automatically detect your local IP address when generating QR codes. **No configuration needed!**

Just make sure:
1. Your computer and phone are on the same Wi-Fi network
2. The backend is running
3. Generate a new QR code after starting the server

---

## Option 2: Manual Configuration

### Step 1: Find Your Computer's IP Address

#### Windows:
```cmd
ipconfig
```
Look for "IPv4 Address" under your active network adapter (usually Wi-Fi or Ethernet).
Example: `192.168.1.100`

#### Mac/Linux:
```bash
ifconfig
```
OR
```bash
ip addr
```
Look for `inet` address (not `127.0.0.1` or `localhost`).
Example: `192.168.1.100`

### Step 2: Update application.properties

Open `src/main/resources/application.properties` and set:

```properties
server.host=192.168.1.100
```

Replace `192.168.1.100` with your actual IP address.

### Step 3: Restart the Backend

Restart your Spring Boot application for changes to take effect.

---

## Testing

1. **Start the backend** on your computer
2. **Generate a QR code** using:
   ```
   GET http://localhost:8088/api/qr/generate/{collegePin}/{deviceId}
   ```
3. **Check the QR URL** in the response - it should show your IP address:
   ```json
   {
     "qrUrl": "http://192.168.1.100:8088/api/scan/verify-web?...",
     "qrCodeImage": "..."
   }
   ```
4. **Scan the QR code** with your phone (both devices on same Wi-Fi)
5. **Verify** the student details display in your phone's browser

---

## Troubleshooting

### Issue: Still getting connection refused

**Solution 1: Check Firewall**
- Windows: Allow Java/Spring Boot through Windows Firewall
- Mac: System Preferences → Security & Privacy → Firewall
- Linux: Check iptables/ufw rules

**Solution 2: Verify IP Address**
- Make sure you're using the correct IP address
- The IP should NOT be `127.0.0.1` or `localhost`
- Both devices must be on the same network

**Solution 3: Check Server Binding**
- Verify `server.address=0.0.0.0` in `application.properties`
- This allows connections from any network interface

**Solution 4: Test Connection**
- On your phone's browser, try: `http://YOUR_IP:8088/api/admin/students`
- If this works, the QR code should work too

### Issue: Auto-detection not working

**Solution:**
1. Manually set `server.host` in `application.properties`
2. Use the IP address from `ipconfig` (Windows) or `ifconfig` (Mac/Linux)

### Issue: IP address changes frequently

**Solution:**
- Configure a static IP on your router for your computer
- Or update `server.host` in `application.properties` each time

---

## Quick Commands Reference

### Find IP Address:
- **Windows:** `ipconfig | findstr IPv4`
- **Mac/Linux:** `ifconfig | grep "inet " | grep -v 127.0.0.1`
- **Linux (modern):** `ip addr show | grep "inet " | grep -v 127.0.0.1`

### Test Connection from Phone:
Open in phone browser: `http://YOUR_IP:8088/api/admin/students`

### Generate QR Code:
```
GET http://localhost:8088/api/qr/generate/1234567890/device123
```

---

## Example Configuration

```properties
# Server configuration
server.address=0.0.0.0
server.port=8088

# QR Code Host Configuration
# Set to your computer's local IP for mobile access
server.host=192.168.1.100
```

---

## Notes

- **Auto-detection** works best when both devices are on the same network
- **Manual configuration** is more reliable if auto-detection fails
- The IP address in QR codes is **only for mobile access** - localhost still works for local testing
- If your IP changes, either update `server.host` or restart the server (auto-detection will pick up new IP)







