package com.itheima.reggie.common;

import org.springframework.util.StringUtils;

import java.util.regex.Pattern;

/**
 * 密码策略（管理端员工密码）
 *
 * 规则：
 *   1. 长度不少于 8 位
 *   2. 必须包含至少一个特殊字符（非字母、非数字）
 *   3. 区分大小写 —— 密码不做任何大小写归一化，也不做 trim 之外的加工，
 *      MD5 是对「原样字符串」计算的，所以 Abc@1234 与 abc@1234 是两个不同的密码。
 *
 * 注意：这里只校验「长度 / 字符组成」，不会也不能反推已存储的密码 —— 哈希是单向的。
 */
public class PasswordPolicy {

    /** 统一的提示文案，注册页、登录页、接口错误都用这一句，避免前后不一致 */
    public static final String RULE_TEXT = "密码至少 8 位，且必须包含特殊字符（区分大小写）";

    /** 除字母数字之外的字符都算特殊字符 */
    private static final Pattern SPECIAL = Pattern.compile("[^A-Za-z0-9]");

    private static final int MIN_LENGTH = 8;

    private PasswordPolicy() {
    }

    /**
     * 校验密码是否符合策略
     *
     * @return 不符合时返回给用户看的原因；符合返回 null
     */
    public static String validate(String raw) {
        if (!StringUtils.hasText(raw)) {
            return "请输入密码";
        }
        if (raw.length() < MIN_LENGTH) {
            return "密码长度至少 " + MIN_LENGTH + " 位";
        }
        if (!SPECIAL.matcher(raw).find()) {
            return "密码必须包含特殊字符（如 @ # $ % ! ? 等）";
        }
        if (!raw.equals(raw.trim())) {
            return "密码首尾不能包含空格";
        }
        return null;
    }

    public static boolean isValid(String raw) {
        return validate(raw) == null;
    }
}
