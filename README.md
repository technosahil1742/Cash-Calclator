# Cash Calculator by Sahil

A professional Cash Denomination Counter, Billing & POS Invoice Generator, Commercial Financial Calculator, and Customer Khata Ledger Android application built with Kotlin and Jetpack Compose.

## Key Features

- **Cash Denomination Counter**:
  - Full support for Indian currency notes (₹500, ₹200, ₹100, ₹50, ₹20, ₹10, ₹5, ₹2, ₹1) with realistic visual styling and motif representations.
  - Live real-time total calculation with note count badges.
  - Indian numbering system formatting (Lakhs & Crores) and instant verbal speech output (Text-to-Speech in Hindi/English).
  - Number to Words conversion in both English and Hindi.
  - Extra cash adjustments: Other Plus (+) and Other Minus (-).
  - Customizable denominations (enable/disable notes or add custom denominations).

- **POS Retail Billing & Invoicing**:
  - Quick multi-item bill generation with Item name, Quantity, Unit Rate, and Item-level Discount %.
  - Overall bill discount %, GST / Tax calculation, Paid amount, and live Balance Due tracker.
  - Thermal receipt generation with instant WhatsApp and System Share.

- **Commercial Financial Calculator**:
  - Standard arithmetic keypad with quick GST tax adder (+5%, +12%, +18%, +28%, -GST).
  - Indian multiplier shortcuts (1K, 10K, 1 Lakh, 1 Crore).
  - Live calculation with verbal amount breakdown.

- **Customer Khata (Digital Udhar/Jama Ledger)**:
  - Complete customer directory with contact details.
  - Record Jama (Received +) and Udhar (Given -) entries with multiple payment modes (Cash, UPI, Bank, Other).
  - Instant statement generation and WhatsApp share.

- **Security & Customization**:
  - 4-digit PIN lock for complete privacy and data security.
  - Shop name, owner name, receipt header/footer, and Instagram handle branding.
  - Full local persistence powered by Room Database.

## Tech Stack
- **Framework**: Kotlin, Jetpack Compose, Material Design 3 (M3)
- **Architecture**: MVVM (Model-View-ViewModel) + Repository Pattern
- **Persistence**: AndroidX Room Database + Coroutines & Flow
- **Speech**: Android TextToSpeech Engine
