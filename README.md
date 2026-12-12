# نظام إدارة الطلاب | Student Management System

نظام إدارة طلاب جامعي مبني بـ Jakarta EE — يدير الطلاب والأقسام والأساتذة والمواد والتسجيلات والدرجات والمعدل التراكمي والتقارير، مع صلاحيات مختلفة للأدمن والموظف.

> **A university Student Management System built with Jakarta EE** — students, departments, teachers, courses, enrollments, grades, GPA and reports, with separate Admin and Employee roles.

## الفريق | Team

- **عبدالرحمن عيسى** — منسق المشروع
- **محمد الصبري** — تصميم قاعدة البيانات
- **فادي جبار** — حالات الاستخدام والمعمارية

## التقنيات | Stack

- Java + Jakarta EE (Servlets, EJB, JPA)
- MySQL — قاعدة البيانات `student_management_db`
- NetBeans IDE 2024 — بيئة التطوير
- GlassFish 7 — سيرفر التطبيق (يعمل أيضًا على Payara بدون تغيير)
- معمارية متعددة الطبقات: Presentation ‏(JSP) ← Controller ‏(Servlet) ← Business ‏(EJB) ← Persistence ‏(JPA) ← MySQL

## الوظائف | Features

- **الطلاب**: إضافة / تعديل / حذف / بحث / تفاصيل — وإضافة الطالب مع مواده في مكان واحد
- **الأقسام**: إدارة كاملة + عرض طلاب وأساتذة كل قسم
- **الأساتذة**: إدارة كاملة وربطهم بالأقسام والمواد
- **المواد**: إدارة كاملة (اسم، كود، ساعات، قسم، أستاذ)
- **التسجيل**: تسجيل طالب في مادة، منع التكرار، تعديل / نقل التسجيل
- **الدرجات**: إدخال درجات كل مواد الطالب مرة واحدة، وحساب الحرف والنقاط تلقائيًا
- **المعدل التراكمي GPA**: ‏`Σ (النقاط × الساعات) / Σ الساعات` — مقياس مفصّل (A=4.0, A−=3.7, B+=3.3, B=3.0, B−=2.7, C+=2.3, C=2.0, D=1.0, F=0)
- **التقارير**: نتائج الطلاب، كشف الدرجات، أوائل الطلاب، تقارير المواد
- **بحث** في كل القوائم، و**وضع داكن / فاتح** يُحفظ في المتصفح، وتصميم داكن خيالي

## الصلاحيات | Roles

| الوظيفة | Admin | Employee |
|---|---|---|
| إدارة الطلاب / الأقسام / الأساتذة / المواد | ✓ | عرض فقط |
| تسجيل الطلاب في المواد | ✓ | ✓ |
| إضافة / تعديل الدرجات | ✓ | ✓ |
| حذف الدرجات / التسجيلات | ✓ | ✗ |
| إدارة المستخدمين | ✓ | ✗ |
| عرض النتائج والمعدل والتقارير | ✓ | ✓ (التقارير الأكاديمية) |

## بنية المشروع | Structure

```
StudentManagementSystem/             EAR ‏(NetBeans Enterprise Application)
├── StudentManagementSystem-ejb/     EJB: الخدمات + كيانات JPA
│   └── src/java/com/studentmanagement/
│       ├── entities/                ‏(User, Department, Student, Teacher, Course, Enrollment, Grade)
│       └── services/                ‏(Student/Department/Teacher/Course/Enrollment/Grade/Report/User)
├── StudentManagementSystem-war/     WAR: السيرفليتات + صفحات JSP + CSS
│   └── web/
│       ├── login.jsp
│       ├── assets/css/style.css
│       └── WEB-INF/admin/  WEB-INF/employee/
├── database/issa_3_a6bs.sql         سكربت قاعدة البيانات (7 جداول + مستخدمين)
├── src/conf/MANIFEST.MF
└── nbproject/  build.xml
```

## التشغيل | Run

1. أنشئ قاعدة البيانات من السكربت:
   ```sql
   -- في MySQL نفّذ الملف database/issa_3_a6bs.sql
   -- ينشئ قاعدة student_management_db مع 7 جداول ومستخدمين تجريبيين
   ```
2. في GlassFish أنشئ JDBC Connection Pool و JDBC Resource بالاسم `jdbc/StudentManagementDB` يشير إلى قاعدة MySQL.
3. افتح المشروع في NetBeans ← **Clean and Build** ← **Run**.
4. عند النشر اليدوي يكون سياق التطبيق `/StudentManagementSystem-war` (مثال: `/StudentManagementSystem-war/login.jsp`).

## حسابات تجريبية | Demo accounts

| المستخدم | كلمة المرور | الدور |
|---|---|---|
| admin | Admin@123 | Admin |
| employee | Employee@123 | Employee |

## ملاحظات

- لا يمكن حذف قسم مرتبط بطلاب / أساتذة / مواد قبل حذف المرتبطين به أولًا.
- حذف طالب يحذف تسجيلاته ودرجاته معه.
- ترتيب إدخال البيانات بعد تفريغ الجداول: قسم ← أستاذ ← مادة ← طالب.
- لا تعدّل ملف قاعدة البيانات `database/issa_3_a6bs.sql` ولا رابط `jdbc/StudentManagementDB`.

---
© issa
