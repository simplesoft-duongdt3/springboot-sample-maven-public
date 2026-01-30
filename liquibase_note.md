# Liquibase note

### 1. Cấu trúc thư mục đề xuất

Bạn nên tổ chức thư mục sao cho rạch ròi giữa **Logic quản lý (XML/YAML)** và **Câu lệnh thực thi (SQL)**.

```text
src/main/resources/db/changelog/
├── db.changelog-master.xml           <-- File tổng (Master)
├── features/                         <-- Chứa các file config con theo tính năng
│   ├── auth-service.xml
│   └── inventory-service.xml
└── sql/                              <-- Chứa các file SQL thuần túy
    ├── auth/
    │   ├── 20260130_1350-create-users.sql
    │   ├── 20260130_1835-add-role-column.sql
    │   ├── 20260130_1900-create-proc.sql  <-- File chính
    │   └── 20260130_1900-rollback-proc.sql <-- File rollback
    └── inventory/
        └── 20260130_1400-create-products.sql

```

---

### 2. Hiện thực hóa các file cấu hình

#### Bước 1: File Master (`db.changelog-master.xml`)

File này đóng vai trò là "mục lục". Thứ tự `include` ở đây chính là thứ tự chạy dưới Database.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<databaseChangeLog
    xmlns="http://www.liquibase.org/xml/ns/dbchangelog"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="http://www.liquibase.org/xml/ns/dbchangelog
    http://www.liquibase.org/xml/ns/dbchangelog/dbchangelog-4.3.xsd">

    <include file="db/changelog/features/auth-service.xml"/>
    <include file="db/changelog/features/inventory-service.xml"/>

</databaseChangeLog>

```

#### Bước 2: File Config con (`features/auth-service.xml`)

File này quản lý các changeset của một tính năng cụ thể. Mỗi changeset sẽ trỏ đến một file SQL bên ngoài.
Lưu ý phần `<rollback>` sử dụng câu lệnh SQL trực tiếp cho các trường hợp phức tạp hoặc không tự động đảo ngược được.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<databaseChangeLog ...>

    <!-- Case 1: Tạo bảng (Rollback tự động hoặc manual drop) -->
    <changeSet id="20260130_1350-create-users" author="dev_a">
        <preConditions onFail="MARK_RAN">
            <not><tableExists tableName="users"/></not>
        </preConditions>
        <sqlFile path="../sql/auth/20260130_1350-create-users.sql" 
                 relativeToChangelogFile="true"
                 encoding="UTF-8"/>
        <rollback>
            <dropTable tableName="users"/>
        </rollback>
    </changeSet>

    <!-- Case 2: Alter Table (Rollback bằng SQL đảo ngược) -->
    <changeSet id="20260130_1835-add-role-column" author="dev_a">
        <sqlFile path="../sql/auth/20260130_1835-add-role-column.sql" 
                 relativeToChangelogFile="true"
                 encoding="UTF-8"/>
        <rollback>
            <!-- Câu lệnh SQL rollback tương ứng: Xóa column vừa thêm -->
            <sql>
                ALTER TABLE users DROP COLUMN role;
            </sql>
        </rollback>
    </changeSet>

    <!-- Case 3: Rollback bằng file SQL riêng (Khuyên dùng cho script dài/phức tạp) -->
    <changeSet id="20260130_1900-create-proc" author="dev_a">
        <sqlFile path="../sql/auth/20260130_1900-create-proc.sql" 
                 relativeToChangelogFile="true"
                 encoding="UTF-8"/>
        <rollback>
            <sqlFile path="../sql/auth/20260130_1900-rollback-proc.sql" 
                     relativeToChangelogFile="true"
                     encoding="UTF-8"/>
        </rollback>
    </changeSet>

</databaseChangeLog>

```

#### Bước 3: File SQL thuần (`sql/auth/20260130_1350-create-users.sql`)

Lúc này, file SQL chỉ chứa code Postgres thuần túy, cực kỳ dễ đọc và format.

```sql
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

```

---

### 3. Tại sao chiến lược này lại "ổn"?

| Ưu điểm | Giải thích |
| --- | --- |
| **Review Code dễ dàng** | Khi Review PR, bạn chỉ cần nhìn vào file `.sql`. Không bị rối bởi các thẻ XML. |
| **Tránh Conflict Master** | Dev A sửa `auth-service.xml`, Dev B sửa `inventory-service.xml`. File `master` chỉ bị conflict 1 dòng khi cả hai cùng đăng ký file mới. |
| **Tận dụng SQL Tooling** | Bạn có thể copy nội dung file SQL chạy trực tiếp trên DBeaver/pgAdmin để debug trước khi commit. |
| **Kiểm soát Rollback** | Việc tách file XML con cho phép bạn định nghĩa các khối `<rollback>` rõ ràng cho từng file SQL. |

---

### 4. Lưu ý quan trọng để tăng năng suất cho Team

1. **Sử dụng tham số `relativeToChangelogFile="true"**`: Đây là "chìa khóa" để khi bạn chạy project trên máy Local, Server hay Docker, Liquibase luôn tìm thấy file SQL mà không bị lỗi `FilePathNotFound`.
2. **Nguyên tắc "Một chiều"**: Một khi file SQL đã được merge vào nhánh chính và chạy trên môi trường chung, **cấm tuyệt đối** sửa nội dung file đó. Nếu muốn thay đổi (ví dụ thêm cột), hãy tạo một file SQL mới.
3. **Naming Convention cho SQL**: Hãy bắt đầu bằng ngày tháng, giờ phút (ví dụ `20260130_1350-xxx.sql`). Điều này giúp các file trong thư mục tự động sắp xếp theo thứ tự thời gian, giúp team dễ theo dõi lịch sử thay đổi schema.

---

### 5. Quản lý Dependencies giữa các ChangeSet

Liquibase chạy tuan tự từ trên xuống dưới theo thứ tự khai báo trong file Master. Tuy nhiên, nếu bạn muốn **đảm bảo chắc chắn** ChangeSet B chỉ chạy sau khi ChangeSet A đã hoàn thành (ví dụ: tạo bảng User xong mới được Add Foreign Key), bạn có thể dùng `preConditions`.

```xml
<changeSet id="20260130_1030-add-assignee-to-todo" author="dev_c">
    <preConditions onFail="HALT">
        <!-- Ràng buộc: ChangeSet tạo bảng User phải chạy xong rồi -->
        <changeSetExecuted id="20260130_1000-create-users" author="dev_b" changeLogFile="db/changelog/features/auth-service.xml"/>
    </preConditions>
    
    <sqlFile path="../sql/todo/20260130_1030-add-assignee-to-todo.sql" relativeToChangelogFile="true"/>
    <!-- ... -->
</changeSet>
```

**Lưu ý:** Thường thì việc sắp xếp thứ tự `include` trong `db.changelog-master.xml` là đủ. Chỉ dùng `changeSetExecuted` khi cấu trúc quá phức tạp hoặc muốn ràng buộc chặt chẽ.