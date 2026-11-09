# Kết quả kiểm thử — fix/price-bank-export-unit-md

Ngày: 09/11/2026 · API: `POST /eprocure/ebidding-v2/price-bank/report?type=excel` (nút **Xuất excel** màn Ngân hàng giá)

## Lỗi

Trên beta-stavian, Xuất excel Ngân hàng giá trả **400** `{"code":"4005","message":"Cannot invoke \"com.xdp.dto.UnitDto.getUnitName()\" because \"unit\" is null"}`.

**Nguyên nhân:** `PriceBankService` tra tên ĐVT của hàng hóa trong danh mục ĐVT riêng ebidding-md (`/unit/get-all`, id
UUID), trong khi Hàng hóa dịch vụ lưu `unitId` theo danh mục ĐVT dùng chung md (id số). `unitMap.get(...)` trả `null`
rồi gọi `getUnitName()` → NullPointerException, cả báo cáo hỏng.

## Sửa

- `PriceBankUnitNames` (mới): gộp tên ĐVT từ md-sdk `UnitSharedService.getAllUnitInfoByCompany` (id số → `String`)
  và danh mục ĐVT ebidding-md (dữ liệu cũ); id không có → chuỗi rỗng, không lỗi.
- `PriceBankService` báo cáo dùng `PriceBankUnitNames`; md lỗi thì ghi cảnh báo, cột ĐVT để trống, báo cáo vẫn xuất.
- `UnitSharedService` đã là bean dùng ở `InvoiceService`, `ProcurementRequestService`, `PurchaseOrderErpSyncService`;
  chữ ký xác minh trên jar `md-sdk 4.0.5` (đúng `mdSdkVersion`).

Lỗi cùng gốc ở giao diện (thêm/sửa Lịch sử giá không nạp được ĐVT) sửa ở ui-ebidding nhánh `fix/price-bank-unit-md`.

## Kiểm chứng

| Hạng mục | Kết quả |
|---|---|
| `gradle build` (Gradle 8.14, JDK 21 — repo không có wrapper) | **BUILD SUCCESSFUL** |
| Test toàn repo | 27/27 đạt, 0 bỏ qua |
| `PriceBankUnitNamesTest` (mới) | 4/4 đạt: tên theo id md; dữ liệu cũ theo id ebidding; id không có / null → rỗng (ca gây NPE trước đây); phần tử null, thiếu tên, danh sách null |
| Checkstyle / SpotBugs / ArchUnit | Repo chưa cấu hình |

Chưa kiểm được trên môi trường: cần deploy bản mới lên beta rồi bấm lại **Xuất excel** (hiện trả 400 như trên).
