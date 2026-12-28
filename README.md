<div align="center">

# 🎓 نظام إدارة الطلاب
## Student Management System

### 💜 نظام جامعي متكامل بـ Jakarta EE 💛

يدير **الطلاب 👨‍🎓 • الأقسام 🏛️ • الأساتذة 👨‍🏫 • المواد 📚 • التسجيلات 📝 • الدرجات 🏅 • المعدل التراكمي 📊 • التقارير 📈**

مع صلاحيات مختلفة ومحمية من جهة السيرفر للأدمن والموظف 🔐

> **A university Student Management System built with Jakarta EE** — students, departments, teachers, courses, enrollments, grades, weighted GPA and reports, with separate Admin and Employee roles.

<br>

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Jakarta EE](https://img.shields.io/badge/Jakarta_EE_10-581c87?style=for-the-badge&logo=jakartaee&logoColor=white)
![GlassFish](https://img.shields.io/badge/GlassFish_7-6b21a8?style=for-the-badge&logo=eclipse&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![NetBeans](https://img.shields.io/badge/NetBeans-1B6AC6?style=for-the-badge&logo=apachenetbeanside&logoColor=white)
![JPA](https://img.shields.io/badge/JPA-96660a?style=for-the-badge&logoColor=white)

<br>

![Students](https://img.shields.io/badge/👨‍🎓_Students-7e22ce?style=flat-square)
![Departments](https://img.shields.io/badge/🏛️_Departments-6b21a8?style=flat-square)
![Teachers](https://img.shields.io/badge/👨‍🏫_Teachers-581c87?style=flat-square)
![Courses](https://img.shields.io/badge/📚_Courses-d99a16?style=flat-square)
![GPA](https://img.shields.io/badge/📊_Weighted_GPA-96660a?style=flat-square)
![Reports](https://img.shields.io/badge/📈_Reports-7e22ce?style=flat-square)

</div>

---

## 👥 الفريق | Team

<div align="center">

| 👤 العضو | 🎯 الدور |
|:---:|:---:|
| **عبدالرحمن عيسى** | 🧭 منسق المشروع |
| **محمد الصبري** | 🗄️ تصميم قاعدة البيانات |
| **فادي جبار** | 🧩 حالات الاستخدام والمعمارية |

</div>

---

## 🛠️ التقنيات | Stack

| 🔧 التقنية | 📌 الاستخدام |
|---|---|
| ☕ **Java** | لغة البرمجة |
| 🚀 **Jakarta EE 10** | Servlets + EJB + JPA |
| 🐠 **GlassFish 7** | سيرفر التطبيق |
| 🐬 **MySQL** | قاعدة البيانات `student_management_db` |
| 💻 **NetBeans IDE** | بيئة التطوير والتشغيل |
| 🎨 **HTML + CSS** | الواجهات بملف `style.css` واحد، بدون مكتبات خارجية |

### 🏗️ المعمارية | Architecture

```mermaid
flowchart LR
    A["🌐 المتصفح<br/>Browser"] --> B["🛡️ AuthFilter<br/>الصلاحيات"]
    B --> C["🎨 JSP<br/>العرض"]
    C --> D["🎛️ Servlet<br/>الاستقبال والتوزيع"]
    D --> E["⚙️ ServiceBean<br/>@Stateless EJB"]
    E --> F["🗄️ JPA / EntityManager"]
    F --> G[("🐬 MySQL")]
    style A fill:#581c87,color:#fff,stroke:#f5c451,stroke-width:2px
    style B fill:#6b21a8,color:#fff,stroke:#f5c451,stroke-width:2px
    style C fill:#7e22ce,color:#fff,stroke:#f5c451,stroke-width:2px
    style D fill:#96660a,color:#fff,stroke:#581c87,stroke-width:2px
    style E fill:#d99a16,color:#fff,stroke:#581c87,stroke-width:2px
    style F fill:#6b21a8,color:#fff,stroke:#f5c451,stroke-width:2px
    style G fill:#581c87,color:#fff,stroke:#f5c451,stroke-width:2px
```

> 🧭 **قاعدة الطبقات:** الشكل في **JSP** 🎨 ← الاستقبال في **Servlet** 🎛️ ← المنطق وقاعدة البيانات في **Service** ⚙️ ← الجدول وعلاقاته في **Entity** 🗄️

---

## ✨ الوظائف | Features

| 🎯 الوحدة | ✨ ماذا تفعل؟ |
|---|---|
| 👨‍🎓 **الطلاب** | إضافة / تعديل / حذف / بحث / تفاصيل — وإضافة الطالب مع مواد قسمه في عملية واحدة |
| 🏛️ **الأقسام** | إدارة الأقسام وموادها، وعرض طلاب وأساتذة ومواد كل قسم |
| 👨‍🏫 **الأساتذة** | إدارة الأساتذة وربطهم بالأقسام والمواد |
| 📚 **المواد** | إدارة المواد: الاسم، الكود، الساعات، القسم، الأستاذ |
| 📝 **التسجيل** | تسجيل الطالب في مواد قسمه، منع التكرار، منع مواد قسم آخر |
| 🏅 **الدرجات** | إدخال الدرجة من 100، وحساب الحرف والنقاط تلقائيًا |
| 📊 **المعدل التراكمي GPA** | معدل موزون بالساعات: `Σ (النقاط × الساعات) / Σ الساعات` |
| 📈 **التقارير** | نتائج الطلاب، كشف الدرجات، تقارير المواد، أوائل الطلاب |
| 🔍 **البحث** | بحث موحّد «بأي شيء» في كل القوائم والتقارير |
| 🌙 **المظهر** | وضع داكن / فاتح يُحفظ في المتصفح، بهوية بنفسجية وذهبية 💜💛 |
| ⏳ **التقارير الخلفية** | تقرير ملخص يعمل في الخلفية `@Asynchronous` بدون انتظار الصفحة |

### 🏅 مقياس الدرجات | Grade Scale

<div align="center">

| الدرجة | الحرف | النقاط |
|:---:|:---:|:---:|
| 🟣 90 – 100 | **A** | 4.00 |
| 🟣 85 – 89 | **A−** | 3.70 |
| 🟡 80 – 84 | **B+** | 3.30 |
| 🟡 75 – 79 | **B** | 3.00 |
| 🟡 70 – 74 | **B−** | 2.70 |
| 🟠 65 – 69 | **C+** | 2.30 |
| 🟠 60 – 64 | **C** | 2.00 |
| 🔴 50 – 59 | **D** | 1.00 |
| ⚫ أقل من 50 | **F** | 0.00 |

</div>

---

## 🔐 الصلاحيات | Roles

> 🛡️ الصلاحيات مطبقة من جهة السيرفر بـ `AuthFilter`: الزائر يروح لصفحة الدخول، والدور الخاطئ يأخذ **403** — مش إخفاء أزرار فقط.

| 🎯 الوظيفة | 👑 Admin | 🧑‍💼 Employee |
|---|:---:|:---:|
| 👨‍🎓 الطلاب: عرض / بحث / إضافة / تعديل | ✅ | ✅ |
| 🗑️ حذف طالب | ✅ | ❌ |
| 🏛️ الأقسام: إضافة / حذف / إدارة مواد القسم | ✅ | ❌ |
| ✏️ تعديل اسم ووصف القسم | ✅ | ✅ |
| 👨‍🏫 الأساتذة: عرض / بحث / إضافة / تعديل | ✅ | ✅ |
| 🗑️ حذف أستاذ / مادة | ✅ | ❌ |
| 📚 المواد: عرض / بحث / إضافة / تعديل | ✅ | ✅ |
| 📝 تسجيل الطلاب في المواد | ✅ | ✅ |
| ✏️ تعديل / حذف التسجيل | ✅ | ❌ |
| 🏅 إضافة / تعديل الدرجات | ✅ | ✅ |
| 📊 نتائج الطلاب والمعدل وكشف الدرجات | ✅ | ✅ |
| 📈 تقارير المعدل العليا وأوائل الطلاب والتقرير الخلفي | ✅ | ❌ |
| 👥 إدارة حسابات المستخدمين | ✅ | ❌ |

---

## 🗂️ بنية المشروع | Structure

```text
StudentManagementSystem/                  🎓 EAR ‏(NetBeans Enterprise Application)
├── 📦 StudentManagementSystem-ejb/       ⚙️ EJB: الخدمات + كيانات JPA
│   └── src/java/com/studentmanagement/
│       ├── 🗄️ entities/                  User, Department, Student, Teacher,
│       │                                Course, Enrollment, Grade
│       └── ⚙️ services/                  Student / Department / Teacher / Course /
│                                        Enrollment / Grade / Report / User /
│                                        BackgroundReport
├── 🌐 StudentManagementSystem-war/       🎛️ WAR: السيرفليتات + صفحات JSP + CSS
│   └── web/
│       ├── 🔑 login.jsp
│       ├── 🎨 assets/css/style.css
│       └── 👑 WEB-INF/admin/   🧑‍💼 WEB-INF/employee/
├── 🐬 database/issa_3_a6bs.sql           سكربت قاعدة البيانات ‏(7 جداول + مستخدمين)
├── 📄 src/conf/MANIFEST.MF
└── 🛠️ nbproject/  build.xml
```

### 🗄️ قاعدة البيانات | Database

<div align="center">

![Tables](https://img.shields.io/badge/🗄️_Tables-7-581c87?style=for-the-badge)
![Entities](https://img.shields.io/badge/🧩_JPA_Entities-7-6b21a8?style=for-the-badge)
![Services](https://img.shields.io/badge/⚙️_EJB_Services-9-d99a16?style=for-the-badge)
![Roles](https://img.shields.io/badge/🔐_Roles-Admin_%7C_Employee-96660a?style=for-the-badge)

</div>

`Users` 👥 • `Departments` 🏛️ • `Students` 👨‍🎓 • `Teachers` 👨‍🏫 • `Courses` 📚 • `Enrollments` 📝 • `Grades` 🏅

---

## ▶️ التشغيل | Run

1. 🐬 أنشئ قاعدة البيانات من السكربت:

   ```sql
   -- في MySQL نفّذ الملف database/issa_3_a6bs.sql
   -- ينشئ قاعدة student_management_db مع 7 جداول ومستخدمين تجريبيين
   ```

2. 🐠 في GlassFish أنشئ **JDBC Connection Pool** و **JDBC Resource** بالاسم `jdbc/StudentManagementDB` يشير إلى قاعدة MySQL.
3. 💻 افتح المشروع في NetBeans ← **Clean and Build** ← **Run**.
4. 🌐 عند النشر اليدوي يكون سياق التطبيق `/StudentManagementSystem-war`
   مثال: `/StudentManagementSystem-war/login.jsp`

---

## 🔑 حسابات تجريبية | Demo Accounts

<div align="center">

| 👤 المستخدم | 🔒 كلمة المرور | 🎭 الدور |
|:---:|:---:|:---:|
| `admin` | `Admin@123` | 👑 Admin |
| `employee` | `Employee@123` | 🧑‍💼 Employee |

</div>

---

## 📌 ملاحظات | Notes

> [!NOTE]
> 🏛️ لا يمكن حذف قسم مرتبط بطلاب / أساتذة / مواد، وتظهر رسالة واضحة بعدد المرتبطين.

> [!WARNING]
> 👨‍🎓 حذف طالب يحذف درجات تسجيلاته ثم تسجيلاته ثم الطالب نفسه، في عملية واحدة.

- 🔢 ترتيب إدخال البيانات بعد تفريغ الجداول: قسم 🏛️ ← أستاذ 👨‍🏫 ← مادة 📚 ← طالب 👨‍🎓
- 🚫 لا تعدّل ملف قاعدة البيانات `database/issa_3_a6bs.sql` ولا رابط `jdbc/StudentManagementDB`.

---

<div align="center">

### 💜 صُنع بهوية بنفسجية وذهبية 💛

![issa](https://img.shields.io/badge/%3E__issa-581c87?style=for-the-badge&logo=github&logoColor=f5c451)

**© issa** 🎓

</div>
