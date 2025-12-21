# سیستم سفارش غذا
یک سیستم مدیریت سفارش غذا با استفاده از تلگرام و API برای کاربران و مدیران

این پروژه به کاربران اجازه می‌دهد سفارش غذا ثبت کنند و وضعیت سفارش را مشاهده کنند .
ویژگی‌ها:
- ثبت سفارش از طریق ربات تلگرام
- مدیریت غذاها توسط مدیر
- مشاهده وضعیت سفارش‌ها
  
  فناوری های استفاده شده:
- Java 21
- Spring Boot 3.5.6
- MySQL
- Spring Security
- JWT Authentication
- Swagger/OpenAPI

برای بخش integration test یک فایل application-test.properties نوشته شده با دیتابیس جدا

نصب و راه اندازی:

1. نصب MySQL و ایجاد دیتابیس food_service و food_service_test 
2. تنظیم فایل application.properties و applicatioon-test.properties

نکته: قبل از هر کاری در برنامه لاگین کرده و توکن jwt رو در هدر authorization قرار بدید.

برنامه روی پورت 8081 اجرا میشه 

 آدرس ربات تلگرام: Food6421_bot
 نحوه استفاده از ربات تلگرام:
 دستور /start رو وارد کنید.
 نام غذا رو انتخاب کنید.
 تعداد رو وارد کنید.
 وضعیت سفارش رو تعیین کنید(تایید یا عدم تایید)
 برای مشاهده جزئیات سفارش دستور /status را وارد کنید.

نکته 2: سیستم باید به VPN وصل باشد(برای ارتباط با Telegram Bot API) .

توضیح api ها: (مثال تمامی API ها به صورت postman collection در قالب فایل json با نام Food service.postman_collection.json در github repository در دسترس است) 

بخش Food controller 
  - Endpoint: POST /api/admin/foods/save
  ذخیره غذای جدید در دیتابیس
  - Endpoint: PUT /api/admin/foods/update
  آپدیت یک غذای موجود در دیتابیس
  - Endpoint: GET /api/admin/foods/find-by-name
  یافتن یک غذا بر اساس نام آن
  - Endpoint: DELETE /api/admin/foods/delete
  حذف یک غذا با استفاده از شناسه آن


  بخش Order controller:
  
  - Endpoint: POST /api/admin/orders/search-orders
  جستجو بین سفارش ها بر اساس چندین پارامتر
  - Endpoint: GET /api/admin/orders/find-all-orders
  یافتن تمامی سفارش های موجود
  - Endpoint: GET /api/admin/orders/food-count
  نمایش تعداد دفعاتی که یک غذا سفارش داده شده


