# Kết quả kiểm thử — fix/procurement-unit-md

Ngày: 09/11/2026 · Xếp chồng trên `fix/price-bank-export-unit-md` (MR !9)

## Lỗi

Bản in / báo cáo tra tên ĐVT của hàng hóa trong danh mục ĐVT riêng ebidding-md (`mdService.listUnit` → `/unit/get-all`),
trong khi Hàng hóa dịch vụ lưu `unitId` theo ĐVT dùng chung md → không tìm thấy → **ĐVT để trống** (Ngân hàng giá thì NPE, đã sửa ở !9).

| Bản in / báo cáo | Chỗ sửa | Hiển thị |
|---|---|---|
| Xuất Kế hoạch mua sắm | `ReportService.exportProcurementPlan` | tên ĐVT |
| Xuất Yêu cầu mua sắm | `ReportService.exportProcurementRequest` | tên ĐVT |
| Tờ trình phê duyệt gói thầu | `ReportService.exportBiddingPackageApproval` | mã ĐVT (giữ như cũ) |
| Xuất Giá chuẩn | `PriceStandardService` (xuất Excel) | tên ĐVT |
| Xuất Ngân hàng giá | `PriceBankService` | tên ĐVT (chuyển sang bean chung) |

## Sửa

- `UnitNames` (đổi tên từ `PriceBankUnitNames`, thêm `codeOf`): gộp ĐVT md dùng chung (md-sdk) + danh mục ebidding-md cũ;
  id không có → chuỗi rỗng.
- `UnitNameResolver` (bean mới): `forCompany(cid)` nạp hai nguồn — `mdService.listUnit` (tự bắt lỗi) và
  `UnitSharedService.getAllUnitInfoByCompany(cid, null, ENTITY_ACTIVE)` (md lỗi → cảnh báo, bỏ nguồn đó).
- `ReportService`, `PriceStandardService`, `PriceBankService` dùng `UnitNameResolver`.

## Kiểm chứng

| Hạng mục | Kết quả |
|---|---|
| `gradle build` (Gradle 8.14, JDK 21 — repo không có wrapper) | **BUILD SUCCESSFUL** |
| Test toàn repo | 29/29 đạt, 0 bỏ qua |
| `UnitNamesTest` | 4/4: tên + mã theo id md; dữ liệu cũ theo id ebidding; id không có / null → rỗng; phần tử null, thiếu id/tên, danh sách null |
| `UnitNameResolverTest` (Mockito) | 2/2: gộp hai nguồn đúng tham số md-sdk; md lỗi vẫn trả bảng tra từ danh mục cũ, không ném lỗi |
| Checkstyle / SpotBugs / ArchUnit | Repo chưa cấu hình |

Chưa kiểm được trên môi trường: beta-stavian chưa có kế hoạch / yêu cầu / gói thầu / giá chuẩn; cần deploy rồi in thử.
