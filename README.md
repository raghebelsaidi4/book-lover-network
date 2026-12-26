# شبكة محبّي الكتب (Book Lover Network)

واجهة خلفية REST مبنية باستخدام Spring Boot لمشاركة الكتب بين القرّاء. تتيح للمستخدم إنشاء حساب وتسجيل الدخول، إضافة الكتب وإدارتها، إتاحتها للاستعارة، متابعة طلبات الاستعارة والإرجاع، وكتابة تقييمات وتعليقات على الكتب.

> هذا المستودع يحتوي على **الخلفية (Backend API)** والبنية المحلية اللازمة لتشغيلها، ولا يتضمن تطبيق واجهة أمامية.

## المحتويات

- [الخصائص](#الخصائص)
- [التقنيات](#التقنيات)
- [المتطلبات](#المتطلبات)
- [تشغيل المشروع محلياً](#تشغيل-المشروع-محلياً)
- [الإعدادات والخدمات](#الإعدادات-والخدمات)
- [واجهة API](#واجهة-api)
- [أمثلة الاستخدام](#أمثلة-الاستخدام)
- [الاختبارات](#الاختبارات)
- [بنية المشروع](#بنية-المشروع)
- [الأمان](#الأمان)

## الخصائص

- إنشاء حساب مستخدم، تفعيل الحساب عبر البريد الإلكتروني، وتسجيل الدخول باستخدام JWT.
- إضافة الكتب وقراءة تفاصيلها وإدارة حالتها (مؤرشف/قابل للمشاركة).
- استعراض الكتب المتاحة للمشاركة مع ترقيم النتائج إلى صفحات.
- استعارة كتاب وإرسال طلب إرجاعه، ثم اعتماد الإرجاع من مالك الكتاب.
- عرض الكتب التي أضافها المستخدم والكتب المستعارة والمرتجعة.
- رفع صورة غلاف للكتاب.
- إضافة تقييم وتعليق، وعرض تقييمات كتاب معيّن.
- PostgreSQL لتخزين البيانات، وLiquibase لإدارة تغييرات مخطط قاعدة البيانات.
- Redis للتخزين المؤقت، وSpring Security مع JWT لحماية نقاط النهاية.
- واجهة توثيق OpenAPI/Swagger، ونقاط مراقبة Actuator، وخدمات محلية للبريد والمراقبة مع Docker Compose.

## التقنيات

- Java 17
- Spring Boot وSpring Web MVC
- Spring Security وJSON Web Token (JWT)
- Spring Data JPA وHibernate
- PostgreSQL وLiquibase
- Redis
- Spring Mail وThymeleaf
- Springdoc OpenAPI / Swagger UI
- Docker Compose، Prometheus، Grafana، وRedis Exporter
- Maven Wrapper للاعتماد على Maven المرفق بالمشروع

## المتطلبات

- JDK 17 أو أحدث.
- Docker مع Docker Compose لتشغيل PostgreSQL وRedis وبقية الخدمات المحلية.
- Git لاستنساخ المستودع.

## تشغيل المشروع محلياً

1. استنسخ المستودع وانتقل إلى مجلد التطبيق:

   ```bash
   git clone https://github.com/raghebelsaidi4/book-lover-network.git
   cd book-lover-network/book-lover-network-api
   ```

2. شغّل الخدمات المساندة المحددة في ملف Compose:

   ```bash
   docker compose up -d
   ```

   هذا الأمر يشغّل قواعد البيانات وخدمات البريد والمراقبة؛ **لا يشغّل تطبيق Spring Boot نفسه**.

3. شغّل اختبارات Maven (اختياري):

   ```bash
   ./mvnw test
   ```

4. شغّل واجهة API:

   ```bash
   ./mvnw spring-boot:run
   ```

   سيبدأ التطبيق افتراضياً على `http://localhost:8088`، وقاعدة المسارات هي `/api/v1`.

لإيقاف الخدمات المحلية:

```bash
docker compose down
```

ولإيقافها مع حذف بيانات الحاويات المخزنة في volumes (مثل قاعدة البيانات وRedis):

```bash
docker compose down -v
```

> الأمر الأخير يحذف البيانات المحلية المحفوظة؛ استخدمه فقط عندما تريد إعادة تهيئة بيئة التطوير.

## الإعدادات والخدمات

إعدادات Spring موجودة في `book-lover-network-api/src/main/resources/application.yaml` و`application-dev.yml`، وخدمات التطوير في `book-lover-network-api/docker-compose.yml`.

| الخدمة | العنوان المحلي | الاستخدام |
| --- | --- | --- |
| REST API | `http://localhost:8088/api/v1` | مسارات التطبيق |
| PostgreSQL | `localhost:5433` | قاعدة بيانات `book_lover_network` |
| Redis | `localhost:6380` | التخزين المؤقت |
| MailDev UI | `http://localhost:1080` | مشاهدة رسائل التفعيل محلياً |
| SMTP الخاص بـ MailDev | `localhost:1025` | استقبال رسائل التطبيق محلياً |
| Prometheus | `http://localhost:9090` | واجهة Prometheus المحلية |
| Grafana | `http://localhost:3000` | لوحات المراقبة المحلية |
| Redis Exporter | `localhost:9121` | مقاييس Redis |

يرسل التسجيل رسالة تفعيل إلى خدمة البريد المحلية؛ افتح MailDev UI لمعاينة الرسالة. مسار التفعيل في الخلفية هو `GET /api/v1/auth/activate-account?token=...`. عنوان واجهة التفعيل الأمامية مهيأ محلياً على المنفذ `4200`، لكن الواجهة الأمامية نفسها ليست ضمن هذا المستودع.

يدير Liquibase مخطط قاعدة البيانات عند بدء التطبيق. الحد الأقصى المهيأ لملف الطلب وملف الرفع هو 5 ميغابايت.

## واجهة API

تتطلب مسارات التطبيق رمز JWT في ترويسة `Authorization`، باستثناء مسارات المصادقة والتوثيق المسموح بها دون تسجيل دخول. احصل على الرمز عبر `/auth/authenticate` ثم أرسله بهذا الشكل:

```http
Authorization: Bearer <JWT_TOKEN>
```

جميع المسارات أدناه مسبوقة بـ `http://localhost:8088/api/v1`.

### الحساب والمصادقة

| الطريقة | المسار | الوصف |
| --- | --- | --- |
| `POST` | `/auth/register` | إنشاء حساب وإرسال رسالة التفعيل |
| `POST` | `/auth/authenticate` | تسجيل الدخول واستلام JWT |
| `GET` | `/auth/activate-account?token={token}` | تفعيل الحساب باستخدام الرمز المرسل بالبريد |

### الكتب والاستعارة

| الطريقة | المسار | الوصف |
| --- | --- | --- |
| `POST` | `/books` | إضافة كتاب للمستخدم الحالي |
| `GET` | `/books` | عرض الكتب القابلة للمشاركة (مع pagination) |
| `GET` | `/books/{book-id}` | عرض كتاب حسب المعرّف |
| `GET` | `/books/owner` | عرض كتب المستخدم الحالي |
| `GET` | `/books/borrowed` | عرض الكتب التي استعارها المستخدم |
| `GET` | `/books/returned` | عرض الكتب المرتجعة |
| `PATCH` | `/books/shareable/{book-id}` | تبديل حالة قابلية مشاركة الكتاب |
| `PATCH` | `/books/archived/{book-id}` | تبديل حالة أرشفة الكتاب |
| `POST` | `/books/borrow/{book-id}` | استعارة كتاب متاح |
| `PATCH` | `/books/borrow/return/{book-id}` | تسجيل طلب إرجاع الكتاب |
| `PATCH` | `/books/borrow/return/approve/{book-id}` | اعتماد مالك الكتاب لعملية الإرجاع |
| `POST` | `/books/cover/{book-id}` | رفع غلاف بصيغة `multipart/form-data`، بحقل `file` |

تقبل مسارات الكتب `/books` و`/books/owner` و`/books/borrowed` و`/books/returned` معاملي الصفحة `page` (افتراضياً `0`) وحجم الصفحة `size` (افتراضياً `10`).

### التقييمات والتعليقات

| الطريقة | المسار | الوصف |
| --- | --- | --- |
| `POST` | `/feedbacks` | إضافة تقييم وتعليق لكتاب |
| `GET` | `/feedbacks/book/{book-id}` | عرض تقييمات كتاب (مع pagination) |

يجب أن يكون التقييم بين 1 و5. يقبل مسار عرض التقييمات `page` (افتراضياً `0`) و`size` (افتراضياً `10`، وبحد أقصى 50).

### التوثيق والصحة

- Swagger UI: `http://localhost:8088/api/v1/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8088/api/v1/v3/api-docs`
- Actuator health: `http://localhost:8088/api/v1/actuator/health`

### نموذج بيانات الكتاب

```json
{
  "title": "عنوان الكتاب",
  "authorName": "اسم المؤلف",
  "isbn": "9780000000000",
  "synopsis": "نبذة عن الكتاب",
  "shareable": true
}
```

### نموذج بيانات التقييم

```json
{
  "note": 5,
  "comment": "كتاب ممتع ومفيد.",
  "bookId": 1
}
```

## أمثلة الاستخدام

تسجيل مستخدم جديد:

```bash
curl -X POST http://localhost:8088/api/v1/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"firstname":"Reader","lastname":"Example","email":"reader@example.com","password":"ChangeThisPassword123!","dateOfBirth":"2000-05-15"}'
```

تسجيل الدخول واستلام الرمز:

```bash
curl -X POST http://localhost:8088/api/v1/auth/authenticate \
  -H 'Content-Type: application/json' \
  -d '{"email":"reader@example.com","password":"ChangeThisPassword123!"}'
```

بعد التفعيل، أرسل قيمة `token` الناتجة من تسجيل الدخول مع طلب محمي. مثال إضافة كتاب:

```bash
curl -X POST http://localhost:8088/api/v1/books \
  -H 'Authorization: Bearer <JWT_TOKEN>' \
  -H 'Content-Type: application/json' \
  -d '{"title":"عنوان الكتاب","authorName":"اسم المؤلف","isbn":"9780000000000","synopsis":"نبذة عن الكتاب","shareable":true}'
```

## الاختبارات

لتشغيل اختبارات الوحدة والتكامل الموجودة في المشروع:

```bash
cd book-lover-network-api
./mvnw test
```

لبناء الحزمة:

```bash
./mvnw clean package
```

## بنية المشروع

```text
.
├── .github/workflows/                 # إعدادات GitHub Actions
├── book-lover-network-api/
│   ├── src/main/java/com/ragheb/book/ # وحدات التطبيق (مصادقة، كتب، تقييمات، أمن...)
│   ├── src/main/resources/
│   │   ├── db/changelog/               # تغييرات مخطط Liquibase
│   │   ├── templates/                  # قوالب البريد
│   │   ├── application.yaml            # الإعداد العام
│   │   └── application-dev.yml         # إعداد التطوير المحلي
│   ├── src/test/                      # الاختبارات
│   ├── book endpoints/                # أمثلة طلبات HTTP للكتب
│   ├── feedback endpoints/            # أمثلة طلبات HTTP للتقييمات
│   ├── register & authenticate endpoints/ # أمثلة طلبات المصادقة
│   ├── monitoring/                    # إعداد Prometheus
│   ├── docker-compose.yml              # الخدمات المحلية
│   └── pom.xml                         # اعتماديات Maven وإعداد البناء
├── Dockerfile
└── README.md
```

## الأمان

إعدادات المشروع وملف Docker Compose موجهة للتطوير المحلي. لا تستخدم بيانات الاعتماد أو مفاتيح JWT المحلية في بيئة حقيقية. قبل النشر، استبدل الأسرار وأعد ضبط البريد وقاعدة البيانات والمفاتيح من خلال إعدادات آمنة خارج المستودع، وفعّل HTTPS، ولا ترفع ملفات `.env` أو الرموز أو كلمات المرور إلى Git.
