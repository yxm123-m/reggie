-- H2 内存库结构（仅用于 h2 profile 快速体验，与 MySQL 中的 employee 表一致）
CREATE TABLE IF NOT EXISTS employee (
  id BIGINT NOT NULL,
  name VARCHAR(32) NOT NULL,
  username VARCHAR(32) NOT NULL,
  password VARCHAR(64) NOT NULL,
  phone VARCHAR(11) NOT NULL,
  sex CHAR(2) NOT NULL,
  id_number VARCHAR(18) NOT NULL,
  status INT NOT NULL DEFAULT 1,
  create_time TIMESTAMP NOT NULL,
  update_time TIMESTAMP NOT NULL,
  create_user BIGINT NOT NULL,
  update_user BIGINT NOT NULL,
  PRIMARY KEY (id)
);
CREATE UNIQUE INDEX IF NOT EXISTS idx_username ON employee (username);

CREATE TABLE IF NOT EXISTS category (
  id BIGINT NOT NULL,
  type INT,
  name VARCHAR(64) NOT NULL,
  sort INT NOT NULL DEFAULT 0,
  create_time TIMESTAMP NOT NULL,
  update_time TIMESTAMP NOT NULL,
  create_user BIGINT NOT NULL,
  update_user BIGINT NOT NULL,
  PRIMARY KEY (id)
);
CREATE UNIQUE INDEX IF NOT EXISTS idx_category_name ON category (name);

CREATE TABLE IF NOT EXISTS dish (
  id BIGINT NOT NULL, name VARCHAR(64) NOT NULL, category_id BIGINT NOT NULL,
  price DECIMAL(10,2), image VARCHAR(255), description VARCHAR(255),
  status INT DEFAULT 1, sort INT DEFAULT 0,
  create_time TIMESTAMP NOT NULL, update_time TIMESTAMP NOT NULL,
  create_user BIGINT NOT NULL, update_user BIGINT NOT NULL, is_deleted INT DEFAULT 0,
  PRIMARY KEY (id)
);
CREATE UNIQUE INDEX IF NOT EXISTS idx_dish_name ON dish (name);

CREATE TABLE IF NOT EXISTS dish_flavor (
  id BIGINT NOT NULL, dish_id BIGINT NOT NULL, name VARCHAR(64), value VARCHAR(500),
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS setmeal (
  id BIGINT NOT NULL, category_id BIGINT NOT NULL, name VARCHAR(64) NOT NULL,
  price DECIMAL(10,2) NOT NULL, status INT DEFAULT 1, code VARCHAR(32),
  description VARCHAR(255), image VARCHAR(255), sort INT DEFAULT 0,
  create_time TIMESTAMP NOT NULL, update_time TIMESTAMP NOT NULL,
  create_user BIGINT NOT NULL, update_user BIGINT NOT NULL, is_deleted INT DEFAULT 0,
  PRIMARY KEY (id)
);
CREATE UNIQUE INDEX IF NOT EXISTS idx_setmeal_name ON setmeal (name);

CREATE TABLE IF NOT EXISTS setmeal_dish (
  id BIGINT NOT NULL, setmeal_id BIGINT, dish_id BIGINT,
  name VARCHAR(32), price DECIMAL(10,2), copies INT,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS orders (
  id BIGINT NOT NULL, number VARCHAR(50), status INT NOT NULL DEFAULT 1,
  user_id BIGINT NOT NULL, address_book_id BIGINT NOT NULL,
  order_time TIMESTAMP NOT NULL, checkout_time TIMESTAMP, pay_method INT NOT NULL DEFAULT 1,
  amount DECIMAL(10,2) NOT NULL, remark VARCHAR(100), phone VARCHAR(11), address VARCHAR(255),
  user_name VARCHAR(32), consignee VARCHAR(32), cancel_reason VARCHAR(255), rejection_reason VARCHAR(255),
  cancel_time TIMESTAMP, estimated_delivery_time TIMESTAMP, delivery_status INT DEFAULT 1,
  delivery_time TIMESTAMP, pack_amount INT, tableware_number INT, tableware_status INT DEFAULT 1,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS order_detail (
  id BIGINT NOT NULL, name VARCHAR(32), image VARCHAR(255), order_id BIGINT NOT NULL,
  dish_id BIGINT, setmeal_id BIGINT, dish_flavor VARCHAR(50), number INT NOT NULL DEFAULT 1,
  amount DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS "user" (
  id BIGINT NOT NULL, name VARCHAR(50), phone VARCHAR(11) NOT NULL, sex VARCHAR(2),
  id_number VARCHAR(18), avatar VARCHAR(500), status INT DEFAULT 1,
  create_time TIMESTAMP, update_time TIMESTAMP,
  PRIMARY KEY (id)
);
CREATE UNIQUE INDEX IF NOT EXISTS idx_user_phone ON "user" (phone);

CREATE TABLE IF NOT EXISTS address_book (
  id BIGINT NOT NULL, user_id BIGINT NOT NULL, consignee VARCHAR(50) NOT NULL, sex VARCHAR(2),
  phone VARCHAR(11) NOT NULL, province_code VARCHAR(12), province_name VARCHAR(32),
  city_code VARCHAR(12), city_name VARCHAR(32), district_code VARCHAR(12), district_name VARCHAR(32),
  detail VARCHAR(200), label VARCHAR(100), is_default INT DEFAULT 0,
  create_time TIMESTAMP, update_time TIMESTAMP, is_deleted INT DEFAULT 0,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS shopping_cart (
  id BIGINT NOT NULL, name VARCHAR(32), image VARCHAR(255), user_id BIGINT NOT NULL,
  dish_id BIGINT, setmeal_id BIGINT, dish_flavor VARCHAR(50), number INT NOT NULL DEFAULT 1,
  amount DECIMAL(10,2) NOT NULL, create_time TIMESTAMP,
  PRIMARY KEY (id)
);
