-- H2 初始数据：admin / Admin@123456，test / Test@123456（已禁用），密码均为 MD5、区分大小写
MERGE INTO employee (id, name, username, password, phone, sex, id_number, status, create_time, update_time, create_user, update_user)
KEY (id)
VALUES (1, '管理员', 'admin', '0f2797f2182804d0cc7f0b85d254c146', '13812312312', '1', '110101199001010047', 1, '2026-11-24 10:00:00', '2026-11-24 10:00:00', 1, 1);

MERGE INTO employee (id, name, username, password, phone, sex, id_number, status, create_time, update_time, create_user, update_user)
KEY (id)
VALUES (2, '测试员工', 'test', 'aff8c7c4f8d9fab3bb7322ea79cc5170', '13800000000', '1', '110101199001010011', 0, '2026-11-24 10:00:00', '2026-11-24 10:00:00', 1, 1);

-- 分类初始数据：type 1 菜品分类，2 套餐分类
MERGE INTO category (id, type, name, sort, create_time, update_time, create_user, update_user)
KEY (id)
VALUES (1397844263642378242, 1, '酒水饮料', 10, '2026-11-24 10:00:00', '2026-11-24 10:00:00', 1, 1);
MERGE INTO category (id, type, name, sort, create_time, update_time, create_user, update_user)
KEY (id)
VALUES (1397844303408574465, 1, '传统主食', 20, '2026-11-24 10:00:00', '2026-11-24 10:00:00', 1, 1);
MERGE INTO category (id, type, name, sort, create_time, update_time, create_user, update_user)
KEY (id)
VALUES (1397844339607359490, 1, '川湘菜', 30, '2026-11-24 10:00:00', '2026-11-24 10:00:00', 1, 1);
MERGE INTO category (id, type, name, sort, create_time, update_time, create_user, update_user)
KEY (id)
VALUES (1397844355637895169, 2, '商务套餐', 10, '2026-11-24 10:00:00', '2026-11-24 10:00:00', 1, 1);
MERGE INTO category (id, type, name, sort, create_time, update_time, create_user, update_user)
KEY (id)
VALUES (1397844370818252802, 2, '人气套餐', 20, '2026-11-24 10:00:00', '2026-11-24 10:00:00', 1, 1);


-- 菜品
MERGE INTO dish (id,name,category_id,price,image,description,status,sort,create_time,update_time,create_user,update_user,is_deleted) KEY(id) VALUES
 (101,'水煮鱼',1397844339607359490,58.00,NULL,'麻辣鲜香，选用新鲜草鱼',1,10,'2026-11-24 10:00:00','2026-11-24 10:00:00',1,1,0);
MERGE INTO dish (id,name,category_id,price,image,description,status,sort,create_time,update_time,create_user,update_user,is_deleted) KEY(id) VALUES
 (102,'毛血旺',1397844339607359490,46.00,NULL,'重庆风味，麻辣过瘾',1,20,'2026-11-24 10:00:00','2026-11-24 10:00:00',1,1,0);
MERGE INTO dish (id,name,category_id,price,image,description,status,sort,create_time,update_time,create_user,update_user,is_deleted) KEY(id) VALUES
 (103,'扬州炒饭',1397844303408574465,22.00,NULL,'粒粒分明，配料丰富',1,30,'2026-11-24 10:00:00','2026-11-24 10:00:00',1,1,0);
MERGE INTO dish (id,name,category_id,price,image,description,status,sort,create_time,update_time,create_user,update_user,is_deleted) KEY(id) VALUES
 (104,'手工水饺',1397844303408574465,18.00,NULL,'现包现煮，皮薄馅大',0,40,'2026-11-24 10:00:00','2026-11-24 10:00:00',1,1,0);
MERGE INTO dish (id,name,category_id,price,image,description,status,sort,create_time,update_time,create_user,update_user,is_deleted) KEY(id) VALUES
 (105,'柠檬茶',1397844263642378242,9.90,NULL,'解腻首选',1,50,'2026-11-24 10:00:00','2026-11-24 10:00:00',1,1,0);

-- 口味
MERGE INTO dish_flavor (id,dish_id,name,value) KEY(id) VALUES (201,101,'辣度','["不辣","微辣","中辣","重辣"]');
MERGE INTO dish_flavor (id,dish_id,name,value) KEY(id) VALUES (202,101,'忌口','["不要葱","不要姜","不要蒜"]');
MERGE INTO dish_flavor (id,dish_id,name,value) KEY(id) VALUES (203,102,'辣度','["微辣","中辣","重辣"]');

-- 套餐
MERGE INTO setmeal (id,category_id,name,price,status,code,description,image,sort,create_time,update_time,create_user,update_user,is_deleted) KEY(id) VALUES
 (301,1397844355637895169,'双人商务套餐',88.00,1,'SW001','两荤一素，适合两人午餐',NULL,10,'2026-11-24 10:00:00','2026-11-24 10:00:00',1,1,0);
MERGE INTO setmeal (id,category_id,name,price,status,code,description,image,sort,create_time,update_time,create_user,update_user,is_deleted) KEY(id) VALUES
 (302,1397844370818252802,'人气单人餐',36.00,1,'RQ001','招牌组合，回头客首选',NULL,20,'2026-11-24 10:00:00','2026-11-24 10:00:00',1,1,0);

MERGE INTO setmeal_dish (id,setmeal_id,dish_id,name,price,copies) KEY(id) VALUES (401,301,101,'水煮鱼',58.00,1);
MERGE INTO setmeal_dish (id,setmeal_id,dish_id,name,price,copies) KEY(id) VALUES (402,301,103,'扬州炒饭',22.00,2);
MERGE INTO setmeal_dish (id,setmeal_id,dish_id,name,price,copies) KEY(id) VALUES (403,302,102,'毛血旺',46.00,1);
MERGE INTO setmeal_dish (id,setmeal_id,dish_id,name,price,copies) KEY(id) VALUES (404,302,105,'柠檬茶',9.90,1);

-- 用户端
MERGE INTO "user" (id,name,phone,sex,id_number,avatar,status,create_time,update_time) KEY(id) VALUES
 (501,'测试用户','13800138000','1',NULL,NULL,1,'2026-11-24 10:00:00','2026-11-24 10:00:00');

MERGE INTO address_book (id,user_id,consignee,sex,phone,province_code,province_name,city_code,city_name,district_code,district_name,detail,label,is_default,create_time,update_time,is_deleted) KEY(id) VALUES
 (601,501,'张三','1','13800138000','440000','广东省','440300','深圳市','440305','南山区','科技园路 1 号 3 栋 501','公司',1,'2026-11-24 10:00:00','2026-11-24 10:00:00',0);

-- 订单
MERGE INTO orders (id,number,status,user_id,address_book_id,order_time,checkout_time,pay_method,amount,remark,phone,address,user_name,consignee,delivery_status,pack_amount,tableware_number,tableware_status) KEY(id) VALUES
 (701,'202611240001',5,501,601,'2026-11-24 11:20:00','2026-11-24 11:21:00',1,104.00,'不要辣','13800138000','广东省深圳市南山区科技园路 1 号 3 栋 501','测试用户','张三',1,2,2,1);
MERGE INTO orders (id,number,status,user_id,address_book_id,order_time,checkout_time,pay_method,amount,remark,phone,address,user_name,consignee,delivery_status,pack_amount,tableware_number,tableware_status) KEY(id) VALUES
 (702,'202611240002',2,501,601,'2026-11-24 12:05:00',NULL,1,36.00,'','13800138000','广东省深圳市南山区科技园路 1 号 3 栋 501','测试用户','张三',1,2,1,1);

MERGE INTO order_detail (id,name,image,order_id,dish_id,setmeal_id,dish_flavor,number,amount) KEY(id) VALUES (801,'水煮鱼',NULL,701,101,NULL,'微辣',1,58.00);
MERGE INTO order_detail (id,name,image,order_id,dish_id,setmeal_id,dish_flavor,number,amount) KEY(id) VALUES (802,'扬州炒饭',NULL,701,103,NULL,NULL,2,44.00);
MERGE INTO order_detail (id,name,image,order_id,dish_id,setmeal_id,dish_flavor,number,amount) KEY(id) VALUES (803,'人气单人餐',NULL,702,NULL,302,NULL,1,36.00);
