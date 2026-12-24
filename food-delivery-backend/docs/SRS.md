# Food Delivery · Đặc tả yêu cầu phần mềm V3.0

**FreshPlate · SE113.R12 · Nhóm 08 · 24/12/2026**

[Bản Word](SRS_Food_Delivery_App.docx) · [Bản PDF](SRS_Food_Delivery_App.pdf) · [Thực nghiệm G8-27](https://github.com/Wisee24/food-delivery-app/tree/e4d9c16d059389f1253576f8fdd84d8232b0bac0/experiments/G8-27)

Số trang dưới đây theo bản PDF độc lập. Bộ nhãn của G8-27 giữ nguyên ở phiên bản đóng băng ngày 18/12.

## Mục lục

**TRA CỨU · tr. 2**

Số trang trong mục lục tính từ bìa của bản đặc tả độc lập.

| Chương | Nội dung | Trang |
| --- | --- | --- |
| 01 | Giới thiệu | 4 |
| 02 | Tổng quan | 6 |
| 03 | Yêu cầu chức năng, chất lượng và giao diện | 10 |
| 04 | Đặc tả 24 use case | 20 |
| 05 | Quy trình nghiệp vụ | 44 |
| 06 | Mô hình lớp và sơ đồ tuần tự | 47 |
| 07 | Giao diện ứng dụng | 52 |
| 08 | Truy vết và nguồn đối chiếu | 58 |

### Tìm nhanh theo tình huống

| Tình huống | Mục liên quan | Trang |
| --- | --- | --- |
| Đăng nhập và khôi phục phiên | UC-03, UC-06 | 22, 25 |
| Chủ quán chỉnh tồn kho cũ | UC-16, MU-06 | 35, 60 |
| Hai khách tranh một phần cuối | UC-19, UC-20 | 38–39, 49 |
| Xóa lặp từ hai thẻ | UC-21 | 40 |
| Hủy đơn và hoàn kho | UC-23 | 42, 50 |
| Dữ liệu sau khi khởi động lại | UC-24, MU-09 | 43, 60 |
| Đánh giá truy vết bằng AI | G8-27 | 61 |

> Trên Word, mở Navigation Pane để chuyển giữa các mục. Trên PDF, dùng dấu trang hoặc tìm theo mã UC, FR, NFR và MU.

## Danh mục hình và bảng

**TRA CỨU · tr. 3**

Các bảng use case được đánh mã UC để tra ngược từ mã yêu cầu tương ứng.

| Hình | Nội dung | Trang |
| --- | --- | --- |
| 1 | Kiến trúc bản trình diễn dùng chung | 6 |
| 2 | Tác nhân và nhóm chức năng theo vai trò | 7 |
| 3 | Quyết định cho một lượt thêm mới khi đã qua bước kiểm tra khóa | 44 |
| 4 | Trạng thái đơn và các điều kiện chuyển | 45 |
| 5 | Các lớp miền và biên nhận của thao tác thêm món | 47 |
| 6 | Đăng nhập thành công và đọc danh tính | 48 |
| 7 | Một thứ tự xử lý hợp lệ khi hai phiên cùng đặt | 49 |
| 8 | Hoàn hai phần và kết thúc đơn trong cùng giao dịch | 50 |
| 9 | Trả kết quả cũ cho cùng một ý định đặt món | 51 |
| 10 | Đăng nhập • bản online chạy cục bộ ngày 24/12/2026 | 52 |
| 11 | Danh sách nhà hàng • bản online chạy cục bộ ngày 24/12/2026 | 53 |
| 12 | Thực đơn • bản online chạy cục bộ ngày 24/12/2026 | 54 |
| 13 | Đơn đang chờ • bản online chạy cục bộ ngày 24/12/2026 | 55 |
| 14 | Quản lý danh mục • bản online chạy cục bộ ngày 24/12/2026 | 56 |
| 15 | Tra cứu tài khoản • bản online chạy cục bộ ngày 24/12/2026 | 57 |

### Bảng tra cứu

Quy tắc BR và cấu hình • tr. 8–9     /     Danh mục FR • tr. 10–13<br>
Yêu cầu NFR • tr. 14–16     /     Yêu cầu UI-FR • tr. 17–19<br>
Phiếu UC-01 đến UC-24 • tr. 20–43     /     Kịch bản MU • tr. 60<br>
Ma trận FR → UC → TC → UT → MU • tr. 58–59

## Mục đích và phạm vi

**01   /   GIỚI THIỆU · tr. 4**

Tài liệu mô tả hành vi phải quan sát được từ lúc đăng ký đến khi đơn được xác nhận hoặc hủy.

### Đối tượng sử dụng

Người phân tích dùng đặc tả để kiểm tra quy tắc nghiệp vụ. Lập trình viên đối chiếu hợp đồng của từng API. Người kiểm thử dùng điều kiện đầu vào, kết quả và tình huống biên để thiết kế phép thử độc lập.

| Ranh giới | Nội dung |
| --- | --- |
| Trong phạm vi | Tài khoản, phân quyền, nhà hàng, món, giữ và hoàn kho, đơn chờ, giao diện React, phiên dùng chung và khôi phục dữ liệu demo. |
| Ngoài phạm vi | Thanh toán thật, giao nhận, theo dõi tài xế, ứng dụng di động riêng, phân tách dữ liệu theo từng chủ quán và cam kết chịu tải sản xuất. |
| Mức bảo đảm | Một tiến trình Spring Boot dùng một cơ sở dữ liệu H2. Các phép thử đồng thời có giới hạn, chưa xác nhận nhiều bản sao máy chủ. |

### Lịch sử và cách dùng phiên bản

| Mốc | Thay đổi |
| --- | --- |
| 18/12/2026 | Bản 2.1 mô tả backend và yêu cầu giao diện. Đây là mốc đối chiếu dữ liệu G8-27. |
| 23/12/2026 | Bản bổ sung mô tả truy cập dùng chung, hai tài khoản khách, xung đột phiên bản và gửi lại yêu cầu. |
| 24/12/2026 | Bản 3.0 hợp nhất mô tả bằng tiếng Việt, chuẩn hóa use case và liên kết với ca thử. Không đổi nhãn chuẩn của thí nghiệm. |

> Mã FR, NFR và UI-FR giữ nguyên ý nghĩa theo phạm vi đã công bố. Các mã UC và BR trong bản này dùng cho tra cứu nội bộ.

## Quy ước và thuật ngữ

**01   /   GIỚI THIỆU · tr. 5**

Đọc mã theo tiền tố để phân biệt yêu cầu, quy tắc, kịch bản và kết quả.

| Ký hiệu | Cách hiểu |
| --- | --- |
| FR-01…24 | Yêu cầu chức năng của backend. Mỗi FR có một phiếu UC tương ứng trong chương 4. |
| NFR-01…13 | Yêu cầu về chất lượng và giới hạn vận hành. Một NFR có thể áp dụng cho nhiều chức năng. |
| UI-FR-01…18 | Yêu cầu giao diện. Mã cũ FR-25…42 trong bản nháp giao diện chuyển lần lượt sang UI-FR-01…18. |
| BR / UC | Quy tắc nghiệp vụ và tình huống sử dụng. Phiếu UC có thể mô tả nhánh lỗi của một quy trình lớn hơn. |
| TC / UT / UI | Ca hộp đen, thiết kế kiểm thử đơn vị và phép kiểm giao diện. UI-07 là mã kiểm thử, khác UI-FR-07. |
| MU / DEF | Kịch bản nhiều người dùng và mã phát hiện trong sổ lỗi. Mã MU không phải một bộ test cộng thêm vào tổng 139. |
| JWT | Token sau đăng nhập. Máy chủ dùng danh tính đã xác thực để xác định khách sở hữu đơn. |
| DTO | Dữ liệu trao đổi giữa giao diện và API. Không trả mật khẩu trong hồ sơ hiển thị. |
| RTM | Ma trận liên kết yêu cầu với ca kiểm thử. Liên kết chính của G8-27 được giữ độc lập với đề xuất bổ sung. |
| Một phần | Một đơn vị của món được giữ trong đơn. Hai phần cùng một mã có thể xuất hiện thành một dòng có số lượng 2 trên giao diện. |

> Trong các bảng, dấu “—” chỉ chưa gắn mã ở cột đó. Một mã được dẫn chiếu cho biết nơi cần kiểm tra, không tự chứng minh ca đã đạt.

## Kiến trúc và biên hệ thống

**02   /   TỔNG QUAN · tr. 6**

Bản chia sẻ phục vụ giao diện và API qua cùng cổng truy cập. Cơ sở dữ liệu nằm trên máy chạy Java.

![Kiến trúc bản trình diễn dùng chung](SRS_V3/arch.png)

| Thành phần | Trách nhiệm |
| --- | --- |
| Trình duyệt | Giữ phiên, hiển thị thực đơn và gửi thao tác. Các thẻ cùng hồ sơ dùng chung thông tin đăng nhập. |
| Cổng phòng | Xác nhận mã phòng trước khi chuyển yêu cầu đến ứng dụng. Mỗi tài khoản vẫn phải đăng nhập riêng. |
| Spring Boot | Xác thực, phân quyền, kiểm tra dữ liệu, điều phối giao dịch và trả phản hồi HTTP. |
| H2 | Lưu người dùng, nhà hàng, món, đơn và biên nhận. Bản online dùng tệp để phục hồi khi khởi động lại. |

> Cổng phòng ≠ tài khoản. Mã phòng chỉ cho phép đi đến bước đăng nhập. Không đưa đường dẫn tạm, khóa hay mật khẩu đang dùng vào báo cáo.

## Vai trò và phân quyền

**02   /   TỔNG QUAN · tr. 7**

ADMIN kế thừa OWNER. OWNER kế thừa CUSTOMER. Quyền thao tác danh mục khác quyền sở hữu đơn hàng.

![Tác nhân và nhóm chức năng theo vai trò](SRS_V3/actors.png)

| Thao tác | Chưa vào | Khách | Chủ quán | Quản trị |
| --- | --- | --- | --- | --- |
| Đăng ký, đăng nhập | Có¹ | Có | Có | Có |
| Xem thực đơn | Không | Có | Có | Có |
| Đơn của chính mình | Không | Có | Có | Có |
| Sửa danh mục | Không | Không | Có | Có |
| Tra cứu tài khoản khác | Không | Không | Không | Có |

¹ Trong phòng dùng chung, khách phải qua cổng phòng trước. Mũi tên dọc chỉ quyền kế thừa. Tài khoản chủ quán có thể tự đặt món nhưng không thể thay tên tham số để mở giỏ người khác.

## Quy tắc nghiệp vụ

**02   /   TỔNG QUAN · tr. 8**

Mỗi quy tắc nêu điều kiện cần giữ cả khi yêu cầu bị từ chối hoặc có nhiều phiên thao tác.

| Mã | Quy tắc | Điều kiện |
| --- | --- | --- |
| BR-01 | Danh tính | Đơn chờ thuộc tài khoản đã xác thực. Không dùng username do khách tự gắn vào truy vấn để đổi chủ đơn. |
| BR-02 | Quyền thao tác | Chỉ chủ quán và quản trị viên được ghi danh mục. API kiểm tra quyền kể cả khi người dùng bỏ qua giao diện. |
| BR-03 | Phiên hợp lệ | Đường dẫn được bảo vệ cần JWT hợp lệ. Không có quyền và chưa xác thực là hai tình huống khác nhau. |
| BR-04 | Dữ liệu hợp lệ | Tên nhà hàng và món không chỉ gồm khoảng trắng. Giá là số hữu hạn dương. Số lượng là số nguyên từ 0 trở lên. |
| BR-05 | Giữ món | Mỗi lần thêm thành công giảm đúng một phần. Không để tồn âm. Món hết hàng vẫn có thể hiển thị trong danh mục. |
| BR-06 | Phiên bản món | Khi sửa món trên bản online, chủ quán phải gửi phiên bản đã đọc. Không ghi đè nếu dữ liệu thay đổi. |
| BR-07 | Đơn chờ | Mỗi khách có tối đa một đơn PENDING. Không xác nhận hoặc hủy đơn trống. Đơn đã kết thúc không còn là đơn chờ. |
| BR-08 | Gửi lại | Cùng khách, cùng khóa và cùng món chỉ giữ một phần cho một ý định. Khóa cũ với món khác phải bị từ chối. |
| BR-09 | Hoàn kho | Chỉ hoàn phần thực sự bị bỏ khỏi đơn. Hủy hoàn mọi phần còn giữ. Xác nhận không trừ thêm. |
| BR-10 | Dữ liệu mẫu | Chỉ khởi tạo khi điều kiện môi trường phù hợp và chưa có tài khoản. Không ghi đè dữ liệu đã dùng để minh họa. |

> Ví dụ BR-09. Xóa món vắng mặt có mức thay đổi kho bằng 0. Hủy đơn có ba phần của cùng món phải tăng tồn đúng 3.

## Cấu hình và dữ liệu khởi tạo

**02   /   TỔNG QUAN · tr. 9**

Chọn đúng chế độ trước khi dự đoán điều gì sẽ xảy ra sau một lần khởi động lại.

| Chế độ | Lưu trữ | Kỳ vọng khi chạy lại |
| --- | --- | --- |
| Phát triển | H2 trong bộ nhớ | Khởi động lại tiến trình làm mất dữ liệu tạm. Giao diện mặc định dùng cổng 3000, API dùng 8080. |
| Kiểm thử | Dữ liệu cô lập | Profile test tắt DataInitializer. Ca thử chuẩn bị dữ liệu riêng, không suy số tài khoản demo từ fixture. |
| Chia sẻ | H2 dạng tệp | Dùng lại thư mục dữ liệu và cấu hình riêng trên cùng máy. Giữ tài khoản, đơn và biên nhận đã ghi. Cổng cục bộ 18082. |

### Bộ dữ liệu mới khi chạy DataInitializer

| Nhóm | Điều kiện đối chiếu |
| --- | --- |
| Khách hàng | customer và customer2 là hai tài khoản độc lập. Mỗi người chỉ thấy đơn của mình. |
| Quản lý | owner có quyền quản lý danh mục. admin có thêm quyền tra cứu tài khoản. |
| Danh mục | 10 nhà hàng và 20 món trên dữ liệu mẫu mới. Số lượng thay đổi sau thao tác quản lý. |
| Khởi động lại | Nếu đã có tài khoản, không giả định kho tự trở về giá trị ban đầu. Muốn kiểm đếm dữ liệu mẫu phải dùng dữ liệu mới. |

> Môi trường tham chiếu gồm Java 21, Spring Boot 3.3.3, Maven, Node.js 24 và Edge. Phiên chia sẻ có thể kết thúc khi máy chủ dừng hoặc đường hầm mất kết nối.

## Quản lý tài khoản

**03   /   YÊU CẦU CHỨC NĂNG · tr. 10**

Mỗi dòng liên kết đến phiếu UC cùng số. Đường dẫn mô tả thao tác nghiệp vụ của backend.

| Mã | Chức năng và giao tiếp | Kết quả cần đạt |
| --- | --- | --- |
| FR-01 | Đăng ký tài khoản<br>POST /api/user/register | HTTP 200. Có đúng một tài khoản mới. Phản hồi không chứa mật khẩu. |
| FR-02 | Từ chối tên trùng<br>POST /api/user/register | HTTP 409. Hồ sơ và thông tin đăng nhập ban đầu không thay đổi. |
| FR-03 | Đăng nhập<br>POST /api/user/login | HTTP 200 kèm JWT có giá trị. Hồ sơ đọc lại thuộc đúng tài khoản. |
| FR-04 | Từ chối mật khẩu sai<br>POST /api/user/login | HTTP 401. Không có JWT mới trong nội dung phản hồi. |
| FR-05 | Tra cứu người dùng<br>GET /api/user/{username} | HTTP 200 cho tên tồn tại. Chỉ trả dữ liệu hiển thị của hồ sơ đích. |
| FR-06 | Nhận diện phiên hiện tại<br>GET /api/user/me | HTTP 200. Tên và quyền khớp với phiên. Không có dữ liệu mật khẩu. |

### Điểm cần phân biệt

Không dùng dữ liệu trả về khi tra cứu tài khoản để đăng nhập thay cho người đó. GET /api/user/me lấy danh tính hiện tại, còn tra cứu theo tên là đặc quyền quản trị.

## Quản lý nhà hàng

**03   /   YÊU CẦU CHỨC NĂNG · tr. 11**

Mỗi dòng liên kết đến phiếu UC cùng số. Đường dẫn mô tả thao tác nghiệp vụ của backend.

| Mã | Chức năng và giao tiếp | Kết quả cần đạt |
| --- | --- | --- |
| FR-07 | Liệt kê nhà hàng<br>GET /api/restaurants | HTTP 200 kèm danh sách. Mỗi mục có mã, tên và mô tả nếu có. |
| FR-08 | Xem một nhà hàng<br>GET /api/restaurants/{id} | HTTP 200 với mã đúng bằng mã đã chọn. Không sửa thông tin nhà hàng. |
| FR-09 | Thêm nhà hàng<br>POST /api/restaurants/add | HTTP 200, số bản ghi tăng một và mã mới đọc được qua UC-08. |
| FR-10 | Sửa nhà hàng<br>PUT /api/restaurants/{id}/edit | HTTP 200. Giữ nguyên mã, phản ánh nội dung đã lưu. |
| FR-11 | Xóa nhà hàng<br>DELETE /api/restaurants/{id}/delete | Yêu cầu xóa hợp lệ trả 200. Tra cứu lại theo mã trả 404. |

### Điểm cần phân biệt

Ràng buộc quyền ghi phải được áp dụng trước khi xử lý thao tác thêm. Đoạn đường dẫn add không phải là một mã nhà hàng dùng cho truy vấn đọc.

## Danh mục món ăn

**03   /   YÊU CẦU CHỨC NĂNG · tr. 12**

Mỗi dòng liên kết đến phiếu UC cùng số. Đường dẫn mô tả thao tác nghiệp vụ của backend.

| Mã | Chức năng và giao tiếp | Kết quả cần đạt |
| --- | --- | --- |
| FR-12 | Liệt kê món ăn<br>GET /api/dishes | HTTP 200. Danh sách phản ánh dữ liệu tại thời điểm lấy, không tự giữ phần. |
| FR-13 | Xem thông tin món<br>GET /api/dishes/{id} | HTTP 200. Mã, giá và số lượng thuộc đúng món yêu cầu. |
| FR-14 | Xem chi tiết và nhà hàng<br>GET /api/dishes/{id}/details | HTTP 200 với đối tượng nhà hàng đi kèm. Không thay đổi kho. |
| FR-15 | Tạo món trong danh mục<br>POST /api/dishes/add | HTTP 200, có mã món mới. Tồn 0 được chấp nhận nhưng không cho đặt. |
| FR-16 | Cập nhật món có kiểm tra phiên bản<br>PUT /api/dishes/{id}/edit | Khi hợp lệ, trả 200 và đọc lại được giá trị mới. Khi xung đột, không đổi tồn hiện tại. |
| FR-17 | Xóa món<br>DELETE /api/dishes/{id}/delete | HTTP 200 cho lượt xóa hợp lệ. Đọc lại mã vừa xóa trả 404. |

### Điểm cần phân biệt

Giá 0 không hợp lệ nhưng tồn 0 hợp lệ. Hết hàng là trạng thái của món đang được bán, không phải lý do tự động xóa món khỏi danh mục.

## Đơn hàng và khởi tạo

**03   /   YÊU CẦU CHỨC NĂNG · tr. 13**

Mỗi dòng liên kết đến phiếu UC cùng số. Đường dẫn mô tả thao tác nghiệp vụ của backend.

| Mã | Chức năng và giao tiếp | Kết quả cần đạt |
| --- | --- | --- |
| FR-18 | Lấy hoặc tạo đơn chờ<br>GET /api/orders/pending | HTTP 200. Gọi lại khi chưa kết thúc vẫn nhận cùng đơn, không phát sinh dòng trùng. |
| FR-19 | Giữ một phần trong đơn<br>POST /api/dishes/{id}/add-to-order | HTTP 200. Tổng số phần tăng một, kho giảm một. Phát lại cùng khóa của cùng khách và món không trừ thêm. |
| FR-20 | Từ chối đặt khi hết hàng<br>POST /api/dishes/{id}/add-to-order | HTTP 400 với món hết hàng. Số phần của khách bị từ chối không tăng và kho vẫn bằng 0. |
| FR-21 | Bỏ một phần khỏi đơn<br>POST /api/dishes/{id}/remove-from-order | Số lượng trong đơn và tồn thay đổi ngược chiều khi xóa được. Không thay đổi khi món vắng mặt. |
| FR-22 | Xác nhận đơn<br>PUT /api/orders/pending/confirm | HTTP 200 và trạng thái CONFIRMED. Không còn dùng đơn đó làm đơn chờ. |
| FR-23 | Hủy đơn và hoàn kho<br>PUT /api/orders/pending/cancel | HTTP 200, trạng thái CANCELED. Tổng số phần hoàn đúng bằng số phần đã giữ, kể cả khi cùng mã món. |
| FR-24 | Khởi tạo dữ liệu trình diễn<br>DataInitializer · khi khởi động | Có customer, customer2, owner và admin. Bản dùng chung đọc lại dữ liệu trên cùng tệp sau khi khởi động lại. |

### Điểm cần phân biệt

Khi đọc yêu cầu thêm món, xem cả FR-19, FR-20 và BR-08. Không gộp hai lần nhấn chủ động thành một lần thử lại do mất phản hồi.

## Phản hồi và kiểm soát truy cập

**03   /   YÊU CẦU PHI CHỨC NĂNG · tr. 14**

Mỗi tiêu chí được diễn giải trong phạm vi thiết bị và cấu hình đã nêu.

| Mã và thuộc tính | Yêu cầu | Cách đối chiếu |
| --- | --- | --- |
| NFR-01<br>Thời gian phản hồi | Mục tiêu khoảng 500 ms cho danh sách nhà hàng, danh sách món và thêm món ở tải phát triển thông thường. | Lưu cấu hình, số yêu cầu và phân bố thời gian. Chưa có phép đo tải đủ để công bố đạt. |
| NFR-02<br>Nhất quán đồng thời | Nhiều khách đặt hoặc chủ quán sửa cùng lúc không gây âm kho, mất cập nhật hay trùng đơn chờ. | MU-02, 03, 06, 07, 08, 10 kiểm trong một tiến trình. Cần chạy riêng nếu có nhiều máy chủ. |
| NFR-03<br>Xác thực | Yêu cầu được bảo vệ phải có JWT hợp lệ. Băm mật khẩu bằng BCrypt. Không trả mật khẩu qua DTO. | Kiểm tra đăng nhập sai và thiếu thông tin xác thực. Đối chiếu TC-46, TC-47 cùng JwtHelperTest. |
| NFR-04<br>Phân quyền | Từ chối quyền không phù hợp với 403. Vai trò cao hơn kế thừa quyền như ma trận ở chương 2. | Gọi trực tiếp cùng API bằng vai trò khác nhau. TC-48–50, MU-11. |

### Giới hạn cần ghi khi báo cáo

Đo thời gian ở cùng điều kiện mạng, thiết bị và tập dữ liệu. Kết quả tám lượt đặt thành công trên mười hai yêu cầu đo tính nhất quán khi thiếu hàng, không chứng minh đáp ứng mốc 500 ms.

## Toàn vẹn dữ liệu và phản hồi

**03   /   YÊU CẦU PHI CHỨC NĂNG · tr. 15**

Mỗi tiêu chí được diễn giải trong phạm vi thiết bị và cấu hình đã nêu.

| Mã và thuộc tính | Yêu cầu | Cách đối chiếu |
| --- | --- | --- |
| NFR-05<br>Kiểm tra đầu vào | Thiếu tên đăng nhập hoặc mật khẩu, tên món trắng, giá không dương, tồn âm hoặc phân số phải bị từ chối. | Kỳ vọng 400 và trạng thái lưu không đổi. Đối chiếu TC-03, TC-15 và Lab1EvidenceIT. |
| NFR-06<br>Bảo toàn tồn kho | Thêm giảm một, bỏ đúng món tăng một. Hủy hoàn đủ theo số phần. Tồn không bao giờ âm. | TC-31, TC-37, TC-43 và MU-02. Kiểm cả kho và hai giỏ độc lập. |
| NFR-07<br>Toàn vẹn đơn | Không kết thúc đơn rỗng. Không dùng đơn đã hoàn tất như đơn PENDING mới. Một khách có tối đa một đơn chờ. | Đối chiếu trạng thái trước và sau với TC-39–45, MU-08. |
| NFR-08<br>Hợp đồng API | Phản hồi giúp phân biệt sai dữ liệu, lỗi xác thực, thiếu quyền, thiếu tài nguyên và xung đột. | Đọc mã HTTP, nội dung và tác dụng phụ. Không suy mã HTTP từ tên ngoại lệ. |

### Giới hạn cần ghi khi báo cáo

Bất biến theo từng món khi không có lần bổ sung kho hay xác nhận đơn xen giữa là tồn khả dụng cộng tổng phần đang giữ không đổi. Ví dụ kho 8, hai khách mỗi người giữ 1 thì còn 6. Một người hủy đưa tồn lên 7.

> 401 khi chưa xác thực • 403 khi thiếu quyền • 404 khi không có tài nguyên • 409 khi xung đột • 400 khi đầu vào hoặc thao tác không hợp lệ.

## Triển khai và khả năng tái lập

**03   /   YÊU CẦU PHI CHỨC NĂNG · tr. 16**

Mỗi tiêu chí được diễn giải trong phạm vi thiết bị và cấu hình đã nêu.

| Mã và thuộc tính | Yêu cầu | Cách đối chiếu |
| --- | --- | --- |
| NFR-09<br>Dữ liệu mẫu | Khi chạy mới ngoài test phải có 4 tài khoản, 10 nhà hàng và 20 món. | Đếm trực tiếp trên dữ liệu mới. MU-01 chỉ xác nhận bốn danh tính. |
| NFR-10<br>Kiến trúc phân lớp | Tách trách nhiệm tiếp nhận, xử lý nghiệp vụ và truy xuất dữ liệu. | Đọc luồng từ controller qua service đến repository. So unit test có mock với API test. |
| NFR-11<br>Cơ sở dữ liệu nhúng | Phát triển dùng bộ nhớ. Chia sẻ dùng tệp H2. Không cần cài thêm máy chủ cơ sở dữ liệu. | MU-09 xác nhận đọc lại dữ liệu trên cùng tệp. Chưa thử chuyển đổi cơ sở dữ liệu cũ. |
| NFR-12<br>Môi trường chạy | Backend biên dịch và kiểm thử bằng Java 21. Phải chạy được bản đóng gói dùng cấu hình đã chọn. | Đối chiếu pom.xml, nhật ký Maven và lần khởi động ứng dụng. Không suy rộng cho mọi JDK. |
| NFR-13<br>Nguồn truy cập | Cấu hình CORS phát triển cho phép http://localhost:3000. Bản chia sẻ dùng giao diện và API cùng nguồn qua cổng phòng. | Kiểm tra trước khi đổi địa chỉ triển khai. CORS độc lập với quyền của tài khoản. |

### Giới hạn cần ghi khi báo cáo

Giữ riêng dữ liệu mẫu, dữ liệu chạy test và tệp demo đang dùng. Kiểm thử khởi động lại phải giữ nguyên tệp giữa hai lần chạy và không can thiệp vào phiên trình bày.

## Phiên và điều hướng ban đầu

**03   /   YÊU CẦU GIAO DIỆN · tr. 17**

Mã UI-FR mô tả hành vi trên trình duyệt. Kiểm tra phía máy chủ vẫn cần thiết khi giao diện đã chặn thao tác.

| Mã và chức năng | Hành vi cần có | Ví dụ nghiệm thu |
| --- | --- | --- |
| UI-FR-01<br>Khôi phục phiên | Khi tải lại, kiểm tra token với /me trước khi hiển thị nội dung theo vai trò. | Tải lại hai hồ sơ và so tên tài khoản. |
| UI-FR-02<br>Phiên hết hiệu lực | Xóa thông tin phiên không còn hợp lệ và yêu cầu đăng nhập lại. | Không tiếp tục hiện giỏ của tài khoản trước. |
| UI-FR-03<br>Đăng nhập | Biểu mẫu nhận tên và mật khẩu, thông báo lỗi và cho phép thử lại. | Sau khi thành công, mở trang được phép. |
| UI-FR-04<br>Đăng ký | Nhập thông tin tài khoản. Kiểm tra định dạng email nếu đã nhập. | Email abc bị từ chối. Sửa hợp lệ có thể gửi lại. |
| UI-FR-05<br>Tài khoản minh họa | Chế độ phát triển có nút đăng nhập nhanh cho một số vai trò. Bản chia sẻ dùng thông tin được cấp. | Không hiển thị mật khẩu riêng của phòng. Số nút không phải số tài khoản có sẵn. |
| UI-FR-06<br>Lọc nhà hàng | Cho phép thay đổi và xóa bộ lọc danh sách. | Dữ liệu nguồn còn nguyên sau khi xóa bộ lọc. |

### Tình huống cần quan sát

Sau khi đăng xuất, mở lại một trang được bảo vệ. Nếu ứng dụng vẫn hiển thị dữ liệu người trước, cần kiểm tra cả bộ nhớ trạng thái và thông tin xác thực đã lưu.

## Thực đơn và quản lý

**03   /   YÊU CẦU GIAO DIỆN · tr. 18**

Mã UI-FR mô tả hành vi trên trình duyệt. Kiểm tra phía máy chủ vẫn cần thiết khi giao diện đã chặn thao tác.

| Mã và chức năng | Hành vi cần có | Ví dụ nghiệm thu |
| --- | --- | --- |
| UI-FR-07<br>Thực đơn theo quán | Chọn nhà hàng để xem các món tương ứng. | Mã nhà hàng của món phù hợp với lựa chọn. |
| UI-FR-08<br>Lọc món | Nhận từ khóa và lựa chọn nhà hàng. Người dùng có thể đổi điều kiện. | Không đưa món của quán khác vào kết quả khi lọc đúng một quán. |
| UI-FR-09<br>Chi tiết món | Hộp thoại thể hiện thông tin món và nhà hàng, đóng được bằng bàn phím. | Nhấn Escape và kiểm tra tiêu điểm trở về nút mở. |
| UI-FR-10<br>Giá tiền | Thống nhất định dạng tiền trên danh sách, giỏ và tổng. | Hai phần giá 9,99 USD thành 19,98 USD. |
| UI-FR-11<br>Khu quản lý | Chỉ cho phép OWNER và ADMIN mở chức năng quản lý danh mục. | Khách không được gửi thành công thao tác ghi. |
| UI-FR-12<br>Biểu mẫu món | Kiểm tên, giá, số lượng và nhà hàng. Khi có xung đột dữ liệu, yêu cầu tải lại. | Tồn bằng 0 được phép lưu. Sai phiên bản không được tự ghi đè. |

### Tình huống cần quan sát

Hai thiết bị có thể nhìn thấy hai phiên bản khác nhau của một món. Tải lại danh mục để lấy dữ liệu mới. Không yêu cầu giao diện tự đẩy số lượng theo thời gian thực.

## Duyệt đơn và quyền truy cập

**03   /   YÊU CẦU GIAO DIỆN · tr. 19**

Mã UI-FR mô tả hành vi trên trình duyệt. Kiểm tra phía máy chủ vẫn cần thiết khi giao diện đã chặn thao tác.

| Mã và chức năng | Hành vi cần có | Ví dụ nghiệm thu |
| --- | --- | --- |
| UI-FR-13<br>Xác nhận xóa | Hiển thị bước xác nhận trước khi xóa bản ghi trong danh mục. | Đóng hoặc từ chối không xóa dữ liệu. |
| UI-FR-14<br>Nhóm và tính tổng | Gộp theo món, hiển thị số phần, thành tiền và tổng đơn. | Hai phần cùng món thành một dòng số lượng 2. |
| UI-FR-15<br>Duyệt đơn | Xem lại giỏ trước khi phê duyệt xác nhận hoặc hủy. | Khi bỏ qua hộp thoại, trạng thái và kho không đổi. |
| UI-FR-16<br>Số lượng trên thanh điều hướng | Phản ánh số phần trong đơn đang chờ, kể cả món lặp. | Một món hai phần cho số đếm 2. |
| UI-FR-17<br>Thông báo kết thúc | Cho biết người dùng đã xác nhận hay đã hủy đơn. | Phân biệt CONFIRMED và CANCELED. Không hiện thành công khi bị từ chối. |
| UI-FR-18<br>Điều hướng theo vai trò | Ẩn mục ngoài quyền và kiểm soát điều hướng đến đường dẫn hạn chế. | /manage dành cho chủ quán trở lên. /admin/users chỉ dành cho quản trị. |

### Tình huống cần quan sát

Kiểm tra nút Remove ở chiều rộng 320, 360, 390 và 1280 px. Phép kiểm độ tràn ngang không thay cho việc kiểm mọi thiết bị hoặc khả năng dùng bàn phím.

## UC-01 · FR-01 · Đăng ký tài khoản

**04   /   USE CASE     •     UC-01     /     FR-01 · tr. 20**

Tạo tài khoản khách từ tên đăng nhập, mật khẩu, họ tên và email.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Khách chưa đăng nhập |
| Điểm vào | POST /api/user/register |
| Tiền điều kiện | Đã vào phòng nếu dùng bản chia sẻ. Tên đăng nhập chưa tồn tại. |
| Luồng chính | 1. Nhập thông tin trên /register.<br>2. Máy chủ kiểm tra trường bắt buộc và tính duy nhất.<br>3. Mã hóa mật khẩu, lưu vai trò CUSTOMER và trả hồ sơ. |
| Nhánh khác | Thiếu mật khẩu hoặc email sai định dạng thì trả 400. Trùng tên chuyển sang UC-02. |
| Hậu điều kiện | HTTP 200. Có đúng một tài khoản mới. Phản hồi không chứa mật khẩu. |
| Quy tắc | BR-01, BR-12   •   NFR-03, NFR-05 |
| Giao diện | UI-FR-01, UI-FR-02 |

### Cách kiểm tra

Gửi email abc rồi sửa bằng email hợp lệ. Lần đầu không được tạo tài khoản, lần sau cho phép đăng nhập.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-01 |
| UT liên quan | UT-01, UT-02 |
| Kịch bản MU | MU-09 |

> TC-03 có nhãn chính NFR-05. Tình huống này kiểm tra dữ liệu đăng ký bị thiếu.

## UC-02 · FR-02 · Từ chối tên trùng

**04   /   USE CASE     •     UC-02     /     FR-02 · tr. 21**

Bảo vệ hồ sơ hiện có khi một người khác đăng ký trùng tên.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Khách chưa đăng nhập |
| Điểm vào | POST /api/user/register |
| Tiền điều kiện | Đã có tài khoản mẫu customer. Dữ liệu đăng ký còn lại hợp lệ. |
| Luồng chính | 1. Gửi tên đã đăng ký.<br>2. Dịch vụ tra cứu tên.<br>3. Từ chối tạo bản ghi thứ hai. |
| Nhánh khác | Tên chưa tồn tại thì trở lại luồng tạo mới UC-01. Lỗi định dạng cần xử lý trước khi ghi. |
| Hậu điều kiện | HTTP 409. Hồ sơ và thông tin đăng nhập ban đầu không thay đổi. |
| Quy tắc | BR-01   •   NFR-03, NFR-05 |
| Giao diện | UI-FR-01, UI-FR-02 |

### Cách kiểm tra

Đếm tài khoản cùng tên trước và sau. Thử đăng nhập bằng thông tin cũ để phát hiện trường hợp ghi đè.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-02 |
| UT liên quan | UT-02 |
| Kịch bản MU | — |

## UC-03 · FR-03 · Đăng nhập

**04   /   USE CASE     •     UC-03     /     FR-03 · tr. 22**

Cấp JWT cho phiên có thông tin hợp lệ.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Người có tài khoản |
| Điểm vào | POST /api/user/login |
| Tiền điều kiện | Có tài khoản, đã qua cổng phòng ở chế độ chia sẻ. Mã phòng không thay cho mật khẩu. |
| Luồng chính | 1. Nhập tên và mật khẩu.<br>2. Máy chủ đối chiếu mật khẩu với bản đã mã hóa.<br>3. Trả token để trình duyệt gọi /me và mở màn hình được phép. |
| Nhánh khác | Tên không tồn tại hoặc sai mật khẩu trả 401. Thiếu dữ liệu bắt buộc trả 400. |
| Hậu điều kiện | HTTP 200 kèm JWT có giá trị. Hồ sơ đọc lại thuộc đúng tài khoản. |
| Quy tắc | BR-01, BR-02   •   NFR-03, NFR-04 |
| Giao diện | UI-FR-01, UI-FR-02, UI-FR-03, UI-FR-05 |

### Cách kiểm tra

Dùng hai hồ sơ trình duyệt riêng cho customer và customer2. So sánh tên trả về từ /me, không chỉ nhìn thông báo đăng nhập.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-04, TC-06 |
| UT liên quan | UT-03, UT-04, UT-05, UT-54, UT-55, UT-56 |
| Kịch bản MU | MU-01, MU-09 |

## UC-04 · FR-04 · Từ chối mật khẩu sai

**04   /   USE CASE     •     UC-04     /     FR-04 · tr. 23**

Không tạo phiên khi mật khẩu không khớp.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Người có tài khoản |
| Điểm vào | POST /api/user/login |
| Tiền điều kiện | Tài khoản tồn tại và phiên thử chưa đăng nhập. |
| Luồng chính | 1. Gửi tên đúng cùng mật khẩu sai.<br>2. Dịch vụ kiểm tra thông tin.<br>3. Trả lỗi xác thực và giữ người dùng ở bước đăng nhập. |
| Nhánh khác | Nếu tên không tồn tại, cũng không cấp token. Không tiết lộ mật khẩu đã lưu. |
| Hậu điều kiện | HTTP 401. Không có JWT mới trong nội dung phản hồi. |
| Quy tắc | BR-01   •   NFR-03, NFR-08 |
| Giao diện | UI-FR-02, UI-FR-03 |

### Cách kiểm tra

Kiểm tra cả mã lỗi và trường token. Phân biệt với 403 khi một người đã đăng nhập thực hiện thao tác vượt quyền.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-05 |
| UT liên quan | UT-04, UT-05 |
| Kịch bản MU | — |

## UC-05 · FR-05 · Tra cứu người dùng

**04   /   USE CASE     •     UC-05     /     FR-05 · tr. 24**

Xem hồ sơ của người dùng được chỉ định mà không lộ thông tin xác thực.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Quản trị viên |
| Điểm vào | GET /api/user/{username} |
| Tiền điều kiện | Đăng nhập với quyền ADMIN. Biết tên tài khoản cần tra cứu. |
| Luồng chính | 1. Mở /admin/users.<br>2. Nhập tên và gửi yêu cầu.<br>3. Máy chủ kiểm quyền rồi trả hồ sơ tìm được. |
| Nhánh khác | Không có tài khoản trả 404. Chủ quán hoặc khách gọi trực tiếp bị từ chối với 403. |
| Hậu điều kiện | HTTP 200 cho tên tồn tại. Chỉ trả dữ liệu hiển thị của hồ sơ đích. |
| Quy tắc | BR-02   •   NFR-03, NFR-04 |
| Giao diện | UI-FR-11, UI-FR-18 |

### Cách kiểm tra

Cùng một tên cần tra cứu, chủ quán nhận 403 còn quản trị viên nhận 200. Không suy ra quyền chỉ từ thanh điều hướng.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-07, TC-08, TC-09 |
| UT liên quan | UT-06, UT-07 |
| Kịch bản MU | MU-11 |

## UC-06 · FR-06 · Nhận diện phiên hiện tại

**04   /   USE CASE     •     UC-06     /     FR-06 · tr. 25**

Xác định danh tính và quyền từ JWT của chính phiên hiện tại.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Người đã đăng nhập |
| Điểm vào | GET /api/user/me |
| Tiền điều kiện | Trình duyệt có token từ lần đăng nhập thành công. |
| Luồng chính | 1. Gửi yêu cầu với token.<br>2. Máy chủ lấy danh tính đã xác thực.<br>3. Ứng dụng hiển thị tên và các chức năng đúng vai trò. |
| Nhánh khác | Thiếu token hoặc phiên không hợp lệ phải quay về bước đăng nhập. Không dùng tên từ tham số để thay đổi danh tính. |
| Hậu điều kiện | HTTP 200. Tên và quyền khớp với phiên. Không có dữ liệu mật khẩu. |
| Quy tắc | BR-02, BR-03   •   NFR-03, NFR-04 |
| Giao diện | UI-FR-01, UI-FR-02, UI-FR-18 |

### Cách kiểm tra

Tải lại hai hồ sơ đang đăng nhập khác nhau. Mỗi hồ sơ phải khôi phục đúng người dùng và giỏ tương ứng.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-10 |
| UT liên quan | UT-06, UT-07, UT-08, UT-09 |
| Kịch bản MU | MU-01, MU-05 |

## UC-07 · FR-07 · Liệt kê nhà hàng

**04   /   USE CASE     •     UC-07     /     FR-07 · tr. 26**

Cho phép duyệt các nhà hàng và chọn nơi xem thực đơn.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Khách hàng |
| Điểm vào | GET /api/restaurants |
| Tiền điều kiện | Phiên có quyền CUSTOMER hoặc quyền kế thừa. |
| Luồng chính | 1. Mở /restaurants.<br>2. Máy chủ trả danh sách.<br>3. Người dùng lọc tên rồi chọn một nhà hàng. |
| Nhánh khác | Nếu bộ lọc không có kết quả, cho phép xóa điều kiện. Khi mất phiên, yêu cầu đăng nhập lại. |
| Hậu điều kiện | HTTP 200 kèm danh sách. Mỗi mục có mã, tên và mô tả nếu có. |
| Quy tắc | BR-02   •   NFR-03, NFR-08 |
| Giao diện | UI-FR-06, UI-FR-07 |

### Cách kiểm tra

Đối chiếu danh sách đầy đủ trước và sau khi xóa bộ lọc. Lọc không được làm thay đổi dữ liệu gốc.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-11 |
| UT liên quan | UT-10 |
| Kịch bản MU | — |

## UC-08 · FR-08 · Xem một nhà hàng

**04   /   USE CASE     •     UC-08     /     FR-08 · tr. 27**

Mở đúng hồ sơ nhà hàng theo mã đã chọn.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Khách hàng |
| Điểm vào | GET /api/restaurants/{id} |
| Tiền điều kiện | Có quyền đọc. Mã lấy từ danh sách nhà hàng. |
| Luồng chính | 1. Chọn một nhà hàng.<br>2. Máy chủ tìm theo mã.<br>3. Giao diện hiển thị thông tin và các món liên quan. |
| Nhánh khác | Nếu bản ghi đã bị xóa, trả 404. Không dùng dữ liệu cũ của nơi vừa xem. |
| Hậu điều kiện | HTTP 200 với mã đúng bằng mã đã chọn. Không sửa thông tin nhà hàng. |
| Quy tắc | BR-02   •   NFR-04, NFR-08 |
| Giao diện | UI-FR-07 |

### Cách kiểm tra

Thử một mã có thật và một mã không tồn tại. Kiểm tra mã trong phản hồi thay vì chỉ so tên.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-12, TC-13 |
| UT liên quan | UT-11, UT-12 |
| Kịch bản MU | — |

## UC-09 · FR-09 · Thêm nhà hàng

**04   /   USE CASE     •     UC-09     /     FR-09 · tr. 28**

Tạo một nhà hàng với tên hợp lệ.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Chủ quán |
| Điểm vào | POST /api/restaurants/add |
| Tiền điều kiện | Có quyền OWNER hoặc ADMIN. Tên phải có ít nhất một ký tự không phải khoảng trắng. |
| Luồng chính | 1. Mở /manage.<br>2. Điền tên và mô tả.<br>3. Dịch vụ kiểm tra dữ liệu, lưu và trả mã mới. |
| Nhánh khác | Tên trống trả 400. Khách hàng gọi API quản lý nhận 403. |
| Hậu điều kiện | HTTP 200, số bản ghi tăng một và mã mới đọc được qua UC-08. |
| Quy tắc | BR-02, BR-04   •   NFR-04, NFR-05 |
| Giao diện | UI-FR-11 |

### Cách kiểm tra

Thử tên chỉ có khoảng trắng và tên hợp lệ. Sau yêu cầu bị từ chối, đếm lại số nhà hàng để kiểm tra không có bản ghi thừa.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-14 |
| UT liên quan | UT-13 |
| Kịch bản MU | — |

> TC-15 kiểm dữ liệu đầu vào. TC-49 kiểm quyền. Hai mã không nằm trong tập liên kết chính của FR-09.

## UC-10 · FR-10 · Sửa nhà hàng

**04   /   USE CASE     •     UC-10     /     FR-10 · tr. 29**

Cập nhật tên và mô tả trên đúng bản ghi.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Chủ quán |
| Điểm vào | PUT /api/restaurants/{id}/edit |
| Tiền điều kiện | Tài khoản có quyền quản lý. Đã chọn một mã nhà hàng hiện có. |
| Luồng chính | 1. Tải thông tin hiện tại.<br>2. Sửa trường và lưu.<br>3. Đọc lại nhà hàng theo mã ban đầu. |
| Nhánh khác | Mã không tồn tại trả 404. Tên rỗng trả 400. Không chuyển thao tác sửa thành tạo mới. |
| Hậu điều kiện | HTTP 200. Giữ nguyên mã, phản ánh nội dung đã lưu. |
| Quy tắc | BR-02, BR-04   •   NFR-04, NFR-05 |
| Giao diện | UI-FR-11 |

### Cách kiểm tra

So sánh số bản ghi trước và sau. Với mã không tồn tại, kiểm tra repository không được gọi save.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-16, TC-17 |
| UT liên quan | UT-14, UT-15 |
| Kịch bản MU | — |

## UC-11 · FR-11 · Xóa nhà hàng

**04   /   USE CASE     •     UC-11     /     FR-11 · tr. 30**

Loại một nhà hàng được phép xóa khỏi danh mục.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Chủ quán |
| Điểm vào | DELETE /api/restaurants/{id}/delete |
| Tiền điều kiện | Chọn bản ghi thử độc lập không gắn dữ liệu cần giữ. Người dùng có quyền quản lý. |
| Luồng chính | 1. Chọn xóa trong khu vực quản lý.<br>2. Xác nhận.<br>3. Gửi yêu cầu và tải lại danh sách. |
| Nhánh khác | Hủy hộp thoại thì không gửi yêu cầu xóa. Mã không tồn tại trả 404. |
| Hậu điều kiện | Yêu cầu xóa hợp lệ trả 200. Tra cứu lại theo mã trả 404. |
| Quy tắc | BR-02   •   NFR-04, NFR-08 |
| Giao diện | UI-FR-11, UI-FR-13 |

### Cách kiểm tra

Chạy trên dữ liệu cô lập. Chưa dùng ca này để kết luận chính sách xóa dây chuyền khi còn món hoặc đơn tham chiếu.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-18, TC-19 |
| UT liên quan | UT-16, UT-17 |
| Kịch bản MU | — |

## UC-12 · FR-12 · Liệt kê món ăn

**04   /   USE CASE     •     UC-12     /     FR-12 · tr. 31**

Cho phép so sánh tên, giá và tồn kho của các món.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Khách hàng |
| Điểm vào | GET /api/dishes |
| Tiền điều kiện | Có quyền CUSTOMER. Mở /dishes hoặc chọn nhà hàng. |
| Luồng chính | 1. Tải danh sách món.<br>2. Lọc theo tên, thành phần hoặc nhà hàng.<br>3. Hiển thị giá và tình trạng còn hàng. |
| Nhánh khác | Không có kết quả thì cho đổi bộ lọc. Tồn bằng 0 phải hiển thị hết hàng. |
| Hậu điều kiện | HTTP 200. Danh sách phản ánh dữ liệu tại thời điểm lấy, không tự giữ phần. |
| Quy tắc | BR-02, BR-05   •   NFR-02, NFR-08 |
| Giao diện | UI-FR-07, UI-FR-08, UI-FR-10 |

### Cách kiểm tra

Đọc lại danh sách sau khi phiên khác đặt món. Thông tin trên thẻ đã mở trước đó không bảo đảm còn hàng.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-20 |
| UT liên quan | UT-18, UT-44 |
| Kịch bản MU | MU-02, MU-03 |

## UC-13 · FR-13 · Xem thông tin món

**04   /   USE CASE     •     UC-13     /     FR-13 · tr. 32**

Trả thông tin của một món theo mã.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Khách hàng |
| Điểm vào | GET /api/dishes/{id} |
| Tiền điều kiện | Có quyền đọc và mã món cần tra cứu. |
| Luồng chính | 1. Lấy mã từ danh mục.<br>2. Tìm món trong kho dữ liệu.<br>3. Trả các trường của món. |
| Nhánh khác | Mã không tồn tại trả 404. Thiếu phiên hợp lệ trả 401. |
| Hậu điều kiện | HTTP 200. Mã, giá và số lượng thuộc đúng món yêu cầu. |
| Quy tắc | BR-02   •   NFR-03, NFR-08 |
| Giao diện | UI-FR-08, UI-FR-10 |

### Cách kiểm tra

So sánh cùng mã trong danh sách và phản hồi riêng khi không có giao dịch xen giữa.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-21, TC-22 |
| UT liên quan | UT-19, UT-20 |
| Kịch bản MU | — |

## UC-14 · FR-14 · Xem chi tiết và nhà hàng

**04   /   USE CASE     •     UC-14     /     FR-14 · tr. 33**

Xem thông tin món cùng thông tin nhà hàng trong một lần tra cứu.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Khách hàng |
| Điểm vào | GET /api/dishes/{id}/details |
| Tiền điều kiện | Có phiên hợp lệ và mã món. |
| Luồng chính | 1. Chọn Details.<br>2. Dịch vụ lấy món và ánh xạ thông tin nhà hàng.<br>3. Hộp thoại trình bày chi tiết. |
| Nhánh khác | Mã không còn tồn tại trả 404. Đóng bằng Escape đưa tiêu điểm về vị trí trước đó. |
| Hậu điều kiện | HTTP 200 với đối tượng nhà hàng đi kèm. Không thay đổi kho. |
| Quy tắc | BR-02   •   NFR-04, NFR-08 |
| Giao diện | UI-FR-09, UI-FR-10 |

### Cách kiểm tra

Đối chiếu mã nhà hàng của món với thông tin hiển thị. Sau khi đóng hộp thoại, thử thao tác tiếp bằng bàn phím.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-23, TC-24 |
| UT liên quan | UT-19, UT-20, UT-45 |
| Kịch bản MU | — |

## UC-15 · FR-15 · Tạo món trong danh mục

**04   /   USE CASE     •     UC-15     /     FR-15 · tr. 34**

Đăng món mới cho nhà hàng hiện hữu.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Chủ quán |
| Điểm vào | POST /api/dishes/add |
| Tiền điều kiện | Quyền OWNER trở lên. Tên không trắng, giá hữu hạn lớn hơn 0, tồn nguyên không âm và mã nhà hàng dương. |
| Luồng chính | 1. Chọn nhà hàng.<br>2. Nhập tên, mô tả, giá và tồn.<br>3. Gửi biểu mẫu và tải lại danh sách. |
| Nhánh khác | Nhà hàng không tồn tại trả 404. Giá bằng 0 hoặc tồn âm trả 400. Khách không có quyền tạo món. |
| Hậu điều kiện | HTTP 200, có mã món mới. Tồn 0 được chấp nhận nhưng không cho đặt. |
| Quy tắc | BR-02, BR-04, BR-05   •   NFR-04, NFR-05 |
| Giao diện | UI-FR-11, UI-FR-12 |

### Cách kiểm tra

So sánh chủ quán tạo món với khách thêm món vào đơn. Đây là hai yêu cầu và hai quyền khác nhau.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-25, TC-26 |
| UT liên quan | UT-21, UT-46, UT-47 |
| Kịch bản MU | MU-11 |

> TC-48 là kiểm tra quyền, gắn với NFR-04.

## UC-16 · FR-16 · Cập nhật món có kiểm tra phiên bản

**04   /   USE CASE     •     UC-16     /     FR-16 · tr. 35**

Ngăn chỉnh sửa cũ ghi đè kho vừa thay đổi trên bản dùng chung.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Chủ quán |
| Điểm vào | PUT /api/dishes/{id}/edit |
| Tiền điều kiện | Đã tải món và phiên bản. Chế độ online yêu cầu If-Match chứa phiên bản được hiển thị. |
| Luồng chính | 1. Sửa giá hoặc số lượng.<br>2. Gửi dữ liệu kèm phiên bản.<br>3. Máy chủ so phiên bản hiện tại trước khi ghi. |
| Nhánh khác | Thiếu hoặc sai phiên bản trong chế độ online trả 409. Yêu cầu tải lại. Mã không tồn tại trả 404. |
| Hậu điều kiện | Khi hợp lệ, trả 200 và đọc lại được giá trị mới. Khi xung đột, không đổi tồn hiện tại. |
| Quy tắc | BR-02, BR-04, BR-06   •   NFR-02, NFR-04, NFR-05 |
| Giao diện | UI-FR-11, UI-FR-12 |

### Cách kiểm tra

Chủ quán mở lúc còn 8. Hai khách đặt còn 6. Gửi biểu mẫu cũ phải nhận 409 và kho vẫn là 6.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-27, TC-28 |
| UT liên quan | UT-22, UT-23, UT-48, UT-49, UT-50 |
| Kịch bản MU | MU-06, MU-11 |

## UC-17 · FR-17 · Xóa món

**04   /   USE CASE     •     UC-17     /     FR-17 · tr. 36**

Xóa món thử được chọn khỏi danh mục.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Chủ quán |
| Điểm vào | DELETE /api/dishes/{id}/delete |
| Tiền điều kiện | Đã xác thực quyền quản lý. Chọn món không gắn đơn cần giữ. |
| Luồng chính | 1. Chọn món.<br>2. Xác nhận xóa.<br>3. Gọi API và kiểm tra lại bằng mã. |
| Nhánh khác | Hủy xác nhận thì giữ món. Mã không tồn tại trả 404. Khách không có quyền xóa danh mục. |
| Hậu điều kiện | HTTP 200 cho lượt xóa hợp lệ. Đọc lại mã vừa xóa trả 404. |
| Quy tắc | BR-02   •   NFR-04, NFR-08 |
| Giao diện | UI-FR-11, UI-FR-13 |

### Cách kiểm tra

Đối chiếu một món khác vẫn còn. Trường hợp đang có đơn tham chiếu cần chính sách riêng trước khi chốt tiêu chí.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-29, TC-30 |
| UT liên quan | UT-24, UT-25 |
| Kịch bản MU | — |

## UC-18 · FR-18 · Lấy hoặc tạo đơn chờ

**04   /   USE CASE     •     UC-18     /     FR-18 · tr. 37**

Mỗi khách có tối đa một đơn PENDING tại một thời điểm.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Khách hàng |
| Điểm vào | GET /api/orders/pending |
| Tiền điều kiện | Tài khoản đã xác thực. Có thể chưa từng mở giỏ. |
| Luồng chính | 1. Mở giỏ.<br>2. Dịch vụ khóa lượt tra cứu theo người dùng, tìm đơn chờ.<br>3. Nếu chưa có thì tạo đơn trống. Nếu đã có thì trả lại đơn đó. |
| Nhánh khác | Nhiều yêu cầu đầu tiên của cùng khách phải hội tụ về cùng đơn. Khách khác không được đọc đơn này. |
| Hậu điều kiện | HTTP 200. Gọi lại khi chưa kết thúc vẫn nhận cùng đơn, không phát sinh dòng trùng. |
| Quy tắc | BR-01, BR-07   •   NFR-02, NFR-07 |
| Giao diện | UI-FR-14, UI-FR-16 |

### Cách kiểm tra

Gửi bốn lượt đọc đầu tiên đồng thời. Kiểm tra số dòng PENDING trong cơ sở dữ liệu. Bốn mã 200 chưa đủ chứng minh tính duy nhất.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-39 |
| UT liên quan | UT-31, UT-32, UT-33, UT-34, UT-35 |
| Kịch bản MU | MU-05, MU-08 |

## UC-19 · FR-19 · Giữ một phần trong đơn

**04   /   USE CASE     •     UC-19     /     FR-19 · tr. 38**

Thêm đúng một phần vào đơn của tài khoản hiện tại.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Khách hàng |
| Điểm vào | POST /api/dishes/{id}/add-to-order |
| Tiền điều kiện | Có phiên hợp lệ và món còn ít nhất một phần. Mỗi ý định mới trên giao diện dùng một khóa riêng. |
| Luồng chính | 1. Chọn Add to Order.<br>2. Máy chủ kiểm tra biên nhận và tồn.<br>3. Cập nhật đơn, giảm kho một và lưu kết quả. |
| Nhánh khác | Hết hàng theo UC-20. Mã món sai trả 404. Khi mất phản hồi, thử lại cùng khóa. Cùng khóa cho món khác trả 409. |
| Hậu điều kiện | HTTP 200. Tổng số phần tăng một, kho giảm một. Phát lại cùng khóa của cùng khách và món không trừ thêm. |
| Quy tắc | BR-01, BR-05, BR-07, BR-08   •   NFR-02, NFR-06, NFR-07 |
| Giao diện | UI-FR-14, UI-FR-16 |

### Cách kiểm tra

Đặt khi kho bằng 8. Chặn phản hồi sau khi đã ghi. Hai lượt gửi cùng khóa phải cho đúng một phần và kho bằng 7.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-31, TC-32, TC-34, TC-35 |
| UT liên quan | UT-26, UT-29, UT-51, UT-52 |
| Kịch bản MU | MU-02, MU-03, MU-10, MU-12 |

> MU-12 chỉ bảo đảm cho lượt gửi lại có khóa. Gửi yêu cầu mới với khóa khác là ý định mới.

## UC-20 · FR-20 · Từ chối đặt khi hết hàng

**04   /   USE CASE     •     UC-20     /     FR-20 · tr. 39**

Từ chối lượt đặt mới nếu số lượng tại lúc xử lý bằng 0.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Khách hàng |
| Điểm vào | POST /api/dishes/{id}/add-to-order |
| Tiền điều kiện | Món tồn tại. Kho đã hết hoặc vừa bị khách khác giữ phần cuối. |
| Luồng chính | 1. Gửi lượt đặt mới.<br>2. Máy chủ đọc tồn hiện hành.<br>3. Từ chối thao tác và thông báo hết món. |
| Nhánh khác | Ngay cả khi giao diện cũ còn hiển thị một phần, máy chủ không được trừ xuống âm. |
| Hậu điều kiện | HTTP 400 với món hết hàng. Số phần của khách bị từ chối không tăng và kho vẫn bằng 0. |
| Quy tắc | BR-05, BR-07   •   NFR-02, NFR-06 |
| Giao diện | UI-FR-08, UI-FR-16 |

### Cách kiểm tra

Hai khách cùng nhìn thấy một phần. Một nhận 200, một nhận 400. Không ấn định customer hay customer2 phải thắng.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-32, TC-33 |
| UT liên quan | UT-27, UT-29 |
| Kịch bản MU | MU-02, MU-10 |

## UC-21 · FR-21 · Bỏ một phần khỏi đơn

**04   /   USE CASE     •     UC-21     /     FR-21 · tr. 40**

Hoàn kho đúng một phần khi bỏ được một phần khỏi đơn chờ.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Khách hàng |
| Điểm vào | POST /api/dishes/{id}/remove-from-order |
| Tiền điều kiện | Món tồn tại. Xác định đơn của chính người gửi yêu cầu. |
| Luồng chính | 1. Chọn Remove.<br>2. Kiểm tra món có trong đơn.<br>3. Nếu có, bỏ một phần và tăng tồn một. |
| Nhánh khác | Nếu món đã bị gỡ ở thẻ khác, không tăng kho lần nữa. Mã món không tồn tại trả 404. |
| Hậu điều kiện | Số lượng trong đơn và tồn thay đổi ngược chiều khi xóa được. Không thay đổi khi món vắng mặt. |
| Quy tắc | BR-01, BR-07   •   NFR-02, NFR-06 |
| Giao diện | UI-FR-14, UI-FR-16 |

### Cách kiểm tra

Mở cùng giỏ ở hai thẻ. Xóa một phần từ thẻ thứ nhất rồi lặp lại trên thẻ cũ. Chỉ một lượt được hoàn kho.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-36, TC-37, TC-38 |
| UT liên quan | UT-28, UT-30, UT-53 |
| Kịch bản MU | — |

## UC-22 · FR-22 · Xác nhận đơn

**04   /   USE CASE     •     UC-22     /     FR-22 · tr. 41**

Chốt đơn đang chờ mà không trừ kho thêm lần nữa.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Khách hàng |
| Điểm vào | PUT /api/orders/pending/confirm |
| Tiền điều kiện | Có đơn PENDING không rỗng của người gọi. |
| Luồng chính | 1. Xem số lượng và tổng tiền.<br>2. Chọn xác nhận rồi chấp thuận.<br>3. Dịch vụ chuyển trạng thái sang CONFIRMED. |
| Nhánh khác | Đơn trống trả 400 và vẫn PENDING. Không có đơn chờ trả 404. |
| Hậu điều kiện | HTTP 200 và trạng thái CONFIRMED. Không còn dùng đơn đó làm đơn chờ. |
| Quy tắc | BR-01, BR-07, BR-09   •   NFR-06, NFR-07 |
| Giao diện | UI-FR-14, UI-FR-15, UI-FR-17 |

### Cách kiểm tra

Ghi tồn ngay trước và sau khi xác nhận. Tồn phải giữ nguyên vì số phần đã được giữ khi thêm món.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-40, TC-41, TC-42 |
| UT liên quan | UT-36, UT-37, UT-38, UT-42 |
| Kịch bản MU | — |

## UC-23 · FR-23 · Hủy đơn và hoàn kho

**04   /   USE CASE     •     UC-23     /     FR-23 · tr. 42**

Trả về kho toàn bộ số phần đã giữ của đơn bị hủy.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Khách hàng |
| Điểm vào | PUT /api/orders/pending/cancel |
| Tiền điều kiện | Có đơn PENDING không rỗng. Món có thể lặp nhiều lần trong đơn. |
| Luồng chính | 1. Chọn Cancel Order.<br>2. Xác nhận thao tác.<br>3. Tăng tồn theo từng lần xuất hiện của món và chuyển đơn sang CANCELED trong cùng giao dịch. |
| Nhánh khác | Đơn trống trả 400 và giữ PENDING. Không có đơn chờ trả 404. Không hoàn hàng của đơn khách khác. |
| Hậu điều kiện | HTTP 200, trạng thái CANCELED. Tổng số phần hoàn đúng bằng số phần đã giữ, kể cả khi cùng mã món. |
| Quy tắc | BR-01, BR-07, BR-09   •   NFR-02, NFR-06, NFR-07 |
| Giao diện | UI-FR-14, UI-FR-15, UI-FR-17 |

### Cách kiểm tra

Tồn 5, đặt hai phần còn 3. Hủy phải về 5. Nếu chỉ về 4 thì hệ thống đã đếm mã món thay vì số phần.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | TC-43, TC-44, TC-45 |
| UT liên quan | UT-39, UT-40, UT-41, UT-43 |
| Kịch bản MU | MU-04, MU-07 |

> TC-43 là trường hợp đối chiếu trong G8-27. Liên kết chuẩn là FR-23.

## UC-24 · FR-24 · Khởi tạo dữ liệu trình diễn

**04   /   USE CASE     •     UC-24     /     FR-24 · tr. 43**

Tạo bộ dữ liệu mẫu để các vai trò có thể thực hành trên cùng danh mục.

| Thành phần | Đặc tả |
| --- | --- |
| Tác nhân | Hệ thống |
| Điểm vào | DataInitializer · khi khởi động |
| Tiền điều kiện | Không dùng profile test. Cơ sở dữ liệu mới chưa có người dùng. Bản online có đủ thông tin cấu hình riêng. |
| Luồng chính | 1. Khởi động.<br>2. Kiểm tra cấu hình và dữ liệu đã có.<br>3. Nếu mới, tạo bốn tài khoản, mười nhà hàng và hai mươi món. |
| Nhánh khác | Đã có người dùng thì không gieo lại bộ mẫu. Bản online thiếu cấu hình cần thiết phải dừng thay vì tự chọn mật khẩu yếu. |
| Hậu điều kiện | Có customer, customer2, owner và admin. Bản dùng chung đọc lại dữ liệu trên cùng tệp sau khi khởi động lại. |
| Quy tắc | BR-10   •   NFR-09, NFR-11, NFR-12 |
| Giao diện | — |

### Cách kiểm tra

Kiểm tra riêng số lượng 4, 10, 20 trên cơ sở dữ liệu mới. MU-09 kiểm lưu dữ liệu, không thay thế bài kiểm đếm toàn bộ dữ liệu mẫu.

| Truy vết | Mã đối chiếu |
| --- | --- |
| TC chính | Chưa có mã chính |
| UT liên quan | — |
| Kịch bản MU | MU-01, MU-09 |

> Chưa có TC chuyên biệt trong ma trận 50 ca. Kế hoạch kiểm đếm là đề xuất bổ sung.

## Giữ phần khi đặt món

**05   /   QUY TRÌNH NGHIỆP VỤ · tr. 44**

Tồn kho hiển thị giúp khách lựa chọn. Quyết định chấp nhận dựa trên kho tại thời điểm máy chủ xử lý.

![Quyết định cho một lượt thêm mới khi đã qua bước kiểm tra khóa](SRS_V3/activity.png)

| Trạng thái | Kết quả của một lượt đặt mới |
| --- | --- |
| Tồn bằng 0 | Từ chối. Không tạo thêm phần. Nếu danh mục còn hiển thị số cũ, yêu cầu tải lại để đối chiếu. |
| Tồn bằng 1 | Chấp nhận đúng một lần và đưa tồn về 0. Lượt đặt độc lập tiếp theo bị từ chối. |
| Tồn lớn hơn 1 | Giảm một sau mỗi lần thêm thành công. Kiểm tra số phần trong từng giỏ, không chỉ tổng tồn. |

> Kiểm tra lặp lại với hai khách. Khi cùng đặt món cuối, kết quả phải độc lập với danh tính người được xử lý trước.

## Từ giỏ hàng đến kết thúc đơn

**05   /   QUY TRÌNH NGHIỆP VỤ · tr. 45**

Đơn chỉ có thể chuyển sang một trạng thái kết thúc. Đọc giỏ sau đó có thể tạo một đơn chờ mới.

![Trạng thái đơn và các điều kiện chuyển](SRS_V3/states.png)

| Sự kiện | Điều kiện | Tác động lên tồn |
| --- | --- | --- |
| Thêm một phần | Món còn hàng | Giảm 1 |
| Bỏ một phần | Món đang có trong đơn | Tăng 1 |
| Xác nhận | Đơn chờ có món | Không đổi |
| Hủy | Đơn chờ có món | Tăng theo số phần từng món |
| Kết thúc khi rỗng | Đơn chờ không có món | Không đổi, trả 400 |

> Phân biệt không tìm thấy đơn chờ (404) với tìm thấy đơn chờ nhưng rỗng (400). Hai tình huống có cùng thay đổi tồn bằng 0.

## Khi hai phiên cùng sửa dữ liệu

**05   /   QUY TRÌNH NGHIỆP VỤ · tr. 46**

Ví dụ cố định hai khách A, B và một chủ quán. Mỗi dòng tiếp tục trạng thái của dòng trước.

| Bước | Thao tác | Kho | Giỏ A | Giỏ B |
| --- | --- | --- | --- | --- |
| 1 | Chủ quán mở biểu mẫu ở phiên bản v. | 8 | 0 | 0 |
| 2 | A thêm một phần. | 7 | 1 | 0 |
| 3 | B thêm một phần. | 6 | 1 | 1 |
| 4 | Chủ quán lưu phiên bản v và nhận 409. | 6 | 1 | 1 |
| 5 | A hủy đơn, B giữ nguyên. | 7 | 0 | 1 |
| 6 | B hủy nốt phần còn lại. | 8 | 0 | 0 |

### Cách xử lý xung đột

Giao diện không được gửi lại biểu mẫu cũ sau lỗi 409. Chủ quán tải lại, đọc số lượng mới và quyết định giá trị muốn lưu. Đây là một lần sửa chủ động, khác với khôi phục phản hồi của cùng một lượt đặt món.

### Nếu mất mạng giữa chừng

Khi thêm món có khóa, khách có thể gửi lại cùng khóa sau lỗi truyền nhận. Dịch vụ trả lại phản hồi đã lưu cho cùng tài khoản và món. Kết quả được lưu phản ánh thời điểm giao dịch gốc. Để xem giỏ hiện tại, tải lại đơn chờ.

> Đối chiếu MU-03, MU-04, MU-06 và MU-12. Mỗi ca tự chuẩn bị dữ liệu. Bảng trên minh họa các quy tắc, không phải bản ghi thời gian của một lần chạy.

## Mô hình lớp nghiệp vụ

**06   /   MÔ HÌNH HỆ THỐNG · tr. 47**

Sơ đồ rút gọn nhấn mạnh liên kết cần thiết để xác định người giữ món và cách hoàn kho.

![Các lớp miền và biên nhận của thao tác thêm món](SRS_V3/entities.png)

| Liên kết | Ý nghĩa khi kiểm thử |
| --- | --- |
| User → Order | Một người có nhiều đơn theo thời gian nhưng tối đa một đơn chờ. Truy vấn theo người dùng và trạng thái. |
| Restaurant → Dish | Một nhà hàng có thể gắn nhiều món. Khi tạo hoặc sửa món phải kiểm tra nhà hàng đích. |
| Order → Dish | Một mã món có thể xuất hiện nhiều lần. Khi hủy, mỗi lần xuất hiện tương ứng với một phần được trả. |
| AdditionReceipt | Gắn khóa với tên người dùng, mã món và phản hồi đã lưu. Không dùng khóa của người khác để lấy phản hồi. |

## Xác thực và nhận diện

**06   /   SƠ ĐỒ TUẦN TỰ · tr. 48**

UC-03 và UC-06 • Người dùng đã qua cổng phòng nếu dùng bản chia sẻ.

![Đăng nhập thành công và đọc danh tính](SRS_V3/signin.png)

### Nhánh thay thế

Nếu sai thông tin thì dừng ở phản hồi 401, không cấp token. API /me cần danh tính hợp lệ. Không dùng quyền hiển thị trên trình duyệt thay cho kiểm tra phía máy chủ.

> Đối chiếu TC-04, TC-05, TC-06 và TC-10. Phân biệt token được cấp với việc người dùng có quyền sửa danh mục.

## Tranh mua phần cuối

**06   /   SƠ ĐỒ TUẦN TỰ · tr. 49**

UC-19 và UC-20 • Mỗi khách đã tải trang khi kho còn một phần.

![Một thứ tự xử lý hợp lệ khi hai phiên cùng đặt](SRS_V3/race.png)

### Nhánh thay thế

Trong thứ tự ngược lại, B nhận 200 và A nhận 400. Hai kết quả đều đúng khi tổng số phần được giữ bằng một và kho không âm.

> MU-02 ngày 22/12 ghi nhận customer thắng, ngày 23/12 là customer2. Không viết assertion cố định tên khách thắng.

## Hủy đơn chứa món lặp

**06   /   SƠ ĐỒ TUẦN TỰ · tr. 50**

UC-23 • Hai phần của cùng món đã đưa tồn từ 5 xuống 3.

![Hoàn hai phần và kết thúc đơn trong cùng giao dịch](SRS_V3/restore.png)

### Nhánh thay thế

Nếu thao tác không hoàn tất, không để lại trạng thái đơn đã hủy nhưng kho chỉ được hoàn một phần. Đơn rỗng bị từ chối trước khi thay đổi kho.

> UT-39 kiểm ở lớp dịch vụ. TC-43 kiểm dữ liệu lưu sau lời gọi API. UI-11 minh họa cùng quy tắc với kho ban đầu 50.

## Phát lại yêu cầu có khóa

**06   /   SƠ ĐỒ TUẦN TỰ · tr. 51**

UC-19 • Phản hồi đầu tiên bị mất sau khi máy chủ đã ghi giao dịch.

![Trả kết quả cũ cho cùng một ý định đặt món](SRS_V3/retry.png)

### Nhánh thay thế

Nếu khóa đã tồn tại nhưng mã món khác, trả 409. Không có khóa thì dịch vụ không thể đảm bảo loại trùng. Nhấn thêm lần mới tạo khóa mới.

> MU-12 giữ kho bằng 7 sau hai lượt gửi từ cùng ý định. MU-09 kiểm tra lại trên cùng tệp sau khi khởi động lại.

## Đăng nhập

**07   /   GIAO DIỆN · tr. 52**

Người chưa đăng nhập    /    /login    /    FreshPlate trên Microsoft Edge

![Đăng nhập • bản online chạy cục bộ ngày 24/12/2026](SRS_V3/login.png)

### Thao tác chính

Nhập tên và mật khẩu. Mã phòng được nhập ở bước trước. Từ trang này, người chưa có tài khoản có thể chuyển sang đăng ký.

### Cách nhận biết kết quả đúng

Khi dữ liệu sai, người dùng vẫn có thể sửa và thử lại. Khi thành công, thanh điều hướng phản ánh đúng vai trò và trình duyệt tải dữ liệu của phiên.

> UI-FR-01…05 • TC-04…06 • MU-01

## Danh sách nhà hàng

**07   /   GIAO DIỆN · tr. 53**

Khách hàng    /    /restaurants    /    FreshPlate trên Microsoft Edge

![Danh sách nhà hàng • bản online chạy cục bộ ngày 24/12/2026](SRS_V3/restaurants.png)

### Thao tác chính

Duyệt thẻ nhà hàng, thu hẹp danh sách bằng ô tìm kiếm và mở nơi muốn xem. Thông tin có thể khác khi chủ quán vừa cập nhật danh mục.

### Cách nhận biết kết quả đúng

Sau khi chọn nhà hàng, đối chiếu mã trong đường dẫn /restaurants/:id với dữ liệu trả về. Xóa bộ lọc phải phục hồi danh sách đầy đủ.

> UI-FR-06, 07 • TC-11…13

## Thực đơn

**07   /   GIAO DIỆN · tr. 54**

Khách hàng    /    /dishes    /    FreshPlate trên Microsoft Edge

![Thực đơn • bản online chạy cục bộ ngày 24/12/2026](SRS_V3/dishes.png)

### Thao tác chính

Tìm theo tên hoặc thành phần, chọn nhà hàng, mở chi tiết hoặc thêm một phần. Nút thêm vào đơn không tạo món trong danh mục.

### Cách nhận biết kết quả đúng

So sánh tên, giá, nhãn tồn kho và số đếm giỏ trước và sau thao tác. Khi mất phản hồi, hệ thống có thể thử lại cùng khóa một lần.

> UI-FR-08…10, 16 • TC-20…24, TC-31…35

## Đơn đang chờ

**07   /   GIAO DIỆN · tr. 55**

Khách hàng    /    /order    /    FreshPlate trên Microsoft Edge

![Đơn đang chờ • bản online chạy cục bộ ngày 24/12/2026](SRS_V3/order.png)

### Thao tác chính

Xem số lượng, giá từng phần, thành tiền và tổng đơn. Bỏ một phần hoặc chọn xác nhận, hủy đơn. Các bước kết thúc cần sự chấp thuận.

### Cách nhận biết kết quả đúng

Đóng hộp thoại không làm đổi trạng thái. Sau khi hủy thành công, kiểm tra lại tồn từ danh mục. Lần tải tiếp theo có thể mở một đơn chờ mới.

> UI-FR-14…17 • TC-36…45 • MU-04, 07

## Quản lý danh mục

**07   /   GIAO DIỆN · tr. 56**

Chủ quán    /    /manage    /    FreshPlate trên Microsoft Edge

![Quản lý danh mục • bản online chạy cục bộ ngày 24/12/2026](SRS_V3/manage.png)

### Thao tác chính

Chuyển giữa nhà hàng và món. Thêm, sửa hoặc yêu cầu xóa bản ghi. Chỉ sử dụng bản ghi thử khi trình diễn thao tác xóa.

### Cách nhận biết kết quả đúng

Đối chiếu phiên bản trước khi chỉnh số lượng món. Nếu có người đặt trong lúc biểu mẫu đang mở, tải lại dữ liệu sau lỗi xung đột.

> UI-FR-11…13 • TC-14…19, TC-25…30 • MU-06

## Tra cứu tài khoản

**07   /   GIAO DIỆN · tr. 57**

Quản trị viên    /    /admin/users    /    FreshPlate trên Microsoft Edge

![Tra cứu tài khoản • bản online chạy cục bộ ngày 24/12/2026](SRS_V3/admin-users.png)

### Thao tác chính

Nhập tên tài khoản để tra cứu. Không hiển thị mật khẩu, JWT hay mã phòng. Hình sử dụng trạng thái chưa nhập để tránh lộ thông tin cá nhân.

### Cách nhận biết kết quả đúng

Lặp cùng yêu cầu trên tài khoản chủ quán và quản trị viên. Phản hồi 403 ở chủ quán và 200 ở quản trị viên với tên tồn tại là hai kết quả mong đợi.

> UI-FR-18 • TC-07…09 • MU-11

## Tài khoản và nhà hàng

**08   /   TRUY VẾT · tr. 58**

Liên kết TC từ RTM gốc. Các cột UT và MU là đối chiếu bổ sung theo hành vi, không thay nhãn chuẩn.

| FR / UC | Chức năng | TC chính | UT liên quan | MU |
| --- | --- | --- | --- | --- |
| 01 | Đăng ký tài khoản | 01 | 01, 02 | 09 |
| 02 | Từ chối tên trùng | 02 | 02 | - |
| 03 | Đăng nhập | 04, 06 | 03, 04, 05, 54, 55, 56 | 01, 09 |
| 04 | Từ chối mật khẩu sai | 05 | 04, 05 | - |
| 05 | Tra cứu người dùng | 07, 08, 09 | 06, 07 | 11 |
| 06 | Nhận diện phiên hiện tại | 10 | 06, 07, 08, 09 | 01, 05 |
| 07 | Liệt kê nhà hàng | 11 | 10 | - |
| 08 | Xem một nhà hàng | 12, 13 | 11, 12 | - |
| 09 | Thêm nhà hàng | 14 | 13 | - |
| 10 | Sửa nhà hàng | 16, 17 | 14, 15 | - |
| 11 | Xóa nhà hàng | 18, 19 | 16, 17 | - |
| 12 | Liệt kê món ăn | 20 | 18, 44 | 02, 03 |

### Đọc bảng

Các cột dùng phần số. Ví dụ dòng 01 là FR-01 và UC-01. TC-03 và TC-15 thuộc NFR-05 trong RTM, dù được thực hiện qua hai chức năng khác nhau.

> Các mã không có ca chính không được tính là đã phủ chỉ nhờ một liên kết bổ sung. Xem phiếu UC để đọc điều kiện trước và sau.

## Món ăn và vòng đời đơn

**08   /   TRUY VẾT · tr. 59**

Liên kết TC từ RTM gốc. Các cột UT và MU là đối chiếu bổ sung theo hành vi, không thay nhãn chuẩn.

| FR / UC | Chức năng | TC chính | UT liên quan | MU |
| --- | --- | --- | --- | --- |
| 13 | Xem thông tin món | 21, 22 | 19, 20 | - |
| 14 | Xem chi tiết và nhà hàng | 23, 24 | 19, 20, 45 | - |
| 15 | Tạo món trong danh mục | 25, 26 | 21, 46, 47 | 11 |
| 16 | Cập nhật món có kiểm tra phiên bản | 27, 28 | 22, 23, 48, 49, 50 | 06, 11 |
| 17 | Xóa món | 29, 30 | 24, 25 | - |
| 18 | Lấy hoặc tạo đơn chờ | 39 | 31, 32, 33, 34, 35 | 05, 08 |
| 19 | Giữ một phần trong đơn | 31, 32, 34, 35 | 26, 29, 51, 52 | 02, 03, 10, 12 |
| 20 | Từ chối đặt khi hết hàng | 32, 33 | 27, 29 | 02, 10 |
| 21 | Bỏ một phần khỏi đơn | 36, 37, 38 | 28, 30, 53 | - |
| 22 | Xác nhận đơn | 40, 41, 42 | 36, 37, 38, 42 | - |
| 23 | Hủy đơn và hoàn kho | 43, 44, 45 | 39, 40, 41, 43 | 04, 07 |
| 24 | Khởi tạo dữ liệu trình diễn | — | - | 01, 09 |

### Đọc bảng

TC-32 có hai nhãn FR-19 và FR-20. FR-24 chưa có nhãn chính trong TC-01…50. MU-01 và MU-09 chỉ cung cấp bằng chứng liên quan, không xác nhận đầy đủ số lượng dữ liệu mẫu.

> Các mã không có ca chính không được tính là đã phủ chỉ nhờ một liên kết bổ sung. Xem phiếu UC để đọc điều kiện trước và sau.

## Đối chiếu 12 kịch bản nhiều người dùng

**08   /   TRUY VẾT · tr. 60**

Các kịch bản dùng nhiều lớp kiểm tra. Không cộng số ca MU vào tổng bài JUnit, HTTP và Vitest.

| Mã | Đối chiếu | Điều kiện quan sát |
| --- | --- | --- |
| MU-01 | FR-03, 06 | Bốn phiên nhận đúng hai khách, một chủ quán và một quản trị viên. |
| MU-02 | FR-19, 20 | Một phần cuối, hai lượt đặt. Một mã 200, một mã 400, tồn 0. |
| MU-03 | FR-19 | Cả hai lượt đặt thành công khi còn đủ. Kho từ 8 xuống 6. |
| MU-04 | FR-23 | Khách A hủy, khách B giữ một phần. Kho còn 7. |
| MU-05 | FR-18, NFR-04 | Thay tên truy vấn không đổi chủ giỏ. Truy cập trực tiếp trái quyền nhận 403. |
| MU-06 | FR-16 | Từ chối cập nhật cũ với 409. Kho giữ nguyên 6. |
| MU-07 | FR-23, NFR-06 | Hai khách hủy, cả hai phần được trả. Kho về 8. |
| MU-08 | FR-18, NFR-07 | Bốn lượt mở đầu của cùng khách không tạo đơn chờ trùng. |
| MU-09 | NFR-11 | Khởi động lại bằng cùng tệp. Đăng nhập được, còn một phần và tồn 7. |
| MU-10 | FR-19, 20 | Mười hai yêu cầu với kho 8. Tám đạt, bốn bị từ chối, tồn 0. |
| MU-11 | NFR-04 | Khách sửa món và chủ quán tra cứu đều nhận 403. Quản trị viên tra cứu nhận 200. |
| MU-12 | FR-19, NFR-02 | Mất phản hồi sau ghi. Gửi cùng khóa hai lần chỉ giữ một phần. |

> Đối chiếu 01_Labs/MultiUser/Run_2026-12-23/results.json. Các con số trên dùng dữ liệu thử đã thiết lập, không phải số lượng bắt buộc trên mọi hệ thống.

## Phạm vi kiểm chứng và nguồn

**08   /   TRUY VẾT · tr. 61**

Người đọc có thể tái lập phép đối chiếu mà không thay dữ liệu ngày 18/12/2026.

### Chuẩn đối chiếu G8-27

Bộ thí nghiệm chứa 50 ca và 51 liên kết chính đến 26 trong 37 mã backend. Có 23 FR và 3 NFR có ít nhất một liên kết. NFR-03 gắn TC-46, 47. NFR-04 gắn TC-48, 49, 50. NFR-05 gắn TC-03, 15. Các ca UI và MU không nằm trong tập chấm gốc.

Phương án B nhận tên ca và kết quả mong đợi. Mô hình tìm đúng 21/51 liên kết. Với TC-43, đối chiếu điều kiện hoàn kho theo từng phần của FR-23 thay vì giữ hai mã ngoài chuẩn là FR-18 và NFR-07.

| Nguồn | Cách sử dụng |
| --- | --- |
| Mã ứng dụng | GitHub Wisee24/food-delivery-app, mốc f5e7211. Đối chiếu controller, dịch vụ đơn hàng, cấu hình bảo mật và DataInitializer. |
| Lab 1 và 2 | Mở bảng SRS_V3 trong workbook hoặc tra mã ở Test case List, RTM và FunctionList. Giữ nguyên mã TC và UT. |
| Lab 3 và 4 | Xem Lab3_Execution, hai sổ lỗi, kết quả HTTP và JUnit. Phân biệt sự cố đã đóng với ca chỉ mới kiểm lại. |
| G8-27 | Mở 04_G8-27/Experiment/PAPER.md. Dữ liệu chuẩn nằm trong reference.json. Chạy verify.py để chấm lại 100 phản hồi đã lưu. |

> Bản này có sử dụng AI để tổng hợp và đối chiếu. Các điểm còn cần xác nhận gồm tải thực tế, di chuyển dữ liệu cũ, xóa bản ghi có liên kết và triển khai nhiều máy chủ. Chưa có phê duyệt nghiệm thu độc lập.
