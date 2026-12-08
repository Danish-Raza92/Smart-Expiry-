# 📱 Smart Expiry - Project Requirements & Specification

Yeh file **Smart Expiry** project ki tamam requirements aur specifications ko track aur update karne ke liye hai. Jab bhi nayi requirement aaye ya purani badle, aap is file ko yahan update kar sakte hain.

---

## 🎯 1. Project Overview
* **Project Name:** Smart Expiry
* **Target Audience:** Daily users tracking food items, medicines, cosmetics, groceries, subscriptions, and documents.
* **Core Goal:** Products ki expiry dates manage karna, timely alerts/notifications dena, aur wastage kam karna.

---

## 🛠️ 2. Core Functional Requirements

### 📋 Phase 1: MVP (Minimum Viable Product)
- [ ] **Item Management (CRUD):**
  - Item add karna (Name, Expiry Date, Category, Quantity, Notes).
  - Item edit karna aur delete karna.
- [ ] **Category Management:**
  - Default categories: *Food, Medicine, Cosmetics, Household, Subscriptions*.
  - Custom category add karne ka option.
- [ ] **Expiry Status Calculation:**
  - 🟢 **Fresh:** > 7 days remaining
  - 🟡 **Expiring Soon:** 1 to 7 days remaining
  - 🔴 **Expired:** Expiry date passes
- [ ] **Notifications & Alerts:**
  - Daily scheduled notification (e.g., 9:00 AM) for items expiring soon.
- [ ] **Search & Filter:**
  - Name aur Category ke hisab se search karna.
  - Sort by: *Nearest Expiry Date, Alphabetical, Date Added*.

---

### 🚀 Phase 2: Advanced Features
- [ ] **Barcode / QR Code Scanner:**
  - Product barcode scan kar ke automatically title/details extract karna.
- [ ] **Receipt / Image Attachment:**
  - Item ke sath receipt ya product image upload/capture karna.
- [ ] **Cloud Backup & Sync:**
  - Firebase / Supabase integration for online sync & multi-device support.
- [ ] **Dark Mode & Multilingual Support:**
  - Urdu & English language support.

---

## 🗃️ 3. Data Model Structure

```java
public class ExpiryItem {
    private String id;
    private String name;
    private String category;
    private long manufactureDate;
    private long expiryDate;
    private int quantity;
    private String notes;
    private boolean isConsumed;
}
```

---

## 📝 4. Requirements Change Log (Update Tracker)

| Date | Version | Feature / Requirement Change | Status |
| :--- | :--- | :--- | :--- |
| 2025-03-09 | v1.0 | Initial Requirements Document Created | 🟡 In Progress |

---

> 💡 **Tip:** Jab bhi koi nayi requirement aaye ya kisi feature me badlao ho, is file me update karein aur Gemini AI se keh kar direct code me implementation karwayen!
