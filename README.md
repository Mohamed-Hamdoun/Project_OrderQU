# نظام إدارة طابور مكتب شؤون الطلاب
### Smart University Queue Management System

نظام ويب كامل لإدارة طابور دفع الرسوم الدراسية في مكتب شؤون الطلاب: تسجيل الطلاب، إصدار رقم دور تلقائي، نداء الطالب التالي، ومتابعة الحالة لحظة بلحظة من لوحة تحكم للموظف.

- **الواجهة (Frontend):** Angular 19 (Standalone Components) + TypeScript + SCSS
- **الخلفية (Backend):** Java 17 + Spring Boot 3.3 + Spring Data JPA + Spring Security (BCrypt + JWT)
- **قاعدة البيانات:** MySQL 8
- **الواجهة البرمجية:** REST APIs

> الواجهة بالإنجليزية كلها، وكل النصوص موجودة في ملف واحد `frontend/src/app/core/strings.ts`، فتقدر تحوّلها للعربية بتعديل هذا الملف وحده (وتغيّر `dir="ltr"` إلى `dir="rtl"` في `frontend/src/index.html`).

---

## 1) هيكل المشروع

```
university-queue-system/
├── backend/                        # Spring Boot
│   ├── pom.xml
│   └── src/main/java/com/university/queue/
│       ├── domain/                 # Student, QueueTicket, Admin, QueueCounter, TicketStatus
│       ├── repository/             # Spring Data JPA repositories
│       ├── service/                # StudentService, QueueService, DashboardService, AuthService
│       ├── web/                    # REST controllers + Pageables helper
│       ├── dto/                    # Request/Response records + validation
│       ├── exception/              # BusinessRuleException, NotFoundException, GlobalExceptionHandler
│       └── config/                 # SecurityConfig, JwtService, JwtAuthenticationFilter, DataInitializer
│   └── src/test/java/...           # 14 اختبار تكاملي (MockMvc) على H2
├── frontend/                       # Angular
│   └── src/app/
│       ├── core/                   # services, models, strings, interceptor, guard
│       ├── shared/                 # toast, confirm dialog, status badge
│       └── features/               # login, layout, dashboard, students, queue
├── database/schema.sql             # سكيما MySQL كاملة (جداول + مفاتيح + قيود)
└── docs/screenshots/               # صور الشاشات
```

---

## 2) المتطلبات

| البرنامج | الإصدار |
|---|---|
| JDK | 17 أو أحدث |
| Maven | 3.9 أو أحدث |
| Node.js | 18 أو أحدث (مع npm) |
| MySQL | 8.x |

---

## 3) تشغيل قاعدة البيانات (MySQL)

```bash
mysql -u root -p < database/schema.sql
```

السكيما تنشئ قاعدة `university_queue` وكل الجداول: `students`, `queue_tickets`, `queue_counters`, `admins`.

ينصح بإنشاء مستخدم للتطبيق (بدل استخدام root):

```sql
CREATE USER 'queue_app'@'localhost' IDENTIFIED BY 'كلمة_سر_قوية';
GRANT SELECT, INSERT, UPDATE, DELETE ON university_queue.* TO 'queue_app'@'localhost';
FLUSH PRIVILEGES;
```

---

## 4) تشغيل الخلفية (Backend)

الإعدادات في `backend/src/main/resources/application-mysql.yml`. لا تضع كلمة سر حقيقية في الملف — استخدم متغيرات البيئة:

```bash
cd backend

export DB_URL="jdbc:mysql://localhost:3306/university_queue?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8"
export DB_USERNAME="queue_app"
export DB_PASSWORD="كلمة_السر"
export JWT_SECRET="$(openssl rand -base64 48)"        # مفتاح سري خاص بك (Base64)
export BOOTSTRAP_ADMIN_PASSWORD="كلمة_سر_الأدمن"

mvn spring-boot:run
```

أو بعد بناء الجار:

```bash
mvn clean package -DskipTests
java -jar target/queue-management-1.0.0.jar
```

الخادم يعمل على `http://localhost:8081` (تقدر تغيّره بـ `SERVER_PORT`).

### بيانات الدخول الأولى

أول مرة يشتغل فيها التطبيق، لو جدول `admins` فاضي، يتعمل حساب أدمن واحد بالقيم دي:

| المستخدم | كلمة السر |
|---|---|
| `admin` | `Admin@12345` (أو قيمة `BOOTSTRAP_ADMIN_PASSWORD`) |

كلمة السر تُخزَّن كـ BCrypt hash، مش نص واضح. **غيّرها قبل أي استخدام حقيقي** (أو أنشئ أدمن جديد بحشوة BCrypt مناسبة في جدول `admins`).

### تشغيل سريع بدون MySQL (للتجربة فقط)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

بروفايل `local` يستخدم H2 في الذاكرة بنفس الجداول — البيانات تضيع مع إغلاق البرنامج. قاعدة البيانات الحقيقية هي MySQL.

---

## 5) تشغيل الواجهة (Frontend)

```bash
cd frontend
npm install
npm start          # ng serve
```

افتح `http://localhost:4200`.

عنوان الـAPI مضبوط في `frontend/src/environments/environment.ts`:

```ts
export const environment = {
  production: false,
  apiBaseUrl: 'http://localhost:8081/api'
};
```

لو غيّرت بورت الخلفية، عدّل الرابط هنا، وأضف الأصل (origin) الجديد في `app.cors.allowed-origins` داخل `application.yml`.

للبناء للإنتاج:

```bash
npm run build     # الناتج في dist/frontend/browser
```

---

## 6) قواعد العمل المطبقة

1. **رقم الدور** يبدأ من 1 كل يوم، ويُصدر داخل معاملة مع قفل (pessimistic lock) على عدّاد اليوم، فمستحيل يتكرر رقم.
2. **لا يوجد أكثر من تذكرة نشطة لنفس الطالب**: قيد `uk_student_active (student_id, active_flag)` في قاعدة البيانات يمنعها، ورسالة واضحة لو حاولت.
3. **حالات التذكرة:** `WAITING` ← `IN_PROGRESS` ← `COMPLETED`، أو `CANCELLED` من أي حالة نشطة. الحالة النهائية لا تتغير.
4. **نداء التالي** (`call-next`) يخدم أصغر رقم في حالة انتظار، ويرفض النداء لو فيه طالب قيد الخدمة بالفعل.
5. **لا يمكن إكمال الدفع** لطالب لم يُنادَ عليه.
6. **حذف طالب** عنده تذكرة نشطة مرفوض؛ لو كل تذاكره مغلقة يُحذف مع تذاكرته المغلقة.
7. **التحقق من البيانات** في الطرفين (Frontend + Backend): رقم جامعي فريد، بريد فريد وصحيح، سنة دراسية من 1 إلى 6، رقم هاتف صحيح.

---

## 7) واجهات الـAPI

كل المسارات تحت `/api`. كلها محمية بـ JWT ما عدا تسجيل الدخول.

| Method | Endpoint | الوظيفة |
|---|---|---|
| POST | `/auth/login` | تسجيل دخول الأدمن → `token` + بيانات الحساب |
| GET | `/auth/me` | بيانات الأدمن الحالي |
| GET | `/students?search=&page=&size=&sort=` | قائمة الطلاب (بحث + ترقيم صفحات) |
| GET | `/students/{id}` | طالب واحد |
| GET | `/students/options?q=` | بحث سريع (لنموذج إضافة الطالب للطابور) |
| POST | `/students` | إضافة طالب |
| PUT | `/students/{id}` | تعديل طالب |
| DELETE | `/students/{id}` | حذف طالب |
| POST | `/queue/tickets` | تسجيل طالب في الطابور وإصدار رقم |
| GET | `/queue/tickets?status=&date=&search=&page=&size=&sort=` | قائمة التذاكر (فلترة + ترتيب) |
| GET | `/queue/tickets/{id}` | تذكرة واحدة |
| GET | `/queue/current` | الطالب الذي يُخدم الآن (أو آخر من انتهى) |
| POST | `/queue/call-next` | نداء الطالب التالي |
| PATCH | `/queue/tickets/{id}/status` | تغيير حالة التذكرة |
| POST | `/queue/tickets/{id}/cancel` | إلغاء تذكرة (موظف مخوّل) |
| GET | `/dashboard/stats` | أرقام لوحة التحكم |

مثال:

```bash
TOKEN=$(curl -s -X POST http://localhost:8081/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"Admin@12345"}' | jq -r .token)

curl -s http://localhost:8081/api/dashboard/stats -H "Authorization: Bearer $TOKEN"
```

الأخطاء ترجع JSON موحد:

```json
{
  "timestamp": "2026-12-18T00:10:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "This student already has an active ticket (#3, in progress). ...",
  "path": "/api/queue/tickets",
  "fieldErrors": { "email": "Enter a valid email address" }
}
```

---

## 8) الاختبارات

```bash
cd backend
mvn test
```

14 اختبار تكاملي (Spring Boot + MockMvc) على قاعدة H2 ببروفايل `test` فقط، تغطي: تسجيل الدخول والرفض بدون توكن، CRUD الطلاب والبحث، منع التكرار، إصدار أرقام الطابور بالترتيب، منع تذكرتين لنفس الطالب، نداء التالي، الإكمال والإلغاء، والفلاتر وعدّادات اللوحة.

---

## 9) ملاحظات مهمة

- **لا توجد أي بيانات وهمية أو ثابتة في الكود**: كل شيء يُقرأ ويُكتب من قاعدة البيانات عبر الـAPI.
- **لا توجد بيانات اعتماد حقيقية في المشروع**: كل القيم الحساسة placeholders في ملفات الإعدادات، وتُقرأ من متغيرات البيئة.
- **يوم الطابور** = تاريخ اليوم في منطقة الخادم الزمنية. لو الخادم على UTC والمكتب في القاهرة، اضبط `TZ=Africa/Cairo` عند تشغيل الخلفية عشان ترقيم اليوم يبدأ صح.
- **الصور**: `docs/screenshots/` فيها شاشات الدخول واللوحة والطلاب والطابور والنماذج ونسخة الموبايل.
- **الأمان**: التوكن JWT صالح 8 ساعات افتراضياً (`JWT_EXPIRATION_MINUTES`)، كلمات السر BCrypt، وكل الـendpoints محمية ما عدا تسجيل الدخول.
