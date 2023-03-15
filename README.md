## Hướng dẫn sử dụng

Template mẫu cho một project Backend của XDP

Để thiết lập Heml3 trên Rancher, cần include thư mục heml3 vào dự án, đồng thời lưu ý đổi thông tin một số keywokd của các file nằm ngoài thư mục template như sau:

***Replace toàn bộ project theo keyword***

![An old rock in the desert](https://gitlab.xdp.vn/xdp/xdp-template/template-service/-/raw/main/guide/_replace.png)

> - ebidding => Tên namespace trên Rancher được cấp bởi DevOps, ví dụ (erp)
> - ebidding-bsr-service => tên service (lưu ý sẽ phải trùng với app_name khi build ra image trên gitlab-ci pattern tên là ###-###-service )
> - Đấu thầu điện tử BSR => mô tả (ui for erp)
> - ebidding-bsr-service => Topic đặt lịch trên hệ thống core (có thể không sử dụng)
> - "1.0.0" => version lựa chọn mặc định khi bật ứng dụng (ví dụ: "1.0.0", "qas-1.0.0", "prod-1.0.0" ...)
> - ["1.0.0", "1.0.1", "1.0.2"] => danh sách version hiện hữu trên registry (ví dụ: ["1.0.0", "1.0.1", "1.0.2"] ...)
> - ebidding_bsr_service => Schema của database (đặt theo chuẩn ###_###)
> - 172.16.101.39 => IP Host của database
> - 5432 => Port của database
> - xdp => Username trên database
> - gjEyCJRruMz28kw96OWXy5JBN9pOROXT => Password trên database
> - 172.16.101.36 => IP Host của Redis
> - 6379 => Port của Redis
> - 172.16.101.36:9092 => Đường dẫn của Kafka
> - 172.16.101.36:9092 => Đường dẫn của Zookeeper

```
	LƯU Ý KHÔNG SỬA:
	Sử dụng file application trong project heml3, KHÔNG SỬA một số keyword
		- DB_HOST
		- DB_URL
		- DB_USERNAME
		- DB_PASSWORD
		- KAFKA_URL
		- REDIS_CONFIG
		- REDIS_HOST
		- REDIS_PORT
		- REDIS_URL
		- API_KEY
		- ANSI_STATUS
		- ROUTE_CONTEXT
		- DATE_FORMAT
		- TZ
```
    * SWAGGER:
        http://localhost:8096/swagger-ui/index.html