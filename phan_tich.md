# Báo cáo Phân tích Tác động của các loại Độ phủ Mã nguồn (Code Coverage)

## 1. Tại sao Line Coverage cao (90%) nhưng hệ thống vẫn tiềm ẩn nhiều bug logic?

Chỉ số Line Coverage (Độ phủ dòng) đạt 90% là một con số rất ấn tượng về mặt thống kê, nhưng nó không đồng nghĩa với việc 90% các kịch bản nghiệp vụ đã an toàn. Hệ thống vẫn có thể lọt nhiều lỗi logic vì những lý do sau:

* **Bản chất của Line Coverage:** Chỉ số này chỉ đo lường việc một dòng code có được chạy qua ít nhất một lần trong suốt quá trình test hay không. Nó hoàn toàn "mù quáng" trước kết quả đầu ra đúng hay sai của logic và không quan tâm đến các tổ hợp điều kiện khác nhau.
* **Bỏ sót các nhánh phủ định (False branches):** Khi một câu lệnh `if` không có nhánh `else`, bộ test chỉ cần thỏa mãn điều kiện `true` là dòng code bên trong `if` đã được tính độ phủ, nhưng kịch bản khi điều kiện trả về `false` sẽ bị bỏ qua hoàn toàn.
* **Không kiểm thử giá trị biên (Boundary Values):** Việc chạy qua dòng mã chứa điều kiện `if (amount > 1000)` không có nghĩa là bộ test đã kiểm tra kỹ lưỡng các giá trị nhạy cảm như đúng `1000`, sát `999` hoặc `1001`.
* **Bẫy Assertions rỗng:** Line Coverage tăng lên khi code được kích hoạt, ngay cả khi hàm test đó không hề viết các câu lệnh kiểm tra kết quả đầu ra (`assert` / `assertThat`). Code chạy qua, dòng đó xanh, nhưng logic sai vẫn không bị phát hiện.

---

## 2. Phân biệt Line Coverage và Branch Coverage

| Tiêu chí so sánh | Line Coverage (Độ phủ dòng) | Branch Coverage (Độ phủ nhánh) |
| :--- | :--- | :--- |
| **Định nghĩa** | Tỷ lệ phần trăm các dòng mã nguồn được thực thi bởi bộ kiểm thử. | Tỷ lệ phần trăm các nhánh quyết định (đúng/sai) trong cấu trúc điều khiển được thực thi. |
| **Trọng tâm kiểm tra** | Tập trung vào số lượng dòng code viết ra được chạy qua. | Tập trung vào các con đường/luồng đi của tư duy logic (`true` hoặc `false`). |
| **Độ tin cậy** | Thấp hơn. Dễ dàng đạt số điểm cao bằng các bài test sơ sài. | Cao hơn. Phản ánh chính xác hơn độ bao phủ các kịch bản nghiệp vụ thực tế. |
| **Xử lý cấu trúc ẩn** | Bỏ qua các nhánh rẽ không tường minh (ví dụ câu lệnh `if` khuyết `else`). | Bắt buộc phải bao phủ cả 2 trạng thái `true` và `false` của mọi biểu thức điều kiện. |

### Tại sao việc theo dõi Branch Coverage lại quan trọng hơn?
Trong dự án "Hệ thống Quản lý Đơn hàng", các quy tắc nghiệp vụ thường lồng ghép rất nhiều điều kiện (Hội viên Vip, ngày khuyến mãi, tổng giá trị đơn hàng, trạng thái kho...). Khách hàng gặp lỗi ở môi trường staging phần lớn rơi vào các "nhánh mồ côi" – tức là các tổ hợp điều kiện mà lập trình viên chưa từng tạo dữ liệu giả lập (Mock) để chạy thử. Theo dõi Branch Coverage giúp QA ép buộc bộ test phải đi qua mọi ngóc ngách của luồng dữ liệu, triệt tiêu các nhánh chết hoặc nhánh lỗi trước khi deploy.

---

## 3. Ví dụ minh họa (Line Coverage cao nhưng Branch Coverage thấp)

### Ví dụ 1: Câu lệnh điều kiện khuyết nhánh `else` (Java)

```java
public double calculateDiscount(double totalAmount, boolean isVip) {
    double discount = 0;
    if (totalAmount > 100 && isVip) { // Dòng 3
        discount = 0.2;               // Dòng 4
    }
    return totalAmount * discount;    // Dòng 6
}