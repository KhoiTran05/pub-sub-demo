## Câu 1. Đăng ký 1 môn: Email, Học phí, Thời khóa biểu có đều nhận được thông báo không?

Có. `DangKy` chỉ gửi 1 lần vào exchange fanout, mỗi chương trình có queue riêng gắn vào exchange đó nên cả 3 đều nhận được một bản.

![Câu 1](anh/cau1.png)

## Câu 2. Nếu cả 3 chương trình cùng đọc một hàng đợi thì chuyện gì xảy ra? Vì sao?

Mỗi thông báo chỉ tới 1 trong 3 chương trình. Đăng ký 7 môn thì Email nhận 3, Học phí nhận 1, Thời khóa biểu nhận 3. Học phí chỉ tính 1.500.000 đ trong khi đúng ra là 11.000.000 đ (22 tín chỉ).

Vì fanout chép một bản cho mỗi queue, không phải cho mỗi chương trình. Chung 1 queue thì chỉ có 1 bản, RabbitMQ giao bản đó cho một chương trình, nhận ack xong là xóa. Chương trình nào đang rảnh thì được giao tiếp nên chia không đều.

![Câu 2](anh/cau2.png)

## Câu 3. Tắt Học phí, đăng ký 5 môn rồi bật lại: Học phí có nhận đủ 5 không? Nếu mất thì sửa thế nào?

Nếu dùng queue tạm thì mất cả 5. Tắt Học phí là queue bị xóa theo, lúc gửi không còn queue nào giữ thông báo. Bật lại thì được cấp queue mới, rỗng (tên queue trong ảnh đã khác).

![Câu 3, queue tạm](anh/cau3a.png)

Cách sửa:

- Đặt tên cố định cho queue, để durable, không exclusive, không auto-delete.
- Gửi message dạng persistent.
- Ack thủ công sau khi xử lý xong.

Sau khi sửa thì nhận đủ 5, tổng 9.000.000 đ (18 tín chỉ). Trong lúc Học phí tắt, khởi động lại cả RabbitMQ thì 5 thông báo vẫn còn trong queue. Học phí cần chạy ít nhất 1 lần trước đó để tạo queue.

![Câu 3, 5 thông báo đang chờ trong queue](anh/cau3_web.png)

![Câu 3, queue durable](anh/cau3b.png)

## Câu 4. Muốn thêm chương trình Thống kê sĩ số từng môn, có phải sửa chương trình Đăng ký không?

Không. `DangKy` chỉ biết exchange, không biết ai nhận. Chỉ cần viết thêm `ThongKe`, tạo queue `thong-ke` và gắn vào exchange. Commit thêm `ThongKe` chỉ có đúng 1 file mới.

![Câu 4](anh/cau4.png)

![Câu 4, các queue gắn vào exchange](anh/cau4_web.png)

`ThongKe` chỉ nhận thông báo từ lúc queue của nó được gắn. SV1418 đăng ký MH267 trước khi bật `ThongKe` nên không được đếm: có 3 sinh viên học nhưng chỉ đếm ra 2.

## Câu 5. Một thông báo bị gửi 2 lần: học phí có bị cộng 2 lần không? Sửa thế nào?

Có, nếu không xử lý. Môn 2 tín chỉ là 1.000.000 đ nhưng bị cộng thành 2.000.000 đ.

![Câu 5, chưa lọc trùng](anh/cau5a.png)

Cách sửa: mỗi thông báo có một mã riêng, gửi lại vẫn giữ mã cũ. Học phí lưu các mã đã cộng tiền vào file, gặp lại mã đã có thì bỏ qua. Vì lưu ra file nên tắt bật lại vẫn nhận ra. Gửi lại 2 lần mà tổng vẫn là 1.000.000 đ.

![Câu 5, đã lọc trùng](anh/cau5b.png)
