# Enterprise Resource Planning (ERP) System - Backend

هذا المستودع يحتوي على الواجهة الخلفية (Backend) لنظام ERP متكامل مبني لتغطية دورة حياة الشركات بكافة أنواعها (مستوردين، مخازن، ومحلات تجزئة). النظام يدعم تعدد الكيانات (Multi-Entity)، تعدد العملات، والمزامنة اللحظية للبيانات.

## 🚀 التقنيات المستخدمة بمتانة (Core Technologies)

- **Java 17**
- **Spring Boot 3.2.3**
  - **Spring Web** (لبناء الـ RESTful APIs)
  - **Spring Data JPA / Hibernate 6** (للتعامل مع قواعد البيانات كـ ORM)
  - **Spring Security** (لحماية المسارات والـ Endpoints)
  - **Spring Validation** (للتحقق من صحة المدخلات DTOs)
  - **Spring WebSocket** (لدعم الاتصال اللحظي - Real-time Communication)
- **MySQL 8** (قاعدة البيانات الأساسية العلائقية - Relational Database)
- **Redis Stack & Redis OM Spring**
  - استخدام **Redis** كقاعدة بيانات NoSQL في الذاكرة (In-Memory).
  - استخدام **RediSearch** للبحث النصي الفائق السرعة (Full-Text Search).
- **JWT (JSON Web Tokens)**: عبر مكتبة `jjwt` لإدارة الجلسات والمصادقة.
- **Lombok**: لتقليل الـ Boilerplate code (Getters, Setters, Builders).
- **Swagger / OpenAPI 3**: لتوثيق الـ APIs (عبر مكتبة `springdoc-openapi`).
- **Bucket4j**: لتطبيق نظام الـ Rate Limiting وحماية الـ Endpoints.

---

## 🔥 الميزات الإضافية والـ ("Bonuses") المتقدمة

تم بناء هذا النظام وتصميمه ليحتوي على ممارسات برمجية متقدمة (Best Practices) وحلول غير تقليدية (Bonuses) تجعله نظاماً جاهزاً للعمل الاحترافي:

### 1️⃣ محرك بحث فائق السرعة (Redis Full-Text Search)
بدلاً من الاعتماد على استعلامات `LIKE %query%` البطيئة في SQL، تم دمج محرك **RediSearch** ليقوم بالآتي:
- **البحث التنبؤي (Smart Autocomplete):** Endpoint سريع جداً يبحث في (المنتجات، الموردين، العملاء، الخ) في نفس اللحظة بأقل من `50ms`.
- **مزامنة البيانات (Data Synchronization):** `DataSyncService` يقوم بنسخ بيانات الـ MySQL إلى Redis تلقائياً ليكون البحث دائماً In-Memory.

### 2️⃣ التعامل مع تعدد العملات (Multi-Currency Support)
- دعم كامل لإصدار فواتير الاستيراد بـ (الدولار USD، الريمبي RMB، والجنيه المصري EGP).
- وجود `ExchangeRateController` لتسجيل أسعار الصرف يومياً.
- **محاسبة المستورد (Import Accounting Summary):** تقارير ديناميكية تحسب تكلفة الفاتورة بالعملة الأجنبية وما يعادلها بالمصري وقت إنشاء الفاتورة.

### 3️⃣ نظام الخزائن المعقد (Master & Sub-Treasuries)
- **خزانة رئيسية (Master Treasury):** لكل عملة (دولار، جنيه، الخ).
- **خزائن فرعية (Sub-Treasuries):** لكل كيان في النظام (للمستورد، للمخزن، للمحل).
- **ربط آلي مع المعاملات الدفترية:** عند دفع فاتورة أو تسجيل مصروف، يتم الخصم التلقائي (Auto-Debit) من الخزانة الفرعية، وتوليد `TreasuryTransaction` (قيد مالي) لضمان عدم وجود تلاعب.
- دعم عمليات تحويل الأموال والـ **Currency Exchange** (شراء دولار وبيع جنيه) داخل النظام.

### 4️⃣ إدارة الديون والشيكات (Debt & Check Management)
- **Debts:** تتبع الديون التي لنا (Receivables) والديون التي علينا (Payables). دعم عمليات السداد الجزئي (Partial Payments).
- **Checks:** تسجيل الشيكات (الصادرة والواردة) وورق القبض/الدفع، مع دعم رفع صور الشيكات.
- ربط تحصيل الشيك وتسديد الديون مباشرة بالخزينة لعمل (Auto-Debit/Credit).

### 5️⃣ الحماية المتقدمة والمصادقة (Advanced Security)
- تطبيق **Stateless Authentication** باستخدام الـ JWT.
- فلتر `JwtAuthFilter` مخصص لاستخراج الـ Claims، وتحميل بيانات المستخدم بدون كثرة الاستعلام من قاعدة البيانات.
- دعم الـ **Refresh Token** لعمل تجديد للجلسة بدون الحاجة لأن يقوم المستخدم بإعادة تسجيل الدخول.

### 6️⃣ كود نظيف وهيكلة معمارية (Clean Architecture & DTO Pattern)
- فصل تام بين طبقات التطبيق (`Controllers`, `Services`, `Repositories`, `Entities`).
- استخدام نمط **DTOs (Data Transfer Objects)** (مثل `EmployeeRequest`, `InvoiceRequest`) للرد واستقبال البيانات، لمنع تسريب بيانات غير مرغوبة للواجهة الأمامية ولتجنب مشاكل الـ Circular Dependencies.
- كود مدعوم بتعليقات الـ Swagger `@Operation` لكل Endpoint.

### 7️⃣ مراقبة النظام والتحكم في المعدل (Rate Limiting & Logging)
- **Bucket4j (Token Bucket):** حماية الـ APIs من الاستخدام المفرط عبر تحديد عدد الطلبات المسموحة (Rate Limit) لكل IP (حالياً 100 طلب/دقيقة).
- **Request Logging:** تصميم `RequestLoggingFilter` يسجل كل تفاصيل الـ HTTP Requests والـ Responses بألوان مميزة في الـ Console، مع قياس الوقت المستغرق (Execution Time) بالملي ثانية لمراقبة الأداء.

### 8️⃣ إصدارات الـ API (Versioning v1)
- هيكلة المسارات لتبدأ بـ `/api/v1/` لضمان استمرارية النظام وسهولة التحديث مستقبلاً دون كسر التوافقية مع التطبيقات الخارجية أو واجهات المستخدم.

---

## ⚙️ كيفية التشغيل

1. **إعداد قواعد البيانات:**
   - تأكد من تشغيل أداة MySQL على المنفذ `3306`. (البيانات موجودة في `application.properties`).
   - تأكد من تشغيل **Redis Stack** (وليس Redis العادي) للحصول على موديول البحث:
     ```bash
     docker run -d --name redis-stack -p 6379:6379 redis/redis-stack-server:latest
     ```
2. **بناء المشروع وتشغيله:**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```
3. **توثيق الواجهات (Swagger UI):**
   - بعد تشغيل الخادم، قم بزيارة: `http://localhost:8080/swagger-ui.html`
# remaic-export-erp
