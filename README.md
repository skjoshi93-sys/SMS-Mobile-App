# Model School SMS (Android)

Native Android (Kotlin + Jetpack Compose + Material 3 + Room) Student Management System for **शासकीय मॉडल उच्चतर माध्यमिक विद्यालय, धार (म.प्र.)** — School Education Department, Govt. of Madhya Pradesh.

## Ported Features
- **Portal Authentication**: Role-based staff sign-in (`admin` Developer / `CF8952` Operator) with numeric captcha verification.
- **Dashboard & Analytics**: Total students, boys/girls split, issued TC counter, pure Hindi social category breakdown (अनुसूचित जनजाति, अनुसूचित जाति, अन्य पिछड़ा वर्ग, सामान्य), class strength overview, and interactive Scholar Ledger cards (`Register 1` – `Register 6`).
- **Student Registry & Directory**: Full Room SQLite CRUD, instant search across Name, Father Name, Scholar No, Samagra ID, APAAR ID, PEN, and Mobile, plus Register/Class/Category filters.
- **Digital Scholar Register Folio & Transfer Certificate (TC)**: Official bilingual Hindi view with DOB automatically converted to Hindi words, TC issuance tracking, and native Android sharing.
- **Income Tax APA Calculator (Sheet A & Sheet B)**: Supports FY 2024-25, FY 2025-26, and FY 2026-27 across New and Old Tax Regimes with Section 87A rebate, marginal relief, and 4% Health & Education Cess.
- **Backup, CSV Export & Audit Log**: Zero-permission JSON backup/restore and Excel-compatible CSV export via Android Storage Access Framework, Register range editor, and activity audit log.
