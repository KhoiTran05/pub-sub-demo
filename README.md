## Câu 1. Đăng ký 1 môn: Email, Học phí, Thời khóa biểu có đều nhận được thông báo không?

Có. `DangKy` chỉ gửi 1 lần vào exchange fanout, mỗi chương trình có queue riêng gắn vào exchange đó nên cả 3 đều nhận được một bản.

![Câu 1](anh/cau1.png)

## Câu 2. Nếu cả 3 chương trình cùng đọc một hàng đợi thì chuyện gì xảy ra? Vì sao?

Mỗi thông báo chỉ tới 1 trong 3 chương trình. Đăng ký 7 môn thì Email nhận 3, Học phí nhận 1, Thời khóa biểu nhận 3. Học phí chỉ tính 1.500.000 đ trong khi đúng ra là 11.000.000 đ (22 tín chỉ).

Vì fanout chép một bản cho mỗi queue, không phải cho mỗi chương trình. Chung 1 queue thì chỉ có 1 bản, RabbitMQ giao bản đó cho một chương trình, nhận ack xong là xóa. Chương trình nào đang rảnh thì được giao tiếp nên chia không đều.

![Câu 2](anh/cau2.png)
